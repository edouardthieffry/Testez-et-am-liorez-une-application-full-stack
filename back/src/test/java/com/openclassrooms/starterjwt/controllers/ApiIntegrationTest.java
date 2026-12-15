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

    // Exerce l’API d’inscription avec un compte neuf puis avec le même courriel.
    @Test void registrationSucceedsAndDuplicateIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"lastName\":\"Doe\",\"firstName\":\"Jane\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("User registered successfully!"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"lastName\":\"Doe\",\"firstName\":\"Jane\",\"password\":\"password123\"}"))
                .andExpect(status().isBadRequest());
    }

    // Vérifie la validation HTTP des champs obligatoires de l’inscription.
    @Test void registrationRejectsMissingRequiredFields() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    // Vérifie l’émission d’un JWT valide et le refus d’un mauvais mot de passe.
    @Test void loginReturnsTokenAndWrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.username").value(EMAIL));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    // Vérifie que la validation HTTP refuse une requête de connexion vide.
    @Test void loginRejectsMissingFields() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    // Vérifie qu’une route protégée refuse une requête sans authentification.
    @Test void securedApiRejectsAnonymousRequest() throws Exception {
        mvc.perform(get("/api/session")).andExpect(status().isUnauthorized());
    }

    // Vérifie la liste et le détail d’un enseignant avec un JWT valide.
    @Test void teacherListAndDetailsAreAvailableWithToken() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Jane").setLastName("Doe"));
        String token = token();
        mvc.perform(get("/api/teacher").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        mvc.perform(get("/api/teacher/" + teacher.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Jane"));
    }

    // Vérifie la liste des sessions et le statut 404 pour une session absente.
    @Test void sessionListAndMissingSessionUseServiceAndExceptionHandler() throws Exception {
        String token = token();
        mvc.perform(get("/api/session").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/session/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    // Vérifie la lecture du compte et l’absence du mot de passe dans la réponse API.
    @Test void accountDetailsAreReturnedForAuthenticatedUser() throws Exception {
        mvc.perform(get("/api/user/" + userRepository.findByEmail(EMAIL).orElseThrow().getId()).header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // Vérifie le statut 404 lors de la lecture d’un compte inconnu.
    @Test void accountDetailsReturnNotFoundForUnknownUser() throws Exception {
        mvc.perform(get("/api/user/99999").header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    // Vérifie que les identifiants utilisateur mal formés sont traduits en statut 400.
    @Test void malformedUserIdsReturnBadRequest() throws Exception {
        String auth = "Bearer " + token();
        mvc.perform(get("/api/user/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/user/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
    }

    // Vérifie par l’API qu’un utilisateur authentifié peut supprimer son compte.
    @Test void authenticatedUserCanDeleteTheirOwnAccount() throws Exception {
        Long userId = userRepository.findByEmail(EMAIL).orElseThrow().getId();
        mvc.perform(delete("/api/user/" + userId).header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(userRepository.existsById(userId));
    }

    // Vérifie qu’un utilisateur authentifié ne peut pas supprimer le compte d’un tiers.
    @Test void userCannotDeleteAnotherUsersAccount() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"other@example.com\",\"lastName\":\"Other\",\"firstName\":\"User\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());
        Long otherUserId = userRepository.findByEmail("other@example.com").orElseThrow().getId();
        mvc.perform(delete("/api/user/" + otherUserId).header("Authorization", "Bearer " + token()))
                .andExpect(status().isUnauthorized());
        org.junit.jupiter.api.Assertions.assertTrue(userRepository.existsById(otherUserId));
    }

    // Vérifie que la suppression d’un compte absent renvoie 404.
    @Test void deletingUnknownUserReturnsNotFound() throws Exception {
        mvc.perform(delete("/api/user/99999").header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    // Vérifie la création persistée d’une session et les données renvoyées par l’API.
    @Test void sessionCreationPersistsAndReturnsTheSession() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("Jane").setLastName("Doe"));
        mvc.perform(post("/api/session").header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content(sessionPayload("Created session", teacher.getId())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Created session"))
                .andExpect(jsonPath("$.teacher_id").value(teacher.getId()));
        org.junit.jupiter.api.Assertions.assertEquals(1, sessionRepository.count());
    }

    // Vérifie la validation des champs obligatoires d’une création de session.
    @Test void sessionCreationRejectsMissingRequiredFields() throws Exception {
        mvc.perform(post("/api/session").header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    // Vérifie que la modification API est enregistrée en base.
    @Test void sessionUpdatePersistsChanges() throws Exception {
        Session session = saveSession(List.of());
        mvc.perform(put("/api/session/" + session.getId()).header("Authorization", "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content(sessionPayload("Updated session", session.getTeacher().getId())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated session"));
        org.junit.jupiter.api.Assertions.assertEquals("Updated session", sessionRepository.findById(session.getId()).orElseThrow().getName());
    }

    // Vérifie le 404 d’une session absente et le 400 d’un corps invalide.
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

    // Vérifie que les identifiants de session non numériques renvoient 400.
    @Test void malformedSessionIdsReturnBadRequest() throws Exception {
        String auth = "Bearer " + token();
        mvc.perform(get("/api/session/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/session/invalid").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/session/invalid").header("Authorization", auth)).andExpect(status().isBadRequest());
    }

    // Vérifie la suppression effective et le 404 pour un identifiant absent.
    @Test void sessionDeletionRemovesSessionAndMissingIdReturnsNotFound() throws Exception {
        Session session = saveSession(List.of());
        String auth = "Bearer " + token();
        mvc.perform(delete("/api/session/" + session.getId()).header("Authorization", auth)).andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(sessionRepository.existsById(session.getId()));
        mvc.perform(delete("/api/session/99999").header("Authorization", auth)).andExpect(status().isNotFound());
    }

    // Vérifie qu’une participation API ajoute le compte à la session en base.
    @Test void participationAddsAuthenticatedUserToSession() throws Exception {
        Session session = saveSession(List.of());
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        mvc.perform(post("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(sessionRepository.findById(session.getId()).orElseThrow().getUsers()
                .stream().anyMatch(participant -> participant.getId().equals(user.getId())));
    }

    // Vérifie qu’une inscription à une session absente renvoie 404.
    @Test void participationReturnsNotFoundForMissingSession() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        mvc.perform(post("/api/session/99999/participate/" + user.getId()).header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    // Vérifie qu’une inscription avec un compte absent renvoie 404.
    @Test void participationReturnsNotFoundForMissingUser() throws Exception {
        Session session = saveSession(List.of());
        mvc.perform(post("/api/session/" + session.getId() + "/participate/99999")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    // Vérifie que l’inscription répétée d’un participant renvoie 400.
    @Test void duplicateParticipationReturnsBadRequest() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        Session session = saveSession(List.of(user));
        mvc.perform(post("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest());
    }

    // Vérifie que le retrait API supprime le participant de la relation en base.
    @Test void withdrawalRemovesParticipantFromSession() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        Session session = saveSession(List.of(user));
        mvc.perform(delete("/api/session/" + session.getId() + "/participate/" + user.getId())
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(sessionRepository.findById(session.getId()).orElseThrow().getUsers().isEmpty());
    }

    // Vérifie que le retrait d’un utilisateur non inscrit renvoie 400.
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
