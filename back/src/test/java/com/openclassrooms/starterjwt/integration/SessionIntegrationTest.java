package com.openclassrooms.starterjwt.integration;

import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SessionIntegrationTest extends AbstractIntegrationTest {

    private static final String SESSION_URL = "/api/session";

    private static final String ADMIN_EMAIL = "admin@example.com";
    private static final String USER_EMAIL = "user@example.com";
    private static final String OTHER_EMAIL = "other@example.com";

    private static final String SESSION_NAME = "Morning Yoga";
    private static final String DESCRIPTION = "Integration test session";
    private static final String SESSION_DATE = "2030-06-15T10:00:00Z";

    // =========================================================
    // Session consultation
    // =========================================================

    @Nested
    class SessionReadTests {

        @Test
        void shouldReturnEmptySessionList() throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            getSessions(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void shouldReturnAllSessions() throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            Teacher firstTeacher = createTeacher("Sophie", "Martin");
            Teacher secondTeacher = createTeacher("Jean", "Dupont");

            createSession(
                    "Morning Yoga", firstTeacher, List.of());

            createSession(
                    "Evening Yoga", secondTeacher, List.of());

            getSessions(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[*].name",
                            containsInAnyOrder(
                                    "Morning Yoga",
                                    "Evening Yoga")));
        }

        @Test
        void shouldReturnSessionDetails() throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(user));

            getSession(session.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(session.getId()))
                    .andExpect(jsonPath("$.name").value(SESSION_NAME))
                    .andExpect(jsonPath("$.teacher_id")
                            .value(teacher.getId()))
                    .andExpect(jsonPath("$.description")
                            .value(session.getDescription()))
                    .andExpect(jsonPath("$.date").isString())
                    .andExpect(jsonPath("$.users", hasSize(1)))
                    .andExpect(jsonPath("$.users[0]")
                            .value(user.getId()))
                    .andExpect(jsonPath("$.createdAt").isString())
                    .andExpect(jsonPath("$.updatedAt").isString());
        }

        @Test
        void shouldReturnNotFoundForUnknownSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            getSession(Long.MAX_VALUE, token)
                    .andExpect(status().isNotFound());
        }

        @Test
        void shouldRejectNonNumericSessionId()
                throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            mockMvc.perform(get(SESSION_URL + "/{id}", "invalid")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================
    // Session creation
    // =========================================================

    @Nested
    class SessionCreationTests {

        @Test
        void shouldCreateSessionAsAdministrator()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            String response = postSession(
                    validSessionRequest(teacher.getId()), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.name").value(SESSION_NAME))
                    .andExpect(jsonPath("$.teacher_id")
                            .value(teacher.getId()))
                    .andExpect(jsonPath("$.users", hasSize(0)))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            Long id = objectMapper.readTree(response)
                    .get("id")
                    .asLong();

            Session saved = findSession(id);

            assertAll(
                    () -> assertEquals(SESSION_NAME, saved.getName()),
                    () -> assertEquals(DESCRIPTION, saved.getDescription()),
                    () -> assertEquals(teacher.getId(),
                            saved.getTeacher().getId()),
                    () -> assertEquals(
                            Date.from(Instant.parse(SESSION_DATE)),
                            saved.getDate()),
                    () -> assertTrue(saved.getUsers().isEmpty()),
                    () -> assertEquals(1L, sessionRepository.count())
            );
        }

        @Test
        void shouldIgnoreProvidedSessionId()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session existing = createSession(
                    "Existing Yoga", teacher, List.of());

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("id", existing.getId());

            String response = postSession(request, token)
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            Long newId = objectMapper.readTree(response)
                    .get("id")
                    .asLong();

            assertNotEquals(existing.getId(), newId);
            assertEquals(2L, sessionRepository.count());
            assertEquals("Existing Yoga",
                    findSession(existing.getId()).getName());
        }

        @Test
        void shouldIgnoreProvidedParticipants()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            User user = createUser(USER_EMAIL, false);
            Teacher teacher = createTeacher("Sophie", "Martin");

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("users", List.of(user.getId()));

            postSession(request, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.users", hasSize(0)));

            Session saved = sessionRepository.findAll().getFirst();

            assertTrue(saved.getUsers().isEmpty());
        }

        @Test
        void shouldRejectUnknownTeacher()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            postSession(
                    validSessionRequest(Long.MAX_VALUE), token)
                    .andExpect(status().isNotFound());

            assertEquals(0L, sessionRepository.count());
        }

        @Test
        void shouldIgnoreProvidedAuditDates()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("createdAt", "2000-01-01T00:00:00");
            request.put("updatedAt", "2000-01-01T00:00:00");

            postSession(request, token)
                    .andExpect(status().isOk());

            Session saved = sessionRepository.findAll().getFirst();

            assertNotNull(saved.getCreatedAt());
            assertNotNull(saved.getUpdatedAt());

            assertNotEquals(2000, saved.getCreatedAt().getYear());
            assertNotEquals(2000, saved.getUpdatedAt().getYear());
        }
    }

    // =========================================================
    // Request validation
    // =========================================================

    @Nested
    class SessionValidationTests {

        @ParameterizedTest(name = "[{index}] Invalid field: {0}")
        @MethodSource(
                "com.openclassrooms.starterjwt.integration.SessionIntegrationTest#invalidSessionFields"
        )
        void shouldRejectInvalidSessionFields(
                String field,
                Object value) throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put(field, value);

            postSession(request, token)
                    .andExpect(status().isBadRequest());

            assertEquals(0L, sessionRepository.count());
        }

        @Test
        void shouldRejectMalformedJson() throws Exception {

            // Arrange
            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            // Intentionally malformed JSON to test request rejection.
            String malformedJson = "{invalid-json";

            // Act & Assert
            mockMvc.perform(post(SESSION_URL)
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest());

            assertEquals(0L, sessionRepository.count());
        }
    }

    // =========================================================
    // Session update
    // =========================================================

    @Nested
    class SessionUpdateTests {

        @Test
        void shouldUpdateSessionAsAdministrator()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher firstTeacher = createTeacher("Sophie", "Martin");
            Teacher secondTeacher = createTeacher("Jean", "Dupont");

            Session session = createSession(
                    SESSION_NAME, firstTeacher, List.of());

            Map<String, Object> request =
                    validSessionRequest(secondTeacher.getId());

            request.put("name", "Updated Yoga");
            request.put("description", "Updated description");
            request.put("date", "2030-07-20T14:00:00Z");

            putSession(session.getId(), request, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(session.getId()))
                    .andExpect(jsonPath("$.name").value("Updated Yoga"))
                    .andExpect(jsonPath("$.teacher_id")
                            .value(secondTeacher.getId()));

            Session updated = findSession(session.getId());

            assertAll(
                    () -> assertEquals("Updated Yoga", updated.getName()),
                    () -> assertEquals("Updated description",
                            updated.getDescription()),
                    () -> assertEquals(secondTeacher.getId(),
                            updated.getTeacher().getId()),
                    () -> assertEquals(
                            Date.from(Instant.parse(
                                    "2030-07-20T14:00:00Z")),
                            updated.getDate()),
                    () -> assertEquals(1L, sessionRepository.count())
            );
        }

        @Test
        void shouldPreserveIdentityAndExistingParticipants()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            User participant = createUser(USER_EMAIL, false);
            User other = createUser(OTHER_EMAIL, false);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(participant));

            Session before = findSession(session.getId());

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("id", Long.MAX_VALUE);
            request.put("users", List.of(other.getId()));
            request.put("createdAt", "2000-01-01T00:00:00");

            putSession(session.getId(), request, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(session.getId()))
                    .andExpect(jsonPath("$.users", hasSize(1)))
                    .andExpect(jsonPath("$.users[0]")
                            .value(participant.getId()));

            Session updated = findSession(session.getId());

            assertEquals(
                    List.of(participant.getId()),
                    participantIds(updated));

            assertEquals(before.getCreatedAt(), updated.getCreatedAt());
            assertEquals(1L, sessionRepository.count());
        }

        @Test
        void shouldRejectUpdateOfUnknownSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            putSession(
                    Long.MAX_VALUE,
                    validSessionRequest(teacher.getId()),
                    token)
                    .andExpect(status().isNotFound());

            assertEquals(0L, sessionRepository.count());
        }

        @Test
        void shouldPreserveSessionWhenUpdateIsInvalid()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("name", "");

            putSession(session.getId(), request, token)
                    .andExpect(status().isBadRequest());

            assertEquals(
                    SESSION_NAME,
                    findSession(session.getId()).getName());
        }
    }

    // =========================================================
    // Session deletion
    // =========================================================

    @Nested
    class SessionDeletionTests {

        @Test
        void shouldDeleteSessionAsAdministrator()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            deleteSession(session.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().string(""));

            assertFalse(
                    sessionRepository.existsById(session.getId()));
        }

        @Test
        void shouldReturnNotFoundWhenDeletingUnknownSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            deleteSession(Long.MAX_VALUE, token)
                    .andExpect(status().isNotFound());
        }

        @Test
        void shouldPreserveUsersAndTeacherAfterSessionDeletion()
                throws Exception {

            String token = authenticateUser(
                    createUser(ADMIN_EMAIL, true));

            User user = createUser(USER_EMAIL, false);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(user));

            Session otherSession = createSession(
                    "Evening Yoga", teacher, List.of(user));

            deleteSession(session.getId(), token)
                    .andExpect(status().isOk());

            assertAll(
                    () -> assertFalse(sessionRepository
                            .existsById(session.getId())),
                    () -> assertTrue(userRepository
                            .existsById(user.getId())),
                    () -> assertTrue(teacherRepository
                            .existsById(teacher.getId())),
                    () -> assertEquals(1L, sessionRepository.count()),
                    () -> assertEquals(
                            List.of(user.getId()),
                            participantIds(findSession(
                                    otherSession.getId())))
            );
        }
    }

    // =========================================================
    // Session participation
    // =========================================================

    @Nested
    class SessionParticipationTests {

        @Test
        void shouldAllowUserToParticipate() throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            participate(session.getId(), user.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().string(""));

            assertEquals(
                    List.of(user.getId()),
                    participantIds(findSession(session.getId())));
        }

        @Test
        void shouldPreserveExistingParticipants()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(other));

            participate(session.getId(), user.getId(), token)
                    .andExpect(status().isOk());

            getSession(session.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.users", hasSize(2)))
                    .andExpect(jsonPath("$.users",
                            containsInAnyOrder(
                                    user.getId().intValue(),
                                    other.getId().intValue())));
        }

        @Test
        void shouldRejectDuplicateParticipation()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(user));

            participate(session.getId(), user.getId(), token)
                    .andExpect(status().isBadRequest());

            assertEquals(
                    List.of(user.getId()),
                    participantIds(findSession(session.getId())));
        }

        @Test
        void shouldRejectParticipationInUnknownSession()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            participate(Long.MAX_VALUE, user.getId(), token)
                    .andExpect(status().isNotFound());
        }

        @Test
        void shouldAllowUserToWithdraw() throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(user));

            withdraw(session.getId(), user.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().string(""));

            assertTrue(findSession(session.getId())
                    .getUsers().isEmpty());

            assertTrue(userRepository.existsById(user.getId()));
        }

        @Test
        void shouldPreserveOtherParticipantsWhenWithdrawing()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(user, other));

            withdraw(session.getId(), user.getId(), token)
                    .andExpect(status().isOk());

            assertEquals(
                    List.of(other.getId()),
                    participantIds(findSession(session.getId())));
        }

        @Test
        void shouldRejectWithdrawalWithoutParticipation()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            withdraw(session.getId(), user.getId(), token)
                    .andExpect(status().isBadRequest());

            assertTrue(findSession(session.getId())
                    .getUsers().isEmpty());
        }

        @Test
        void shouldRejectWithdrawalFromUnknownSession()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            withdraw(Long.MAX_VALUE, user.getId(), token)
                    .andExpect(status().isNotFound());
        }

        @Test
        void shouldAllowParticipationAfterWithdrawal()
                throws Exception {

            User user = createUser(USER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            participate(session.getId(), user.getId(), token)
                    .andExpect(status().isOk());

            withdraw(session.getId(), user.getId(), token)
                    .andExpect(status().isOk());

            participate(session.getId(), user.getId(), token)
                    .andExpect(status().isOk());

            assertEquals(
                    List.of(user.getId()),
                    participantIds(findSession(session.getId())));
        }

        @Test
        void shouldAllowAdministratorToParticipate()
                throws Exception {

            User admin = createUser(ADMIN_EMAIL, true);
            String token = authenticateUser(admin);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            participate(session.getId(), admin.getId(), token)
                    .andExpect(status().isOk());

            assertEquals(
                    List.of(admin.getId()),
                    participantIds(findSession(session.getId())));
        }
    }

    // =========================================================
    // Authentication and authorization
    // =========================================================

    @Nested
    class SessionSecurityTests {

        @Test
        void shouldRejectUnauthenticatedSessionList()
                throws Exception {

            mockMvc.perform(get(SESSION_URL))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldRejectUnauthenticatedSessionDetails()
                throws Exception {

            mockMvc.perform(get(SESSION_URL + "/{id}", 1L))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldForbidRegularUserFromCreatingSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            Teacher teacher = createTeacher("Sophie", "Martin");

            postSession(
                    validSessionRequest(teacher.getId()), token)
                    .andExpect(status().isForbidden());

            assertEquals(0L, sessionRepository.count());
        }

        @Test
        void shouldForbidRegularUserFromUpdatingSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            Map<String, Object> request =
                    validSessionRequest(teacher.getId());

            request.put("name", "Unauthorized update");

            putSession(session.getId(), request, token)
                    .andExpect(status().isForbidden());

            assertEquals(
                    SESSION_NAME,
                    findSession(session.getId()).getName());
        }

        @Test
        void shouldForbidRegularUserFromDeletingSession()
                throws Exception {

            String token = authenticateUser(
                    createUser(USER_EMAIL, false));

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            deleteSession(session.getId(), token)
                    .andExpect(status().isForbidden());

            assertTrue(sessionRepository.existsById(session.getId()));
        }

        @ParameterizedTest(name = "[{index}] Administrator: {0}")
        @ValueSource(booleans = {false, true})
        void shouldForbidParticipationForAnotherUser(
                boolean admin) throws Exception {

            User requester = createUser(USER_EMAIL, admin);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(requester);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of());

            participate(session.getId(), other.getId(), token)
                    .andExpect(status().isForbidden());

            assertTrue(findSession(session.getId())
                    .getUsers().isEmpty());
        }

        @ParameterizedTest(name = "[{index}] Administrator: {0}")
        @ValueSource(booleans = {false, true})
        void shouldForbidWithdrawalForAnotherUser(
                boolean admin) throws Exception {

            User requester = createUser(USER_EMAIL, admin);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(requester);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    SESSION_NAME, teacher, List.of(other));

            withdraw(session.getId(), other.getId(), token)
                    .andExpect(status().isForbidden());

            assertEquals(
                    List.of(other.getId()),
                    participantIds(findSession(session.getId())));
        }
    }

    // =========================================================
    // Parameterized test data
    // =========================================================

    @SuppressWarnings("unused")
    static Stream<Arguments> invalidSessionFields() {

        return Stream.of(
                Arguments.of("name", null),
                Arguments.of("name", ""),
                Arguments.of("name", "   "),
                Arguments.of("name", "a".repeat(51)),
                Arguments.of("date", null),
                Arguments.of("teacher_id", null),
                Arguments.of("teacher_id", 0L),
                Arguments.of("teacher_id", -1L),
                Arguments.of("description", null),
                Arguments.of("description", ""),
                Arguments.of("description", "a".repeat(2501))
        );
    }

    // =========================================================
    // Database and request helpers
    // =========================================================

    private Map<String, Object> validSessionRequest(Long teacherId) {

        Map<String, Object> request = new HashMap<>();

        request.put("name", SESSION_NAME);
        request.put("date", SESSION_DATE);
        request.put("teacher_id", teacherId);
        request.put("description", DESCRIPTION);

        return request;
    }

    private Session findSession(Long id) {

        return sessionRepository.findById(id).orElseThrow();
    }

    private List<Long> participantIds(Session session) {

        return session.getUsers()
                .stream()
                .map(User::getId)
                .toList();
    }

    // =========================================================
    // HTTP helpers
    // =========================================================

    private ResultActions getSessions(String token)
            throws Exception {

        return mockMvc.perform(get(SESSION_URL)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions getSession(Long id, String token)
            throws Exception {

        return mockMvc.perform(get(SESSION_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions postSession(
            Map<String, Object> request,
            String token) throws Exception {

        return mockMvc.perform(post(SESSION_URL)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    private ResultActions putSession(
            Long id,
            Map<String, Object> request,
            String token) throws Exception {

        return mockMvc.perform(put(SESSION_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    private ResultActions deleteSession(Long id, String token)
            throws Exception {

        return mockMvc.perform(delete(SESSION_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions participate(
            Long sessionId,
            Long userId,
            String token) throws Exception {

        return mockMvc.perform(post(
                SESSION_URL + "/{id}/participate/{userId}",
                sessionId, userId)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions withdraw(
            Long sessionId,
            Long userId,
            String token) throws Exception {

        return mockMvc.perform(delete(
                SESSION_URL + "/{id}/participate/{userId}",
                sessionId, userId)
                .header("Authorization", "Bearer " + token));
    }
}
