package com.aiips.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FirebaseTokenFilterTest {

    @Mock
    private FirebaseAuth firebaseAuth;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private FirebaseTokenFilter filter;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validBearerToken_setsSecurityContext() throws Exception {
        FirebaseToken token = mock(FirebaseToken.class);
        when(token.getUid()).thenReturn("uid-123");
        when(token.getEmail()).thenReturn("user@example.com");
        when(token.getName()).thenReturn("Test User");
        when(token.getClaims()).thenReturn(Map.of("role", "CANDIDATE"));
        when(firebaseAuth.verifyIdToken("valid-token")).thenReturn(token);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        FirebaseUserDetails details = (FirebaseUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        assertThat(details.getUid()).isEqualTo("uid-123");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void missingHeader_leavesSecurityContextEmpty() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void invalidToken_leavesSecurityContextEmpty() throws Exception {
        when(firebaseAuth.verifyIdToken("bad-token")).thenThrow(mock(FirebaseAuthException.class));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        request.addHeader("Authorization", "Bearer bad-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}
