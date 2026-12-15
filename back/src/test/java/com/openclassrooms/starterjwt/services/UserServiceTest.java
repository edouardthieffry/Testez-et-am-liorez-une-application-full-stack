package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.exception.UnauthorizedException;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository repository;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;
























    @Test void registerEncodesAndSavesNewAccount() {
        when(repository.existsByEmail("a@b.c")).thenReturn(false);
        when(encoder.encode("pw")).thenReturn("hash");
        assertTrue(service.register("a@b.c", "Doe", "Jane", "pw"));
        verify(repository).save(argThat(user -> user.getEmail().equals("a@b.c") && user.getPassword().equals("hash") && !user.isAdmin()));
    }

    @Test void registerRejectsDuplicateEmail() {
        when(repository.existsByEmail("a@b.c")).thenReturn(true);
        assertFalse(service.register("a@b.c", "Doe", "Jane", "pw"));
        verifyNoInteractions(encoder);
        verify(repository, never()).save(any());
    }

    @Test void isAdminReturnsStoredRoleOrFalseForUnknownEmail() {
        when(repository.findByEmail("admin@b.c")).thenReturn(Optional.of(new User("admin@b.c", "A", "A", "pw", true)));
        when(repository.findByEmail("none@b.c")).thenReturn(Optional.empty());
        assertTrue(service.isAdmin("admin@b.c"));
        assertFalse(service.isAdmin("none@b.c"));
    }

    @Test void deleteUserRemovesAccountWhenAuthenticatedEmailMatches() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        service.deleteUser(1L, "a@b.c");
        verify(repository).delete(user);
    }

    @Test void deleteUserRejectsDifferentAuthenticatedEmail() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(UnauthorizedException.class, () -> service.deleteUser(1L, "other@b.c"));
        verify(repository, never()).delete(any());
    }

    @Test void findByIdIsNullableAndGetByIdThrows() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertSame(user, service.findById(1L));
        assertNull(service.findById(2L));
        assertThrows(NotFoundException.class, () -> service.getById(2L));
    }

    @Test void deleteMissingUserThrows() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deleteUser(1L, "a@b.c"));
    }
}
