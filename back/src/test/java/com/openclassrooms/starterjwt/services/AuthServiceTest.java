package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.payload.response.JwtResponse;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;
import com.openclassrooms.starterjwt.repository.UserRepository;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@example.com";
    private static final String FIRST_NAME = "Sophie";
    private static final String LAST_NAME = "Martin";
    private static final String PASSWORD = "testPassword123";
    private static final String ENCODED_PASSWORD = "encoded-password";
    private static final String JWT_TOKEN = "test-jwt-token";

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    @Captor
    private ArgumentCaptor<Authentication> authenticationCaptor;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private LoginRequest loginRequest;
    private SignupRequest signupRequest;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        loginRequest = new LoginRequest();
        loginRequest.setEmail(EMAIL);
        loginRequest.setPassword(PASSWORD);

        signupRequest = new SignupRequest();
        signupRequest.setEmail(EMAIL);
        signupRequest.setFirstName(FIRST_NAME);
        signupRequest.setLastName(LAST_NAME);
        signupRequest.setPassword(PASSWORD);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ==================================================
    // AUTHENTICATION
    // ==================================================

    @Test
    void shouldAuthenticateStandardUser() {
        // Arrange
        mockSuccessfulAuthentication(false);

        // Act
        JwtResponse result =
                authService.authenticateUser(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals(JWT_TOKEN, result.getToken());
        assertEquals("Bearer", result.getType());
        assertEquals(USER_ID, result.getId());
        assertEquals(EMAIL, result.getUsername());
        assertEquals(FIRST_NAME, result.getFirstName());
        assertEquals(LAST_NAME, result.getLastName());
        assertEquals(Boolean.FALSE, result.getAdmin());

        assertSame(
                authentication,
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(authenticationManager)
                .authenticate(authenticationCaptor.capture());

        Authentication submittedAuthentication =
                authenticationCaptor.getValue();

        assertInstanceOf(
                UsernamePasswordAuthenticationToken.class,
                submittedAuthentication
        );

        assertEquals(
                EMAIL,
                submittedAuthentication.getPrincipal()
        );

        assertEquals(
                PASSWORD,
                submittedAuthentication.getCredentials()
        );

        assertFalse(submittedAuthentication.isAuthenticated());

        verify(jwtUtils).generateJwtToken(authentication);
        verifyNoInteractions(passwordEncoder, userRepository);

        verify(authentication).getPrincipal();
        verifyNoMoreInteractions(authenticationManager, jwtUtils, authentication);
    }

    @Test
    void shouldAuthenticateAdminUser() {
        // Arrange
        mockSuccessfulAuthentication(true);

        // Act
        JwtResponse result =
                authService.authenticateUser(loginRequest);

        // Assert
        assertEquals(Boolean.TRUE, result.getAdmin());
        assertEquals(JWT_TOKEN, result.getToken());

        assertSame(
                authentication,
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtUtils).generateJwtToken(authentication);

        verifyNoInteractions(passwordEncoder, userRepository);
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(authentication).getPrincipal();
        verifyNoMoreInteractions(authenticationManager, jwtUtils, authentication);
    }

    @Test
    void shouldTreatNullAdminAsFalse() {
        // Arrange
        mockSuccessfulAuthentication(null);

        // Act
        JwtResponse result =
                authService.authenticateUser(loginRequest);

        // Assert
        assertEquals(Boolean.FALSE, result.getAdmin());
        assertEquals(JWT_TOKEN, result.getToken());

        verify(jwtUtils).generateJwtToken(authentication);

        verifyNoInteractions(passwordEncoder, userRepository);
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(authentication).getPrincipal();
        verifyNoMoreInteractions(authenticationManager, jwtUtils, authentication);
    }

    @Test
    void shouldRejectInvalidCredentials() {
        // Arrange
        when(authenticationManager.authenticate(
                any(Authentication.class)))
                .thenThrow(new BadCredentialsException(
                        "Invalid credentials"
                ));

        // Act & Assert
        assertThrows(
                BadCredentialsException.class,
                () -> authService.authenticateUser(loginRequest)
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(
                jwtUtils,
                passwordEncoder,
                userRepository
        );

        verifyNoInteractions(authentication);
        verify(authenticationManager).authenticate(any(Authentication.class));
        verifyNoMoreInteractions(authenticationManager);
    }

    // ==================================================
    // REGISTRATION
    // ==================================================

    @Test
    void shouldRegisterNewUser() {
        // Arrange
        mockSuccessfulRegistration();

        // Act
        MessageResponse result =
                authService.registerUser(signupRequest);

        // Assert
        assertNotNull(result);

        assertEquals(
                "User registered successfully!",
                result.getMessage()
        );

        verify(userRepository).existsByEmail(EMAIL);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertNull(savedUser.getId());
        assertEquals(EMAIL, savedUser.getEmail());
        assertEquals(FIRST_NAME, savedUser.getFirstName());
        assertEquals(LAST_NAME, savedUser.getLastName());

        verifyNoInteractions(authenticationManager, jwtUtils);

        verifyNoInteractions(authentication);
        verify(passwordEncoder).encode(PASSWORD);
        verifyNoMoreInteractions(passwordEncoder, userRepository);
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(true);

        // Act
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.registerUser(signupRequest)
        );

        // Assert
        assertEquals(
                "Error: Email is already taken!",
                exception.getMessage()
        );

        verify(userRepository).existsByEmail(EMAIL);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                authenticationManager,
                jwtUtils
        );

        verifyNoInteractions(authentication);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldEncodePasswordBeforeSavingUser() {
        // Arrange
        mockSuccessfulRegistration();

        // Act
        authService.registerUser(signupRequest);

        // Assert
        InOrder order = inOrder(
                userRepository,
                passwordEncoder
        );

        order.verify(userRepository).existsByEmail(EMAIL);
        order.verify(passwordEncoder).encode(PASSWORD);
        order.verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals(
                ENCODED_PASSWORD,
                savedUser.getPassword()
        );

        assertNotEquals(
                PASSWORD,
                savedUser.getPassword()
        );

        verifyNoInteractions(authenticationManager, jwtUtils, authentication);
        verifyNoMoreInteractions(passwordEncoder, userRepository);
    }

    @Test
    void shouldRegisterUserWithoutAdminPrivileges() {
        // Arrange
        mockSuccessfulRegistration();

        // Act
        authService.registerUser(signupRequest);

        // Assert
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertFalse(savedUser.isAdmin());

        verifyNoInteractions(authenticationManager, jwtUtils, authentication);
        verify(userRepository).existsByEmail(EMAIL);
        verify(passwordEncoder).encode(PASSWORD);
        verifyNoMoreInteractions(passwordEncoder, userRepository);
    }

    @Test
    void shouldNotSaveUserWhenPasswordEncodingFails() {
        // Arrange
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        IllegalStateException encodingException =
                new IllegalStateException("Password encoding failed");

        when(passwordEncoder.encode(PASSWORD))
                .thenThrow(encodingException);

        // Act
        IllegalStateException result = assertThrows(
                IllegalStateException.class,
                () -> authService.registerUser(signupRequest)
        );

        // Assert
        assertSame(encodingException, result);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(authenticationManager, jwtUtils);

        verifyNoInteractions(authentication);
        verify(userRepository).existsByEmail(EMAIL);
        verify(passwordEncoder).encode(PASSWORD);
        verifyNoMoreInteractions(passwordEncoder, userRepository);
    }

    @Test
    void shouldPropagateExceptionWhenUserSavingFails() {
        // Arrange
        mockSuccessfulRegistration();

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Database constraint violation"
                );

        when(userRepository.save(any(User.class)))
                .thenThrow(databaseException);

        // Act
        DataIntegrityViolationException result = assertThrows(
                DataIntegrityViolationException.class,
                () -> authService.registerUser(signupRequest)
        );

        // Assert
        assertSame(databaseException, result);

        verify(userRepository).save(any(User.class));
        verifyNoInteractions(authenticationManager, jwtUtils);

        verifyNoInteractions(authentication);
        verify(userRepository).existsByEmail(EMAIL);
        verify(passwordEncoder).encode(PASSWORD);
        verifyNoMoreInteractions(passwordEncoder, userRepository);
    }

    // ==================================================
    // TEST HELPERS
    // ==================================================

    private void mockSuccessfulAuthentication(Boolean admin) {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(USER_ID)
                .username(EMAIL)
                .firstName(FIRST_NAME)
                .lastName(LAST_NAME)
                .password(ENCODED_PASSWORD)
                .admin(admin)
                .build();

        when(authenticationManager.authenticate(
                any(Authentication.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(jwtUtils.generateJwtToken(authentication))
                .thenReturn(JWT_TOKEN);
    }

    private void mockSuccessfulRegistration() {
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(ENCODED_PASSWORD);
    }
}
