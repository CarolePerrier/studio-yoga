package com.openclassrooms.starterjwt.security.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatabaseUserDetailsServiceTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@test.com";
    private static final String FIRST_NAME = "Test";
    private static final String LAST_NAME = "User";
    private static final String PASSWORD = "encoded-password";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DatabaseUserDetailsService databaseUserDetailsService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(USER_ID)
                .email(EMAIL)
                .firstName(FIRST_NAME)
                .lastName(LAST_NAME)
                .password(PASSWORD)
                .admin(false)
                .build();
    }

    // ========================================
    // LOAD USER BY USERNAME
    // ========================================

    @Test
    void shouldReturnUserDetailsWhenUserExists() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                databaseUserDetailsService.loadUserByUsername(EMAIL);

        // Assert
        assertNotNull(result);
        assertInstanceOf(UserDetailsImpl.class, result);

        verify(userRepository).findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldMapAllUserAttributes() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                databaseUserDetailsService.loadUserByUsername(EMAIL);

        // Assert
        UserDetailsImpl userDetails =
                assertInstanceOf(UserDetailsImpl.class, result);

        assertAll(
                () -> assertEquals(USER_ID, userDetails.getId()),
                () -> assertEquals(EMAIL, userDetails.getUsername()),
                () -> assertEquals(FIRST_NAME, userDetails.getFirstName()),
                () -> assertEquals(LAST_NAME, userDetails.getLastName()),
                () -> assertEquals(PASSWORD, userDetails.getPassword()),
                () -> assertFalse(userDetails.getAdmin())
        );

        verify(userRepository).findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }

    // ========================================
    // AUTHORITIES
    // ========================================

    @Test
    void shouldReturnUserAuthorityForStandardUser() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                databaseUserDetailsService.loadUserByUsername(EMAIL);

        List<String> authorities = result.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Assert
        assertEquals(List.of("ROLE_USER"), authorities);

        verify(userRepository).findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldReturnUserAndAdminAuthoritiesForAdmin() {

        // Arrange
        user.setAdmin(true);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                databaseUserDetailsService.loadUserByUsername(EMAIL);

        List<String> authorities = result.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Assert
        UserDetailsImpl userDetails =
                assertInstanceOf(UserDetailsImpl.class, result);

        assertTrue(userDetails.getAdmin());

        assertEquals(
                List.of("ROLE_USER", "ROLE_ADMIN"),
                authorities
        );

        verify(userRepository).findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }

    // ========================================
    // EXCEPTIONS
    // ========================================

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                UsernameNotFoundException.class,
                () -> databaseUserDetailsService.loadUserByUsername(EMAIL)
        );

        verify(userRepository).findByEmail(EMAIL);

        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldReturnExplicitExceptionMessageWhenUserDoesNotExist() {

        // Arrange
        String unknownEmail = "unknown@test.com";

        when(userRepository.findByEmail(unknownEmail))
                .thenReturn(Optional.empty());

        // Act
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> databaseUserDetailsService
                        .loadUserByUsername(unknownEmail)
        );

        // Assert
        assertEquals(
                "User not found with email: " + unknownEmail,
                exception.getMessage()
        );

        verify(userRepository).findByEmail(unknownEmail);

        verifyNoMoreInteractions(userRepository);
    }

    // ========================================
    // REPOSITORY INTERACTIONS
    // ========================================

    @Test
    void shouldOnlySearchRepositoryByEmail() {

        // Arrange
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        // Act
        databaseUserDetailsService.loadUserByUsername(EMAIL);

        // Assert
        verify(userRepository, times(1)).findByEmail(EMAIL);
        verifyNoMoreInteractions(userRepository);
    }
}
