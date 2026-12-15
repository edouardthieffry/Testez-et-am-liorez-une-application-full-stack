package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
    @Autowired SessionRepository sessionRepository;

    private static final String EMAIL = "member@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach void registerMember() throws Exception {
        sessionRepository.deleteAll();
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

    @Test void accountDetailsReturnNotFoundForUnknownUser() throws Exception {
        mvc.perform(get("/api/user/99999").header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test void malformedUserIdsReturnBadRequest() throws Exception {
        String auth = "Bearer " + token();
        mvc.perform(get("/api/user/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/user/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
    }

    @Test void authenticatedUserCanDeleteTheirOwnAccount() throws Exception {
        Long userId = userRepository.findByEmail(EMAIL).orElseThrow().getId();
        mvc.perform(delete("/api/user/" + userId).header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(userRepository.existsById(userId));
    }

    @Test void userCannotDeleteAnotherUsersAccount() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"other@example.com\",\"lastName\":\"Other\",\"firstName\":\"User\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());
        Long otherUserId = userRepository.findByEmail("other@example.com").orElseThrow().getId();
        mvc.perform(delete("/api/user/" + otherUserId).header("Authorization", "Bearer " + token()))
                .andExpect(status().isUnauthorized());
        org.junit.jupiter.api.Assertions.assertTrue(userRepository.existsById(otherUserId));
    }

    @Test void deletingUnknownUserReturnsNotFound() throws Exception {
        mvc.perform(delete("/api/user/99999").header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test void sessionCreationPersistsAndReturnsTheSession() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Jane").setLastName("Doe"));
        mvc.perform(post("/api/session").header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content(sessionPayload("Created session", teacher.getId())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Created session"))
                .andExpect(jsonPath("$.teacher_id").value(teacher.getId()));
        org.junit.jupiter.api.Assertions.assertEquals(1, sessionRepository.count());
    }

    @Test void sessionCreationRejectsMissingRequiredFields() throws Exception {
        mvc.perform(post("/api/session").header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void sessionUpdatePersistsChanges() throws Exception {
        Session session = saveSession(List.of());
        mvc.perform(put("/api/session/" + session.getId()).header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content(sessionPayload("Updated session", session.getTeacher().getId())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated session"));
        org.junit.jupiter.api.Assertions.assertEquals("Updated session", sessionRepository.findById(session.getId()).orElseThrow().getName());
    }

    @Test void sessionUpdateRejectsMissingSessionAndInvalidFields() throws Exception {
        String auth = "Bearer " + token();
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Jane").setLastName("Doe"));
        mvc.perform(put("/api/session/99999").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(sessionPayload("Valid body", teacher.getId())))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/session/1").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void malformedSessionIdsReturnBadRequest() throws Exception {
        String auth = "Bearer " + token();
        mvc.perform(get("/api/session/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/session/invalid").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/session/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
    }

    @Test void sessionDeletionRemovesSessionAndMissingIdReturnsNotFound() throws Exception {
        Session session = saveSession(List.of());
        String auth = "Bearer " + token();
        mvc.perform(delete("/api/session/" + session.getId()).header("Authorization", auth)).andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(sessionRepository.existsById(session.getId()));
        mvc.perform(delete("/api/session/99999").header("Authorization", auth)).andExpect(status().isNotFound());
    }

    @Test void participationAddsAuthenticatedUserToSession() throws Exception {
        Session session = saveSession(List.of());
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        mvc.perform(post("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(sessionRepository.findById(session.getId()).orElseThrow().getUsers()
                .stream().anyMatch(participant -> participant.getId().equals(user.getId())));
    }

    @Test void participationReturnsNotFoundForMissingSession() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        mvc.perform(post("/api/session/99999/participate/" + user.getId()).header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test void participationReturnsNotFoundForMissingUser() throws Exception {
        Session session = saveSession(List.of());
        mvc.perform(post("/api/session/" + session.getId() + "/participate/99999")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test void duplicateParticipationReturnsBadRequest() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        Session session = saveSession(List.of(user));
        mvc.perform(post("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest());
    }

    @Test void withdrawalRemovesParticipantFromSession() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        Session session = saveSession(List.of(user));
        mvc.perform(delete("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(sessionRepository.findById(session.getId()).orElseThrow().getUsers().isEmpty());
    }

    @Test void withdrawalByNonParticipantReturnsBadRequest() throws Exception {
        Session session = saveSession(List.of());
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        mvc.perform(delete("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest());
    }

    private Session saveSession(List<User> participants) {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Teacher").setLastName("Test"));
        return sessionRepository.save(Session.builder().name("Test session").date(new Date())
                .description("Session description").teacher(teacher).users(new ArrayList<>(participants)).build());
    }

    private String sessionPayload(String name, Long teacherId) throws Exception {
        return mapper.writeValueAsString(java.util.Map.of("name", name, "date", 1735689600000L,
                "teacher_id", teacherId, "description", "Session description", "users", List.of()));
    }

    private String token() throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode node = mapper.readTree(response);
        return node.get("token").asText();
    }
}
