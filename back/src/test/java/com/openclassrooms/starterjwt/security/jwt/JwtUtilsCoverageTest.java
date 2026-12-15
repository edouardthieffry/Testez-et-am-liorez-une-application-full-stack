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













    @Test void generatesValidTokenAndReadsUsername() {
        UserDetailsImpl principal = UserDetailsImpl.builder().id(1L).username("jane@example.com").admin(false).build();
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());

        String token = jwtUtils.generateJwtToken(authentication);

        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("jane@example.com", jwtUtils.getUserNameFromJwtToken(token));
    }

    @Test void rejectsTokenSignedWithDifferentKey() {
        String token = Jwts.builder().setSubject("jane@example.com")
                .signWith(SignatureAlgorithm.HS512, "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ9876543210abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ")
                .compact();

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    @Test void rejectsMalformedToken() {
        assertFalse(jwtUtils.validateJwtToken("not-a-jwt"));
    }

    @Test void rejectsExpiredToken() {
        String token = Jwts.builder().setSubject("jane@example.com").setExpiration(new Date(1L))
                .signWith(SignatureAlgorithm.HS512, SECRET).compact();

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    @Test void rejectsUnsupportedUnsecuredToken() {
        String unsecuredToken = "eyJhbGciOiJub25lIn0.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIn0.";

        assertFalse(jwtUtils.validateJwtToken(unsecuredToken));
    }

    @Test void rejectsEmptyToken() {
        assertFalse(jwtUtils.validateJwtToken(""));
    }
}
