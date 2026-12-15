package com.openclassrooms.starterjwt.security.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsCoverageTest {
    @Mock UserRepository repository;









    // Vérifie le chargement et le transfert des champs User vers UserDetailsImpl.
    @Test void detailsServiceMapsExistingUserFields() {
        User user = new User("jane@example.com", "Doe", "Jane", "hash", true).setId(7L);
        when(repository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserDetailsImpl details = (UserDetailsImpl) new UserDetailsServiceImpl(repository).loadUserByUsername(user.getEmail());

        assertEquals(7L, details.getId());
        assertEquals(user.getEmail(), details.getUsername());
        assertEquals("Jane", details.getFirstName());
        assertEquals("Doe", details.getLastName());
        assertEquals("hash", details.getPassword());
        assertTrue(details.getAuthorities().isEmpty());
    }

    // Vérifie que l’authentification échoue explicitement pour un courriel inconnu.
    @Test void detailsServiceThrowsWhenEmailDoesNotExist() {
        when(repository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> new UserDetailsServiceImpl(repository).loadUserByUsername("missing@example.com"));
    }

    // Vérifie l’égalité, le rôle admin et les indicateurs de compte Spring Security.
    @Test void detailsObjectCoversEqualityAdminAndAccountFlags() {
        UserDetailsImpl first = UserDetailsImpl.builder().id(1L).username("one@example.com").firstName("One")
                .lastName("User").admin(true).password("hash").build();
        UserDetailsImpl sameId = UserDetailsImpl.builder().id(1L).username("other@example.com").admin(false).build();
        UserDetailsImpl differentId = UserDetailsImpl.builder().id(2L).username("one@example.com").build();

        assertTrue(first.equals(first));
        assertTrue(first.equals(sameId));
        assertFalse(first.equals(differentId));
        assertFalse(first.equals(null));
        assertFalse(first.equals("not user details"));
        assertTrue(first.getAdmin());
        assertTrue(first.isAccountNonExpired());
        assertTrue(first.isAccountNonLocked());
        assertTrue(first.isCredentialsNonExpired());
        assertTrue(first.isEnabled());
    }

    // Vérifie le champ admin et la représentation générée du builder.
    @Test void detailsBuilderCoversAdminAndGeneratedToString() {
        UserDetailsImpl.UserDetailsImplBuilder builder = UserDetailsImpl.builder()
                .id(3L).username("admin@example.com").firstName("Admin").lastName("User").admin(false).password("hash");

        assertNotNull(builder.toString());
        assertFalse(builder.build().getAdmin());
    }
}
