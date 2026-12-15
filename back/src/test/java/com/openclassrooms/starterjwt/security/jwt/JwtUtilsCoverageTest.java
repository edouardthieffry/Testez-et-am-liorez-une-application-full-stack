package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsCoverageTest {
    private static final String SECRET = "01234567890123456789012345678901234567890123456789012345678901230123456789012345678901234567890123456789012345678901234567890123";
    private JwtUtils jwtUtils;

    @BeforeEach void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 60_000);
    }













    // Vérifie la génération, la validation et la lecture du sujet d’un JWT valide.
    @Test void generatesValidTokenAndReadsUsername() {
        UserDetailsImpl principal = UserDetailsImpl.builder().id(1L).username("jane@example.com").admin(false).build();
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());

        String token = jwtUtils.generateJwtToken(authentication);

        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("jane@example.com", jwtUtils.getUserNameFromJwtToken(token));
    }

    // Vérifie qu’une signature créée avec une autre clé est rejetée.
    @Test void rejectsTokenSignedWithDifferentKey() {
        String token = Jwts.builder().setSubject("jane@example.com")
                .signWith(SignatureAlgorithm.HS512, "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ9876543210abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ")
                .compact();

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    // Vérifie le refus d’une chaîne qui n’a pas le format JWT compact.
    @Test void rejectsMalformedToken() {
        assertFalse(jwtUtils.validateJwtToken("not-a-jwt"));
    }

    // Vérifie le refus d’un jeton dont la date d’expiration est passée.
    @Test void rejectsExpiredToken() {
        String token = Jwts.builder().setSubject("jane@example.com").setExpiration(new Date(1L))
                .signWith(SignatureAlgorithm.HS512, SECRET).compact();

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    // Vérifie le refus d’un jeton non signé utilisant alg=none.
    @Test void rejectsUnsupportedUnsecuredToken() {
        String unsecuredToken = "eyJhbGciOiJub25lIn0.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIn0.";

        assertFalse(jwtUtils.validateJwtToken(unsecuredToken));
    }

    // Vérifie le refus d’un jeton vide.
    @Test void rejectsEmptyToken() {
        assertFalse(jwtUtils.validateJwtToken(""));
    }
}
