package com.openclassrooms.starterjwt.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ModelCoverageTest {












    // Vérifie le builder, les constructeurs, accesseurs et mutateurs Lombok de User.
    @Test void userBuilderConstructorsAndAccessorsCoverProperties() {
        LocalDateTime timestamp = LocalDateTime.now();
        User.UserBuilder builder = User.builder().id(1L).email("one@example.com").lastName("One")
                .firstName("First").password("hash").admin(true).createdAt(timestamp).updatedAt(timestamp);
        assertNotNull(builder.toString());
        User user = builder.build();
        assertEquals(1L, user.getId());
        assertEquals("one@example.com", user.getEmail());
        assertEquals("One", user.getLastName());
        assertEquals("First", user.getFirstName());
        assertEquals("hash", user.getPassword());
        assertTrue(user.isAdmin());
        assertEquals(timestamp, user.getCreatedAt());
        assertEquals(timestamp, user.getUpdatedAt());
        assertNotNull(user.toString());

        user.setId(2L).setEmail("two@example.com").setLastName("Two").setFirstName("Second")
                .setPassword("new-hash").setAdmin(false).setCreatedAt(null).setUpdatedAt(null);
        assertEquals(2L, user.getId());
        assertEquals("two@example.com", user.getEmail());
        assertEquals("Two", user.getLastName());
        assertEquals("Second", user.getFirstName());
        assertEquals("new-hash", user.getPassword());
        assertFalse(user.isAdmin());
        assertNull(user.getCreatedAt());
        assertNull(user.getUpdatedAt());

        assertNotNull(new User());
        assertNotNull(new User("required@example.com", "Required", "Args", "hash", false));
        assertNotNull(new User(3L, "all@example.com", "All", "Args", "hash", true, timestamp, timestamp));
    }

    // Vérifie les cas courants d’égalité User selon l’objet et son identifiant.
    @Test void userEqualityCoversSameNullDifferentTypeAndIds() {
        User first = new User("one@example.com", "One", "First", "hash", false).setId(1L);
        User sameId = new User("two@example.com", "Two", "Second", "different", true).setId(1L);
        User differentId = new User("one@example.com", "One", "First", "hash", false).setId(2L);

        assertEquals(first, first);
        assertEquals(first, sameId);
        assertNotEquals(first, differentId);
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
        assertEquals(first.hashCode(), sameId.hashCode());
    }

    // Vérifie le builder, les constructeurs, accesseurs et mutateurs Lombok de Teacher.
    @Test void teacherBuilderConstructorsAndAccessorsCoverProperties() {
        LocalDateTime timestamp = LocalDateTime.now();
        Teacher.TeacherBuilder builder = Teacher.builder().id(1L).firstName("Jane").lastName("Doe")
                .createdAt(timestamp).updatedAt(timestamp);
        assertNotNull(builder.toString());
        Teacher teacher = builder.build();
        assertEquals(1L, teacher.getId());
        assertEquals("Jane", teacher.getFirstName());
        assertEquals("Doe", teacher.getLastName());
        assertEquals(timestamp, teacher.getCreatedAt());
        assertEquals(timestamp, teacher.getUpdatedAt());
        assertNotNull(teacher.toString());

        teacher.setId(2L).setFirstName("Janet").setLastName("Roe").setCreatedAt(null).setUpdatedAt(null);
        assertEquals(2L, teacher.getId());
        assertEquals("Janet", teacher.getFirstName());
        assertEquals("Roe", teacher.getLastName());
        assertNull(teacher.getCreatedAt());
        assertNull(teacher.getUpdatedAt());

        assertNotNull(new Teacher());
        assertNotNull(new Teacher(3L, "All", "Args", timestamp, timestamp));
    }

    // Vérifie les cas courants d’égalité Teacher selon l’objet et son identifiant.
    @Test void teacherEqualityCoversSameNullDifferentTypeAndIds() {
        Teacher first = new Teacher().setId(1L).setFirstName("Jane").setLastName("Doe");
        Teacher sameId = new Teacher().setId(1L).setFirstName("Other").setLastName("Name");
        Teacher differentId = new Teacher().setId(2L).setFirstName("Jane").setLastName("Doe");

        assertEquals(first, first);
        assertEquals(first, sameId);
        assertNotEquals(first, differentId);
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
        assertEquals(first.hashCode(), sameId.hashCode());
    }

    // Vérifie le builder, les constructeurs, accesseurs et mutateurs Lombok de Session.
    @Test void sessionBuilderConstructorsAndAccessorsCoverProperties() {
        LocalDateTime timestamp = LocalDateTime.now();
        Date date = new Date(1234L);
        Teacher teacher = new Teacher().setId(4L);
        ArrayList<User> users = new ArrayList<>();
        Session.SessionBuilder builder = Session.builder().id(1L).name("Morning").date(date)
                .description("Description").teacher(teacher).users(users).createdAt(timestamp).updatedAt(timestamp);
        assertNotNull(builder.toString());
        Session session = builder.build();
        assertEquals(1L, session.getId());
        assertEquals("Morning", session.getName());
        assertEquals(date, session.getDate());
        assertEquals("Description", session.getDescription());
        assertEquals(teacher, session.getTeacher());
        assertSame(users, session.getUsers());
        assertEquals(timestamp, session.getCreatedAt());
        assertEquals(timestamp, session.getUpdatedAt());
        assertNotNull(session.toString());

        session.setId(2L).setName("Evening").setDate(null).setDescription("Changed")
                .setTeacher(null).setUsers(null).setCreatedAt(null).setUpdatedAt(null);
        assertEquals(2L, session.getId());
        assertEquals("Evening", session.getName());
        assertNull(session.getDate());
        assertEquals("Changed", session.getDescription());
        assertNull(session.getTeacher());
        assertNull(session.getUsers());
        assertNull(session.getCreatedAt());
        assertNull(session.getUpdatedAt());

        assertNotNull(new Session());
        assertNotNull(new Session(3L, "All args", date, "Description", teacher, users, timestamp, timestamp));
    }

    // Vérifie les cas courants d’égalité Session selon l’objet et son identifiant.
    @Test void sessionEqualityCoversSameNullDifferentTypeAndIds() {
        Session first = Session.builder().id(1L).name("First").build();
        Session sameId = Session.builder().id(1L).name("Other").build();
        Session differentId = Session.builder().id(2L).name("First").build();

        assertEquals(first, first);
        assertEquals(first, sameId);
        assertNotEquals(first, differentId);
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
        assertEquals(first.hashCode(), sameId.hashCode());
    }









    private static class NonEqualUser extends User {
        @Override protected boolean canEqual(Object other) { return false; }
    }

    private static class NonEqualTeacher extends Teacher {
        @Override protected boolean canEqual(Object other) { return false; }
    }

    private static class NonEqualSession extends Session {
        @Override protected boolean canEqual(Object other) { return false; }
    }

    // Vérifie les contrôles Lombok qui rejettent les champs User annotés NonNull.
    @Test void userRejectsNullRequiredFieldsInSettersBuilderAndConstructors() {
        User user = new User("user@example.com", "User", "Test", "hash", false);
        assertThrows(NullPointerException.class, () -> user.setEmail(null));
        assertThrows(NullPointerException.class, () -> user.setLastName(null));
        assertThrows(NullPointerException.class, () -> user.setFirstName(null));
        assertThrows(NullPointerException.class, () -> user.setPassword(null));
        assertThrows(NullPointerException.class, () -> User.builder().email(null));
        assertThrows(NullPointerException.class, () -> User.builder().lastName(null));
        assertThrows(NullPointerException.class, () -> User.builder().firstName(null));
        assertThrows(NullPointerException.class, () -> User.builder().password(null));
        assertThrows(NullPointerException.class, () -> new User(null, "Last", "First", "hash", false));
        assertThrows(NullPointerException.class, () -> new User("mail@example.com", null, "First", "hash", false));
        assertThrows(NullPointerException.class, () -> new User("mail@example.com", "Last", null, "hash", false));
        assertThrows(NullPointerException.class, () -> new User("mail@example.com", "Last", "First", null, false));
        assertThrows(NullPointerException.class, () -> new User(1L, null, "Last", "First", "hash", false, null, null));
        assertThrows(NullPointerException.class, () -> new User(1L, "mail@example.com", null, "First", "hash", false, null, null));
        assertThrows(NullPointerException.class, () -> new User(1L, "mail@example.com", "Last", null, "hash", false, null, null));
        assertThrows(NullPointerException.class, () -> new User(1L, "mail@example.com", "Last", "First", null, false, null, null));
    }

    // Couvre l’égalité User quand les identifiants sont nuls ou que canEqual refuse la comparaison.
    @Test void userEqualityHandlesNullIdsAndCanEqualFailure() {
        User nullId = new User("one@example.com", "One", "First", "hash", false);
        User anotherNullId = new User("two@example.com", "Two", "Second", "different", true);
        User nonNullId = new User("three@example.com", "Three", "Third", "hash", false).setId(3L);
        assertEquals(nullId, anotherNullId);
        assertNotEquals(nullId, nonNullId);
        assertNotEquals(nonNullId, nullId);
        assertNotEquals(nullId, new NonEqualUser());
        assertNotEquals(nullId, null);
        assertEquals(nullId.hashCode(), anotherNullId.hashCode());
    }

    // Couvre l’égalité Teacher avec identifiants nuls et comparaison canEqual refusée.
    @Test void teacherEqualityHandlesNullIdsAndCanEqualFailure() {
        Teacher nullId = new Teacher().setFirstName("First");
        Teacher anotherNullId = new Teacher().setFirstName("Second");
        Teacher nonNullId = new Teacher().setId(3L);
        assertEquals(nullId, anotherNullId);
        assertNotEquals(nullId, nonNullId);
        assertNotEquals(nonNullId, nullId);
        assertNotEquals(nullId, new NonEqualTeacher());
        assertNotEquals(nullId, null);
        assertEquals(nullId.hashCode(), anotherNullId.hashCode());
    }

    // Couvre l’égalité Session avec identifiants nuls et comparaison canEqual refusée.
    @Test void sessionEqualityHandlesNullIdsAndCanEqualFailure() {
        Session nullId = Session.builder().name("First").build();
        Session anotherNullId = Session.builder().name("Second").build();
        Session nonNullId = Session.builder().id(3L).build();
        assertEquals(nullId, anotherNullId);
        assertNotEquals(nullId, nonNullId);
        assertNotEquals(nonNullId, nullId);
        assertNotEquals(nullId, new NonEqualSession());
        assertNotEquals(nullId, null);
        assertEquals(nullId.hashCode(), anotherNullId.hashCode());
    }
}
