package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    private static final Long SESSION_ID = 1L;
    private static final Long TEACHER_ID = 2L;
    private static final Long USER_ID = 3L;
    private static final Long OTHER_USER_ID = 4L;
    private static final Long UNKNOWN_ID = 99L;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SessionMapper sessionMapper;

    @Mock
    private TeacherService teacherService;

    @InjectMocks
    private SessionService sessionService;

    @Captor
    private ArgumentCaptor<Session> sessionCaptor;

    private Session session;
    private SessionDto sessionDto;
    private Teacher teacher;
    private User user;
    private User otherUser;
    private Date sessionDate;

    @BeforeEach
    void setUp() {
        sessionDate = new Date(1800000000000L);

        teacher = new Teacher();
        teacher.setId(TEACHER_ID);
        teacher.setFirstName("Sophie");
        teacher.setLastName("Martin");

        user = new User();
        user.setId(USER_ID);
        user.setEmail("user@example.com");

        otherUser = new User();
        otherUser.setId(OTHER_USER_ID);
        otherUser.setEmail("other@example.com");

        session = Session.builder()
                .id(SESSION_ID)
                .name("Yoga débutant")
                .description("Cours de yoga")
                .date(sessionDate)
                .teacher(teacher)
                .users(new ArrayList<>())
                .build();

        sessionDto = new SessionDto();
        sessionDto.setId(SESSION_ID);
        sessionDto.setName("Yoga débutant");
        sessionDto.setDescription("Cours de yoga");
        sessionDto.setDate(sessionDate);
        sessionDto.setTeacher_id(TEACHER_ID);
        sessionDto.setUsers(new ArrayList<>());
    }

    // ==================================================
    // FIND ALL
    // ==================================================

    @Test
    void shouldReturnAllSessions() {
        // Arrange
        List<Session> sessions = List.of(session);
        List<SessionDto> sessionDtos = List.of(sessionDto);

        when(sessionRepository.findAll())
                .thenReturn(sessions);

        when(sessionMapper.toDto(sessions))
                .thenReturn(sessionDtos);

        // Act
        List<SessionDto> result = sessionService.findAll();

        // Assert
        assertEquals(sessionDtos, result);

        verify(sessionRepository).findAll();
        verify(sessionMapper).toDto(sessions);

        verifyNoInteractions(userRepository, teacherService);
        verifyNoMoreInteractions(sessionRepository, sessionMapper);
    }

    @Test
    void shouldReturnEmptyListWhenNoSessionsExist() {
        // Arrange
        List<Session> sessions = List.of();

        when(sessionRepository.findAll())
                .thenReturn(sessions);

        when(sessionMapper.toDto(sessions))
                .thenReturn(List.of());

        // Act
        List<SessionDto> result = sessionService.findAll();

        // Assert
        assertTrue(result.isEmpty());

        verify(sessionRepository).findAll();
        verify(sessionMapper).toDto(sessions);

        verifyNoInteractions(userRepository, teacherService);
        verifyNoMoreInteractions(sessionRepository, sessionMapper);
    }

    // ==================================================
    // GET BY ID
    // ==================================================

    @Test
    void shouldReturnSessionDtoById() {
        // Arrange
        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        when(sessionMapper.toDto(session))
                .thenReturn(sessionDto);

        // Act
        SessionDto result = sessionService.getById(SESSION_ID);

        // Assert
        assertEquals(sessionDto, result);

        verify(sessionRepository).findById(SESSION_ID);
        verify(sessionMapper).toDto(session);

        verifyNoInteractions(userRepository, teacherService);
        verifyNoMoreInteractions(sessionRepository, sessionMapper);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenSessionDoesNotExist() {
        // Arrange
        when(sessionRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.getById(UNKNOWN_ID)
        );

        verifyNoInteractions(sessionMapper);

        verifyNoInteractions(userRepository, teacherService);
        verify(sessionRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    // ==================================================
    // CREATE
    // ==================================================

    @Test
    void shouldCreateSessionWithTeacher() {
        // Arrange
        session.setUsers(new ArrayList<>(List.of(user)));
        session.setTeacher(null);

        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(session);

        when(teacherService.findById(TEACHER_ID))
                .thenReturn(teacher);

        when(sessionRepository.save(any(Session.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(sessionMapper.toDto(session))
                .thenReturn(sessionDto);

        // Act
        SessionDto result = sessionService.create(sessionDto);

        // Assert
        assertEquals(sessionDto, result);

        verify(sessionRepository).save(sessionCaptor.capture());

        Session savedSession = sessionCaptor.getValue();

        assertNull(savedSession.getId());
        assertSame(teacher, savedSession.getTeacher());
        assertNotNull(savedSession.getUsers());
        assertTrue(savedSession.getUsers().isEmpty());

        verify(teacherService).findById(TEACHER_ID);
        verify(sessionMapper).toDto(session);

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verifyNoMoreInteractions(sessionRepository, sessionMapper, teacherService);
    }

    @Test
    void shouldCreateSessionWithoutTeacherId() {
        // Arrange
        sessionDto.setTeacher_id(null);
        session.setTeacher(null);

        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(session);

        when(sessionRepository.save(any(Session.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(sessionMapper.toDto(session))
                .thenReturn(sessionDto);

        // Act
        SessionDto result = sessionService.create(sessionDto);

        // Assert
        assertEquals(sessionDto, result);

        verify(sessionRepository).save(sessionCaptor.capture());

        Session savedSession = sessionCaptor.getValue();

        assertNull(savedSession.getTeacher());
        assertNull(savedSession.getId());
        assertTrue(savedSession.getUsers().isEmpty());

        verifyNoInteractions(teacherService);

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verify(sessionMapper).toDto(session);
        verifyNoMoreInteractions(sessionRepository, sessionMapper);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCreatingWithUnknownTeacher() {
        // Arrange
        sessionDto.setTeacher_id(UNKNOWN_ID);

        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(session);

        when(teacherService.findById(UNKNOWN_ID))
                .thenThrow(new NotFoundException());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.create(sessionDto)
        );

        verifyNoInteractions(sessionRepository);

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verify(teacherService).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionMapper, teacherService);
    }

    // ==================================================
    // UPDATE
    // ==================================================

    @Test
    void shouldUpdateSessionAndPreserveExistingParticipants() {
        // Arrange
        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 1, 10, 0);

        session.setCreatedAt(createdAt);
        session.getUsers().add(user);

        Teacher newTeacher = new Teacher();
        newTeacher.setId(5L);

        Date newDate = new Date(1800100000000L);

        Session updatedSession = Session.builder()
                .id(UNKNOWN_ID)
                .name("Yoga avancé")
                .description("Nouveau cours")
                .date(newDate)
                .users(new ArrayList<>(List.of(otherUser)))
                .build();

        sessionDto.setTeacher_id(5L);
        sessionDto.setName("Yoga avancé");
        sessionDto.setDescription("Nouveau cours");
        sessionDto.setDate(newDate);
        sessionDto.setUsers(List.of(OTHER_USER_ID));

        SessionDto responseDto = new SessionDto();
        responseDto.setId(SESSION_ID);
        responseDto.setName("Yoga avancé");
        responseDto.setUsers(List.of(USER_ID));

        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(updatedSession);

        when(teacherService.findById(5L))
                .thenReturn(newTeacher);

        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        when(sessionRepository.save(any(Session.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(sessionMapper.toDto(session))
                .thenReturn(responseDto);

        // Act
        SessionDto result =
                sessionService.update(SESSION_ID, sessionDto);

        // Assert
        assertEquals(responseDto, result);

        verify(sessionRepository).save(sessionCaptor.capture());

        Session savedSession = sessionCaptor.getValue();

        assertSame(session, savedSession);
        assertEquals(SESSION_ID, savedSession.getId());
        assertEquals("Yoga avancé", savedSession.getName());
        assertEquals("Nouveau cours", savedSession.getDescription());
        assertEquals(newDate, savedSession.getDate());
        assertSame(newTeacher, savedSession.getTeacher());
        assertEquals(createdAt, savedSession.getCreatedAt());

        assertEquals(1, savedSession.getUsers().size());
        assertSame(user, savedSession.getUsers().get(0));

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verify(teacherService).findById(5L);
        verify(sessionRepository).findById(SESSION_ID);
        verify(sessionMapper).toDto(session);
        verifyNoMoreInteractions(sessionRepository, sessionMapper, teacherService);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingUnknownSession() {
        // Arrange
        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(session);

        when(teacherService.findById(TEACHER_ID))
                .thenReturn(teacher);

        when(sessionRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.update(UNKNOWN_ID, sessionDto)
        );

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verify(teacherService).findById(TEACHER_ID);
        verify(sessionRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository, sessionMapper, teacherService);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingWithUnknownTeacher() {
        // Arrange
        sessionDto.setTeacher_id(UNKNOWN_ID);

        when(sessionMapper.toEntity(sessionDto))
                .thenReturn(session);

        when(teacherService.findById(UNKNOWN_ID))
                .thenThrow(new NotFoundException());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.update(SESSION_ID, sessionDto)
        );

        verifyNoInteractions(sessionRepository);

        verifyNoInteractions(userRepository);
        verify(sessionMapper).toEntity(sessionDto);
        verify(teacherService).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionMapper, teacherService);
    }

    // ==================================================
    // DELETE
    // ==================================================

    @Test
    void shouldDeleteExistingSession() {
        // Arrange
        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        // Act
        sessionService.delete(SESSION_ID);

        // Assert
        verify(sessionRepository).findById(SESSION_ID);
        verify(sessionRepository).delete(session);

        verifyNoInteractions(userRepository, sessionMapper, teacherService);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingUnknownSession() {
        // Arrange
        when(sessionRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.delete(UNKNOWN_ID)
        );

        verify(sessionRepository, never())
                .delete(any(Session.class));

        verifyNoInteractions(userRepository, sessionMapper, teacherService);
        verify(sessionRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    // ==================================================
    // PARTICIPATE
    // ==================================================

    @Test
    void shouldAddUserToSession() {
        // Arrange
        session.getUsers().add(otherUser);

        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act
        sessionService.participate(
                SESSION_ID, USER_ID, USER_ID
        );

        // Assert
        assertEquals(2, session.getUsers().size());
        assertTrue(session.getUsers().contains(user));
        assertTrue(session.getUsers().contains(otherUser));

        verify(sessionRepository).save(session);

        verifyNoInteractions(sessionMapper, teacherService);
        verify(sessionRepository).findById(SESSION_ID);
        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(sessionRepository, userRepository);
    }

    @Test
    void shouldRejectDuplicateParticipation() {
        // Arrange
        session.getUsers().add(user);

        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(
                BadRequestException.class,
                () -> sessionService.participate(
                        SESSION_ID, USER_ID, USER_ID
                )
        );

        assertEquals(1, session.getUsers().size());

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(sessionMapper, teacherService);
        verify(sessionRepository).findById(SESSION_ID);
        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(sessionRepository, userRepository);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenParticipatingInUnknownSession() {
        // Arrange
        when(sessionRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.participate(
                        UNKNOWN_ID, USER_ID, USER_ID
                )
        );

        verifyNoInteractions(userRepository);

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(sessionMapper, teacherService);
        verify(sessionRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenParticipantDoesNotExist() {
        // Arrange
        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.participate(
                        SESSION_ID, UNKNOWN_ID, UNKNOWN_ID
                )
        );

        assertTrue(session.getUsers().isEmpty());

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(sessionMapper, teacherService);
        verify(sessionRepository).findById(SESSION_ID);
        verify(userRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository, userRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = 4L)
    void shouldDenyParticipationForUnauthorizedUser(Long authenticatedUserId) {
        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> sessionService.participate(
                        SESSION_ID, USER_ID, authenticatedUserId
                )
        );

        verifyNoInteractions(sessionRepository, userRepository);

        verifyNoInteractions(sessionMapper, teacherService);
    }

    // ==================================================
    // NO LONGER PARTICIPATE
    // ==================================================

    @Test
    void shouldRemoveOnlyRequestedParticipant() {
        // Arrange
        session.getUsers().add(user);
        session.getUsers().add(otherUser);

        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        // Act
        sessionService.noLongerParticipate(
                SESSION_ID, USER_ID, USER_ID
        );

        // Assert
        assertEquals(1, session.getUsers().size());
        assertFalse(session.getUsers().contains(user));
        assertTrue(session.getUsers().contains(otherUser));

        verify(sessionRepository).save(session);

        verifyNoInteractions(userRepository, sessionMapper, teacherService);
        verify(sessionRepository).findById(SESSION_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void shouldRejectCancellationWhenUserIsNotParticipant() {
        // Arrange
        session.getUsers().add(otherUser);

        when(sessionRepository.findById(SESSION_ID))
                .thenReturn(Optional.of(session));

        // Act & Assert
        assertThrows(
                BadRequestException.class,
                () -> sessionService.noLongerParticipate(
                        SESSION_ID, USER_ID, USER_ID
                )
        );

        assertEquals(1, session.getUsers().size());
        assertTrue(session.getUsers().contains(otherUser));

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(userRepository, sessionMapper, teacherService);
        verify(sessionRepository).findById(SESSION_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCancellingUnknownSession() {
        // Arrange
        when(sessionRepository.findById(UNKNOWN_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                NotFoundException.class,
                () -> sessionService.noLongerParticipate(
                        UNKNOWN_ID, USER_ID, USER_ID
                )
        );

        verify(sessionRepository, never())
                .save(any(Session.class));

        verifyNoInteractions(userRepository, sessionMapper, teacherService);
        verify(sessionRepository).findById(UNKNOWN_ID);
        verifyNoMoreInteractions(sessionRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = 4L)
    void shouldDenyCancellationForUnauthorizedUser(Long authenticatedUserId) {
        // Act & Assert
        assertThrows(
                AccessDeniedException.class,
                () -> sessionService.noLongerParticipate(
                        SESSION_ID, USER_ID, authenticatedUserId
                )
        );

        verifyNoInteractions(sessionRepository, userRepository);

        verifyNoInteractions(sessionMapper, teacherService);
    }
}
