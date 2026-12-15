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
























    // Vérifie qu’une inscription nouvelle chiffre le mot de passe et persiste un compte non administrateur.
    @Test void registerEncodesAndSavesNewAccount() {
        when(repository.existsByEmail("a@b.c")).thenReturn(false);
        when(encoder.encode("pw")).thenReturn("hash");
        assertTrue(service.register("a@b.c", "Doe", "Jane", "pw"));
        verify(repository).save(argThat(user -> user.getEmail().equals("a@b.c") && user.getPassword().equals("hash") && !user.isAdmin()));
    }

    // Vérifie qu’un courriel déjà utilisé est refusé sans encoder ni enregistrer de compte.
    @Test void registerRejectsDuplicateEmail() {
        when(repository.existsByEmail("a@b.c")).thenReturn(true);
        assertFalse(service.register("a@b.c", "Doe", "Jane", "pw"));
        verifyNoInteractions(encoder);
        verify(repository, never()).save(any());
    }

    // Vérifie le rôle admin enregistré et le résultat false quand le courriel est inconnu.
    @Test void isAdminReturnsStoredRoleOrFalseForUnknownEmail() {
        when(repository.findByEmail("admin@b.c")).thenReturn(Optional.of(new User("admin@b.c", "A", "A", "pw", true)));
        when(repository.findByEmail("none@b.c")).thenReturn(Optional.empty());
        assertTrue(service.isAdmin("admin@b.c"));
        assertFalse(service.isAdmin("none@b.c"));
    }

    // Vérifie que l’utilisateur peut supprimer son propre compte.
    @Test void deleteUserRemovesAccountWhenAuthenticatedEmailMatches() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        service.deleteUser(1L, "a@b.c");
        verify(repository).delete(user);
    }

    // Vérifie qu’un utilisateur ne peut pas supprimer le compte d’une autre personne.
    @Test void deleteUserRejectsDifferentAuthenticatedEmail() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(UnauthorizedException.class, () -> service.deleteUser(1L, "other@b.c"));
        verify(repository, never()).delete(any());
    }

    // Compare la recherche nullable utilisée par les mappers avec la recherche stricte qui signale un compte absent.
    @Test void findByIdIsNullableAndGetByIdThrows() {
        User user = new User("a@b.c", "Doe", "Jane", "pw", false);
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertSame(user, service.findById(1L));
        assertNull(service.findById(2L));
        assertThrows(NotFoundException.class, () -> service.getById(2L));
    }

    // Vérifie qu’une suppression d’un compte inexistant signale une ressource absente.
    @Test void deleteMissingUserThrows() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deleteUser(1L, "a@b.c"));
    }
}
