package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@example.com";
    private static final String OTHER_EMAIL = "other@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(USER_ID);
        user.setEmail(EMAIL);

        userDto = new UserDto();
        userDto.setId(USER_ID);
        userDto.setEmail(EMAIL);
    }

    @Test
    void shouldReturnUserDtoWhenOwner() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        when(userMapper.toDto(user))
                .thenReturn(userDto);

        // Act
        UserDto result = userService.getById(USER_ID, EMAIL);

        // Assert
        assertEquals(userDto, result);

        verify(userRepository).findById(USER_ID);
        verify(userMapper).toDto(user);

        verifyNoInteractions(sessionRepository);
        verifyNoMoreInteractions(userRepository, userMapper);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> userService.getById(USER_ID, EMAIL)
        );

        verifyNoInteractions(userMapper, sessionRepository);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDenyAccessWhenUserIsNotOwner() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> userService.getById(USER_ID, OTHER_EMAIL)
        );

        verifyNoInteractions(userMapper, sessionRepository);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDenyAccessWhenUsernameIsNull() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> userService.getById(USER_ID, null)
        );

        verifyNoInteractions(userMapper, sessionRepository);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDeleteUserAndParticipationsWhenOwner() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act
        userService.delete(USER_ID, EMAIL);

        // Assert
        InOrder order = inOrder(
                userRepository,
                sessionRepository
        );

        order.verify(userRepository).findById(USER_ID);
        order.verify(sessionRepository)
                .deleteParticipationsByUserId(USER_ID);
        order.verify(userRepository).delete(user);

        verifyNoInteractions(userMapper);

        verifyNoMoreInteractions(userRepository, sessionRepository);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingUnknownUser() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> userService.delete(USER_ID, EMAIL)
        );

        verify(userRepository, never()).delete(user);
        verifyNoInteractions(sessionRepository, userMapper);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDenyDeletionWhenUserIsNotOwner() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> userService.delete(USER_ID, OTHER_EMAIL)
        );

        verify(userRepository, never()).delete(user);
        verifyNoInteractions(sessionRepository, userMapper);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDenyDeletionWhenUsernameIsNull() {
        // Arrange
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> userService.delete(USER_ID, null)
        );

        verify(userRepository, never()).delete(user);
        verifyNoInteractions(sessionRepository, userMapper);

        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(userRepository);
    }
}
