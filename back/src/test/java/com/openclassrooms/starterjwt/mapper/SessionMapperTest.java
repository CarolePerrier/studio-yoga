package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SessionMapperTest {

    private static final Long SESSION_ID = 1L;
    private static final Long TEACHER_ID = 2L;
    private static final Long FIRST_USER_ID = 3L;
    private static final Long SECOND_USER_ID = 4L;

    private static final LocalDateTime CREATED_AT =
            LocalDateTime.of(2026, 1, 10, 10, 0);

    private static final LocalDateTime UPDATED_AT =
            LocalDateTime.of(2026, 2, 15, 14, 30);

    private final SessionMapper sessionMapper =
            Mappers.getMapper(SessionMapper.class);

    private Session session;
    private SessionDto sessionDto;
    private Teacher teacher;
    private User firstUser;
    private User secondUser;

    @BeforeEach
    void setUp() {

        teacher = Teacher.builder()
                .id(TEACHER_ID)
                .firstName("Sophie")
                .lastName("Martin")
                .build();

        firstUser = User.builder()
                .id(FIRST_USER_ID)
                .email("first@example.com")
                .firstName("First")
                .lastName("User")
                .password("encoded-password")
                .admin(false)
                .build();

        secondUser = User.builder()
                .id(SECOND_USER_ID)
                .email("second@example.com")
                .firstName("Second")
                .lastName("User")
                .password("encoded-password")
                .admin(false)
                .build();

        Date sessionDate = Date.from(
                Instant.parse("2026-06-15T10:00:00Z")
        );

        session = Session.builder()
                .id(SESSION_ID)
                .name("Yoga session")
                .date(sessionDate)
                .description("Yoga session description")
                .teacher(teacher)
                .users(List.of(firstUser, secondUser))
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        sessionDto = new SessionDto();

        sessionDto.setId(SESSION_ID);
        sessionDto.setName("Yoga session");
        sessionDto.setDate(sessionDate);
        sessionDto.setDescription("Yoga session description");
        sessionDto.setTeacher_id(TEACHER_ID);
        sessionDto.setUsers(
                List.of(FIRST_USER_ID, SECOND_USER_ID)
        );
        sessionDto.setCreatedAt(CREATED_AT);
        sessionDto.setUpdatedAt(UPDATED_AT);
    }

    // ==================================================
    // ENTITY TO DTO
    // ==================================================

    @Test
    void shouldConvertSessionToDto() {

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertSessionDto(result, session);

        assertEquals(TEACHER_ID, result.getTeacher_id());

        assertEquals(
                List.of(FIRST_USER_ID, SECOND_USER_ID),
                result.getUsers()
        );
    }

    @Test
    void shouldReturnNullWhenSessionIsNull() {

        SessionDto result =
                sessionMapper.toDto((Session) null);

        assertNull(result);
    }

    @Test
    void shouldReturnNullTeacherIdWhenTeacherIsNull() {

        // Arrange
        session.setTeacher(null);

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertNotNull(result);
        assertNull(result.getTeacher_id());
    }

    @Test
    void shouldReturnNullTeacherIdWhenTeacherHasNoId() {

        // Arrange
        teacher.setId(null);

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertNotNull(result);
        assertNull(result.getTeacher_id());
    }

    @Test
    void shouldReturnEmptyUserListWhenUsersAreNull() {

        // Arrange
        session.setUsers(null);

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertNotNull(result.getUsers());
        assertTrue(result.getUsers().isEmpty());
    }

    @Test
    void shouldReturnEmptyUserListWhenUsersAreEmpty() {

        // Arrange
        session.setUsers(List.of());

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertNotNull(result.getUsers());
        assertTrue(result.getUsers().isEmpty());
    }

    @Test
    void shouldConvertSingleUserToUserId() {

        // Arrange
        session.setUsers(List.of(firstUser));

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertEquals(
                List.of(FIRST_USER_ID),
                result.getUsers()
        );
    }

    @Test
    void shouldPreserveUserIdOrder() {

        // Arrange
        session.setUsers(List.of(secondUser, firstUser));

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertEquals(
                List.of(SECOND_USER_ID, FIRST_USER_ID),
                result.getUsers()
        );
    }

    @Test
    void shouldPreserveNullUserId() {

        // Arrange
        firstUser.setId(null);
        session.setUsers(List.of(firstUser));

        // Act
        SessionDto result = sessionMapper.toDto(session);

        // Assert
        assertNotNull(result.getUsers());
        assertEquals(1, result.getUsers().size());
        assertNull(result.getUsers().getFirst());
    }

    // ==================================================
    // DTO TO ENTITY
    // ==================================================

    @Test
    void shouldConvertDtoToSession() {

        // Act
        Session result = sessionMapper.toEntity(sessionDto);

        // Assert
        assertSession(result, sessionDto);
    }

    @Test
    void shouldReturnNullWhenSessionDtoIsNull() {

        Session result =
                sessionMapper.toEntity((SessionDto) null);

        assertNull(result);
    }

    @Test
    void shouldIgnoreManagedFieldsWhenConvertingDtoToEntity() {

        // Act
        Session result = sessionMapper.toEntity(sessionDto);

        // Assert
        assertNotNull(result);

        assertAll(
                () -> assertNull(result.getId()),
                () -> assertNull(result.getTeacher()),
                () -> assertNull(result.getUsers()),
                () -> assertNull(result.getCreatedAt()),
                () -> assertNull(result.getUpdatedAt())
        );
    }

    // ==================================================
    // ENTITY LIST TO DTO LIST
    // ==================================================

    @Test
    void shouldConvertSessionListToDtoList() {

        // Arrange
        Session secondSession = Session.builder()
                .id(5L)
                .name("Pilates session")
                .date(session.getDate())
                .description("Pilates description")
                .teacher(teacher)
                .users(List.of(secondUser))
                .createdAt(CREATED_AT)
                .updatedAt(UPDATED_AT)
                .build();

        // Act
        List<SessionDto> result = sessionMapper.toDto(
                List.of(session, secondSession)
        );

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        assertSessionDto(result.get(0), session);
        assertSessionDto(result.get(1), secondSession);

        assertEquals(
                List.of(FIRST_USER_ID, SECOND_USER_ID),
                result.get(0).getUsers()
        );

        assertEquals(
                List.of(SECOND_USER_ID),
                result.get(1).getUsers()
        );

        assertEquals(
                TEACHER_ID,
                result.get(0).getTeacher_id()
        );

        assertEquals(
                TEACHER_ID,
                result.get(1).getTeacher_id()
        );
    }

    @Test
    void shouldReturnEmptyDtoListWhenSessionListIsEmpty() {

        List<SessionDto> result =
                sessionMapper.toDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenSessionListIsNull() {

        List<SessionDto> result =
                sessionMapper.toDto((List<Session>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInSessionList() {

        List<SessionDto> result = sessionMapper.toDto(
                Arrays.asList(session, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertSessionDto(result.get(0), session);
        assertNull(result.get(1));
    }

    // ==================================================
    // DTO LIST TO ENTITY LIST
    // ==================================================

    @Test
    void shouldConvertDtoListToSessionList() {

        // Arrange
        SessionDto secondSessionDto = new SessionDto();

        secondSessionDto.setId(5L);
        secondSessionDto.setName("Pilates session");
        secondSessionDto.setDate(sessionDto.getDate());
        secondSessionDto.setDescription("Pilates description");
        secondSessionDto.setTeacher_id(TEACHER_ID);
        secondSessionDto.setUsers(List.of(SECOND_USER_ID));
        secondSessionDto.setCreatedAt(CREATED_AT);
        secondSessionDto.setUpdatedAt(UPDATED_AT);

        // Act
        List<Session> result = sessionMapper.toEntity(
                List.of(sessionDto, secondSessionDto)
        );

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        assertSession(result.get(0), sessionDto);
        assertSession(result.get(1), secondSessionDto);
    }

    @Test
    void shouldReturnEmptyEntityListWhenDtoListIsEmpty() {

        List<Session> result =
                sessionMapper.toEntity(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenDtoListIsNull() {

        List<Session> result =
                sessionMapper.toEntity((List<SessionDto>) null);

        assertNull(result);
    }

    @Test
    void shouldPreserveNullElementsInDtoList() {

        List<Session> result = sessionMapper.toEntity(
                Arrays.asList(sessionDto, null)
        );

        assertNotNull(result);
        assertEquals(2, result.size());

        assertSession(result.get(0), sessionDto);
        assertNull(result.get(1));
    }

    // ==================================================
    // ASSERTION HELPERS
    // ==================================================

    private void assertSessionDto(
            SessionDto actual,
            Session expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getId(), actual.getId()),
                () -> assertEquals(
                        expected.getName(), actual.getName()),
                () -> assertEquals(
                        expected.getDate(), actual.getDate()),
                () -> assertEquals(
                        expected.getDescription(),
                        actual.getDescription()),
                () -> assertEquals(
                        expected.getCreatedAt(),
                        actual.getCreatedAt()),
                () -> assertEquals(
                        expected.getUpdatedAt(),
                        actual.getUpdatedAt())
        );
    }

    private void assertSession(
            Session actual,
            SessionDto expected) {

        assertNotNull(actual);

        assertAll(
                () -> assertEquals(
                        expected.getName(), actual.getName()),
                () -> assertEquals(
                        expected.getDate(), actual.getDate()),
                () -> assertEquals(
                        expected.getDescription(),
                        actual.getDescription()),
                () -> assertNull(actual.getId()),
                () -> assertNull(actual.getTeacher()),
                () -> assertNull(actual.getUsers()),
                () -> assertNull(actual.getCreatedAt()),
                () -> assertNull(actual.getUpdatedAt())
        );
    }
}
