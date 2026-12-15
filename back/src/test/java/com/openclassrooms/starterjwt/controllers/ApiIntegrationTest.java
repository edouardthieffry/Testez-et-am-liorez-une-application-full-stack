package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:yoga;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "oc.app.jwtSecret=01234567890123456789012345678901234567890123456789012345678901230123456789012345678901234567890123456789012345678901234567890123",
        "oc.app.jwtExpirationMs=86400000",
        "spring.docker.compose.enabled=false"
})
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TeacherRepository teacherRepository;
    @Autowired UserRepository userRepository;

    private static final String EMAIL = "member@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach void registerMember() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + EMAIL + "\",\"lastName\":\"Doe\",\"firstName\":\"Jane\",\"password\":\"" + PASSWORD + "\"}"));
    }

    @Test void registrationSucceedsAndDuplicateIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"lastName\":\"Doe\",\"firstName\":\"Jane\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("User registered successfully!"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"lastName\":\"Doe\",\"firstName\":\"Jane\",\"password\":\"password123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void registrationRejectsMissingRequiredFields() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void loginReturnsTokenAndWrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.username").value(EMAIL));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test void loginRejectsMissingFields() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void securedApiRejectsAnonymousRequest() throws Exception {
        mvc.perform(get("/api/session")).andExpect(status().isUnauthorized());
    }

    @Test void teacherListAndDetailsAreAvailableWithToken() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Jane").setLastName("Doe"));
        String token = token();
        mvc.perform(get("/api/teacher").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        mvc.perform(get("/api/teacher/" + teacher.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test void sessionListAndMissingSessionUseServiceAndExceptionHandler() throws Exception {
        String token = token();
        mvc.perform(get("/api/session").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/session/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test void accountDetailsAreReturnedForAuthenticatedUser() throws Exception {
        mvc.perform(get("/api/user/" + userRepository.findByEmail(EMAIL).orElseThrow().getId()).header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    private String token() throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode node = mapper.readTree(response);
        return node.get("token").asText();
    }
}
