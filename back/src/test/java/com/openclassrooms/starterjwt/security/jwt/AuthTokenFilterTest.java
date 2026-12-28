package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTokenFilterTest {

    private static final String EMAIL = "user@test.com";
    private static final String TOKEN = "test-jwt-token";
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private AuthTokenFilter authTokenFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.clearContext();

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();

        userDetails = createUserDetails(false);
    }

    @AfterEach
    void tearDown() {

        SecurityContextHolder.clearContext();
    }

    // ========================================
    // AUTHORIZATION HEADER
    // ========================================

    @Test
    void shouldContinueFilterChainWithoutAuthorizationHeader()
            throws ServletException, IOException {

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void shouldContinueFilterChainWithEmptyAuthorizationHeader()
            throws ServletException, IOException {

        // Arrange
        request.addHeader(AUTHORIZATION, "");

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void shouldContinueFilterChainWithBlankAuthorizationHeader()
            throws ServletException, IOException {

        // Arrange
        request.addHeader(AUTHORIZATION, "   ");

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void shouldIgnoreNonBearerAuthorizationHeader()
            throws ServletException, IOException {

        // Arrange
        request.addHeader(AUTHORIZATION, "Basic credentials");

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void shouldRejectBearerHeaderWithoutToken()
            throws ServletException, IOException {

        // Arrange
        request.addHeader(AUTHORIZATION, BEARER);

        when(jwtUtils.validateAndExtractUsername(""))
                .thenThrow(new IllegalArgumentException("Empty token"));

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verify(jwtUtils).validateAndExtractUsername("");
        verifyNoInteractions(userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(jwtUtils, filterChain);
    }

    // ========================================
    // SUCCESSFUL AUTHENTICATION
    // ========================================

    @Test
    void shouldAuthenticateStandardUserWithValidToken()
            throws ServletException, IOException {

        // Arrange
        prepareValidAuthentication(userDetails);

        // Act
        executeFilter();

        // Assert
        Authentication authentication = getAuthentication();

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertSame(userDetails, authentication.getPrincipal());
        assertEquals(EMAIL, authentication.getName());
        assertNull(authentication.getCredentials());

        assertEquals(
                List.of("ROLE_USER"),
                getAuthorities(authentication)
        );

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verify(userDetailsService).loadUserByUsername(EMAIL);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(jwtUtils, userDetailsService, filterChain);
    }

    @Test
    void shouldAuthenticateAdminWithValidToken()
            throws ServletException, IOException {

        // Arrange
        UserDetailsImpl admin = createUserDetails(true);

        prepareValidAuthentication(admin);

        // Act
        executeFilter();

        // Assert
        Authentication authentication = getAuthentication();

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertSame(admin, authentication.getPrincipal());

        assertEquals(
                List.of("ROLE_USER", "ROLE_ADMIN"),
                getAuthorities(authentication)
        );

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verify(userDetailsService).loadUserByUsername(EMAIL);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(jwtUtils, userDetailsService, filterChain);
    }

    @Test
    void shouldPopulateWebAuthenticationDetails()
            throws ServletException, IOException {

        // Arrange
        request.setRemoteAddr("127.0.0.1");

        HttpSession session = request.getSession();
        assertNotNull(session);

        String sessionId = session.getId();

        prepareValidAuthentication(userDetails);

        // Act
        executeFilter();

        // Assert
        Authentication authentication = getAuthentication();

        assertNotNull(authentication);

        WebAuthenticationDetails details = assertInstanceOf(
                WebAuthenticationDetails.class,
                authentication.getDetails()
        );

        assertEquals("127.0.0.1", details.getRemoteAddress());
        assertEquals(sessionId, details.getSessionId());

        verify(filterChain).doFilter(request, response);

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verify(userDetailsService).loadUserByUsername(EMAIL);
        verifyNoMoreInteractions(jwtUtils, userDetailsService, filterChain);
    }

    // ========================================
    // INVALID JWT SUBJECT
    // ========================================

    @Test
    void shouldRejectTokenWithNullSubject()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn(null);

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    @Test
    void shouldRejectTokenWithEmptySubject()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn("");

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    @Test
    void shouldRejectTokenWithBlankSubject()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn("   ");

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    // ========================================
    // JWT EXCEPTIONS
    // ========================================

    @Test
    void shouldClearAuthenticationWhenTokenIsExpired()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenThrow(new ExpiredJwtException(
                        null,
                        null,
                        "Expired token"
                ));

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    @Test
    void shouldClearAuthenticationWhenTokenIsInvalid()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenThrow(new JwtException("Invalid token"));

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    @Test
    void shouldClearAuthenticationWhenTokenArgumentIsInvalid()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenThrow(new IllegalArgumentException(
                        "Invalid argument"
                ));

        // Act
        executeFilter();

        // Assert
        assertRejectedAuthentication();
    }

    // ========================================
    // AUTHENTICATION EXCEPTIONS
    // ========================================

    @Test
    void shouldClearAuthenticationWhenUserDoesNotExist()
            throws ServletException, IOException {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenThrow(new UsernameNotFoundException(
                        "User not found"
                ));

        // Act
        executeFilter();

        // Assert
        assertNoAuthentication();

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verify(userDetailsService).loadUserByUsername(EMAIL);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(jwtUtils, userDetailsService, filterChain);
    }

    @Test
    void shouldClearAuthenticationAndRethrowUnexpectedException() {

        // Arrange
        addBearerToken();
        setExistingAuthentication();

        RuntimeException unexpectedException =
                new IllegalStateException("Unexpected error");

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenThrow(unexpectedException);

        // Act
        RuntimeException exception = assertThrows(
                IllegalStateException.class,
                this::executeFilter
        );

        // Assert
        assertSame(unexpectedException, exception);
        assertNoAuthentication();

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verify(userDetailsService).loadUserByUsername(EMAIL);
        verifyNoInteractions(filterChain);

        verifyNoMoreInteractions(jwtUtils, userDetailsService);
    }

    // ========================================
    // SECURITY CONTEXT
    // ========================================

    @Test
    void shouldPreserveExistingAuthenticationWithoutToken()
            throws ServletException, IOException {

        // Arrange
        setExistingAuthentication();

        Authentication existingAuthentication =
                getAuthentication();

        // Act
        executeFilter();

        // Assert
        assertSame(
                existingAuthentication,
                getAuthentication()
        );

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    // ========================================
    // FILTER CHAIN
    // ========================================

    @Test
    void shouldPropagateExceptionFromFilterChain()
            throws ServletException, IOException {

        // Arrange
        ServletException expectedException =
                new ServletException("Filter chain error");

        doThrow(expectedException)
                .when(filterChain)
                .doFilter(request, response);

        // Act
        ServletException exception = assertThrows(
                ServletException.class,
                this::executeFilter
        );

        // Assert
        assertSame(expectedException, exception);

        verifyNoInteractions(jwtUtils, userDetailsService);
        verify(filterChain).doFilter(request, response);

        verifyNoMoreInteractions(filterChain);
    }

    // ========================================
    // HELPERS
    // ========================================

    private void executeFilter()
            throws ServletException, IOException {

        authTokenFilter.doFilterInternal(
                request,
                response,
                filterChain
        );
    }

    private void addBearerToken() {

        request.addHeader(AUTHORIZATION, BEARER + TOKEN);
    }

    private void prepareValidAuthentication(
            UserDetailsImpl principal) {

        addBearerToken();

        when(jwtUtils.validateAndExtractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(principal);
    }

    private void setExistingAuthentication() {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    private Authentication getAuthentication() {

        return SecurityContextHolder.getContext()
                .getAuthentication();
    }

    private void assertNoAuthentication() {

        assertNull(getAuthentication());
    }

    private void assertRejectedAuthentication()
            throws ServletException, IOException {

        assertNoAuthentication();

        verify(jwtUtils).validateAndExtractUsername(TOKEN);
        verifyNoInteractions(userDetailsService);
        verify(filterChain).doFilter(request, response);
        verifyNoMoreInteractions(jwtUtils, filterChain);
    }

    private List<String> getAuthorities(
            Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    private UserDetailsImpl createUserDetails(boolean admin) {

        return UserDetailsImpl.builder()
                .id(1L)
                .username(EMAIL)
                .firstName("Test")
                .lastName("User")
                .password("encoded-password")
                .admin(admin)
                .build();
    }
}
