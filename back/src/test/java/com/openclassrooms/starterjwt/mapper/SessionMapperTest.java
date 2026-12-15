package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.TeacherService;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionMapperTest {
    @Mock TeacherService teacherService;
    @Mock UserService userService;
    private SessionMapperImpl mapper;

    @BeforeEach void setUp() {
        mapper = new SessionMapperImpl();
        ReflectionTestUtils.setField(mapper, "teacherService", teacherService);
        ReflectionTestUtils.setField(mapper, "userService", userService);
    }

    // Vérifie la conversion DTO vers entité avec enseignant et utilisateur retrouvés.
    @Test void toEntityResolvesTeacherAndKnownUsers() {
        Teacher teacher = new Teacher().setId(4L);
        User user = new User("jane@example.com", "Doe", "Jane", "hash", false).setId(7L);
        when(teacherService.findById(4L)).thenReturn(teacher);
        when(userService.findById(7L)).thenReturn(user);
        SessionDto dto = dto(9L, 4L, List.of(7L));

        Session result = mapper.toEntity(dto);

        assertEquals(9L, result.getId());
        assertEquals("Morning yoga", result.getName());
        assertEquals(teacher, result.getTeacher());
        assertEquals(List.of(user), result.getUsers());
    }

    // Vérifie la conversion avec enseignant absent et liste d’utilisateurs nulle.
    @Test void toEntityLeavesTeacherNullAndUsesEmptyUsersForNullReferences() {
        SessionDto dto = dto(9L, null, null);

        Session result = mapper.toEntity(dto);

        assertNull(result.getTeacher());
        assertNotNull(result.getUsers());
        assertTrue(result.getUsers().isEmpty());
        verifyNoInteractions(teacherService, userService);
    }

    // Vérifie qu’un identifiant utilisateur introuvable produit une référence nulle.
    @Test void toEntityPreservesUnknownUserReferencesAsNull() {
        when(userService.findById(404L)).thenReturn(null);

        Session result = mapper.toEntity(dto(9L, null, List.of(404L)));

        assertEquals(1, result.getUsers().size());
        assertNull(result.getUsers().get(0));
    }

    // Vérifie la conversion entité vers DTO des identifiants de l’enseignant et des participants.
    @Test void toDtoMapsTeacherAndParticipantIds() {
        Teacher teacher = new Teacher().setId(4L);
        User first = new User("one@example.com", "One", "First", "hash", false).setId(7L);
        User second = new User("two@example.com", "Two", "Second", "hash", false).setId(8L);
        Session session = Session.builder().id(9L).name("Morning yoga").date(new Date(1234L))
                .description("For everyone").teacher(teacher).users(List.of(first, second)).build();

        SessionDto result = mapper.toDto(session);

        assertEquals(9L, result.getId());
        assertEquals("Morning yoga", result.getName());
        assertEquals(4L, result.getTeacher_id());
        assertEquals(List.of(7L, 8L), result.getUsers());
    }

    // Vérifie la conversion vers DTO lorsque l’enseignant et la liste de participants sont absents.
    @Test void toDtoHandlesNullTeacherAndNullParticipants() {
        Session session = Session.builder().id(9L).name("Morning yoga").date(new Date(1234L))
                .description("For everyone").users(null).build();

        SessionDto result = mapper.toDto(session);

        assertNull(result.getTeacher_id());
        assertNotNull(result.getUsers());
        assertTrue(result.getUsers().isEmpty());
    }

    // Vérifie que les conversions unitaires conservent une entrée nulle.
    @Test void mapperReturnsNullForNullEntitiesAndDtos() {
        assertNull(mapper.toEntity((SessionDto) null));
        assertNull(mapper.toDto((Session) null));
    }

    // Vérifie les conversions de listes ainsi que le traitement d’une liste nulle.
    @Test void mapperConvertsListsAndReturnsNullForNullLists() {
        SessionDto dto = dto(9L, null, List.of());
        Session session = Session.builder().id(10L).name("Evening yoga").users(List.of()).build();

        assertEquals(1, mapper.toEntity(List.of(dto)).size());
        assertEquals(1, mapper.toDto(List.of(session)).size());
        assertNull(mapper.toEntity((List<SessionDto>) null));
        assertNull(mapper.toDto((List<Session>) null));
    }

    private SessionDto dto(Long id, Long teacherId, List<Long> users) {
        return new SessionDto(id, "Morning yoga", new Date(1234L), teacherId,
                "For everyone", users, null, null);
    }
}
