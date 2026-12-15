package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTokenFilterCoverageTest {
    @Mock JwtUtils jwtUtils;
    @Mock UserDetailsServiceImpl userDetailsService;
    private AuthTokenFilter filter;

    @BeforeEach void setUp() {
        SecurityContextHolder.clearContext();
        filter = new AuthTokenFilter();
        ReflectionTestUtils.setField(filter, "jwtUtils", jwtUtils);
        ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);
    }









































    // Vérifie que le filtre poursuit la chaîne quand aucun en-tête Authorization n’est fourni.
    @Test void continuesWithoutAuthorizationHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtUtils, userDetailsService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    // Vérifie qu’un schéma d’authentification autre que Bearer est ignoré.
    @Test void ignoresAuthorizationHeaderThatIsNotBearer() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic credentials");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtUtils, userDetailsService);
    }

    // Vérifie qu’un JWT invalide ne crée pas d’authentification et que la chaîne continue.
    @Test void continuesWithoutAuthenticationWhenTokenIsInvalid() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        when(jwtUtils.validateJwtToken("invalid")).thenReturn(false);
        filter.doFilterInternal(request, response, chain);
        verify(chain).doFilter(request, response);
        verify(jwtUtils).validateJwtToken("invalid");
        verify(jwtUtils, never()).getUserNameFromJwtToken(anyString());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    // Vérifie qu’un JWT valide charge l’utilisateur et remplit le contexte de sécurité.
    @Test void validTokenPopulatesSecurityContextAndContinuesChain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        UserDetailsImpl details = UserDetailsImpl.builder().id(1L).username("jane@example.com").admin(false).build();
        when(jwtUtils.validateJwtToken("valid")).thenReturn(true);
        when(jwtUtils.getUserNameFromJwtToken("valid")).thenReturn("jane@example.com");
        when(userDetailsService.loadUserByUsername("jane@example.com")).thenReturn(details);
        filter.doFilterInternal(request, response, chain);
        assertSame(details, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        verify(chain).doFilter(request, response);
    }

    // Vérifie qu’une erreur de chargement utilisateur n’interrompt pas la chaîne du filtre.
    @Test void userLookupFailureIsCaughtAndFilterChainContinues() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        when(jwtUtils.validateJwtToken("valid")).thenReturn(true);
        when(jwtUtils.getUserNameFromJwtToken("valid")).thenReturn("missing@example.com");
        when(userDetailsService.loadUserByUsername("missing@example.com")).thenThrow(new IllegalStateException("missing user"));
        filter.doFilterInternal(request, response, chain);
        verify(chain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
