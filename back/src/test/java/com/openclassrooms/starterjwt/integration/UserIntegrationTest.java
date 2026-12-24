package com.openclassrooms.starterjwt.integration;

import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserIntegrationTest extends AbstractIntegrationTest {

    private static final String USER_URL = "/api/user";

    private static final String OWNER_EMAIL = "owner@example.com";
    private static final String OTHER_EMAIL = "other@example.com";

    // =========================================================
    // User details
    // =========================================================

    @Nested
    class UserDetailsTests {

        @Test
        void shouldReturnOwnAccount() throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act & Assert
            getUser(user.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(user.getId()))
                    .andExpect(jsonPath("$.email").value(OWNER_EMAIL))
                    .andExpect(jsonPath("$.firstName").value("Test"))
                    .andExpect(jsonPath("$.lastName").value("User"))
                    .andExpect(jsonPath("$.admin").value(false));
        }

        @Test
        void shouldReturnAdministratorOwnAccount()
                throws Exception {

            // Arrange
            User admin = createUser(OWNER_EMAIL, true);
            String token = authenticateUser(admin);

            // Act & Assert
            getUser(admin.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(admin.getId()))
                    .andExpect(jsonPath("$.admin").value(true));
        }

        @Test
        void shouldNeverExposePassword() throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act & Assert
            getUser(user.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.password").doesNotExist())
                    .andExpect(jsonPath("$.createdAt").isString())
                    .andExpect(jsonPath("$.updatedAt").isString());
        }

        @Test
        void shouldReturnNotFoundForUnknownUser()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act & Assert
            getUser(Long.MAX_VALUE, token)
                    .andExpect(status().isNotFound());
        }
    }

    // =========================================================
    // User deletion
    // =========================================================

    @Nested
    class UserDeletionTests {

        @Test
        void shouldDeleteOwnAccount() throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act
            deleteUser(user.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().string(""));

            // Assert
            assertFalse(userRepository.existsById(user.getId()));
            assertFalse(userRepository.existsByEmail(OWNER_EMAIL));
        }

        @Test
        void shouldReturnNotFoundWhenDeletingUnknownUser()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act
            deleteUser(Long.MAX_VALUE, token)
                    .andExpect(status().isNotFound());

            // Assert
            assertTrue(userRepository.existsById(user.getId()));
        }

        @Test
        void shouldRejectTokenAfterAccountDeletion()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act
            deleteUser(user.getId(), token)
                    .andExpect(status().isOk());

            // Assert
            getUser(user.getId(), token)
                    .andExpect(status().isUnauthorized());
        }
    }

    // =========================================================
    // Authentication and authorization
    // =========================================================

    @Nested
    class UserSecurityTests {

        @Test
        void shouldRejectUnauthenticatedAccountAccess()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);

            // Act & Assert
            mockMvc.perform(get(
                            USER_URL + "/{id}", user.getId()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldRejectUnauthenticatedAccountDeletion()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);

            // Act
            mockMvc.perform(delete(
                            USER_URL + "/{id}", user.getId()))
                    .andExpect(status().isUnauthorized());

            // Assert
            assertTrue(userRepository.existsById(user.getId()));
        }

        @ParameterizedTest(name = "[{index}] Administrator: {0}")
        @ValueSource(booleans = {false, true})
        void shouldForbidAccessToAnotherAccount(boolean admin)
                throws Exception {

            // Arrange
            User requester = createUser(OWNER_EMAIL, admin);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(requester);

            // Act & Assert
            getUser(other.getId(), token)
                    .andExpect(status().isForbidden());
        }

        @ParameterizedTest(name = "[{index}] Administrator: {0}")
        @ValueSource(booleans = {false, true})
        void shouldForbidDeletionOfAnotherAccount(boolean admin)
                throws Exception {

            // Arrange
            User requester = createUser(OWNER_EMAIL, admin);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(requester);

            // Act
            deleteUser(other.getId(), token)
                    .andExpect(status().isForbidden());

            // Assert
            assertTrue(userRepository.existsById(other.getId()));
            assertTrue(userRepository.existsById(requester.getId()));
        }

        @Test
        void shouldRejectNonNumericIdForAccountAccess()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act & Assert
            mockMvc.perform(get(USER_URL + "/{id}", "invalid")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldRejectNonNumericIdForAccountDeletion()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            // Act
            mockMvc.perform(delete(USER_URL + "/{id}", "invalid")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isBadRequest());

            // Assert
            assertTrue(userRepository.existsById(user.getId()));
        }
    }

    // =========================================================
    // Participation and database integrity
    // =========================================================

    @Nested
    class UserParticipationTests {

        @Test
        void shouldRemoveParticipationWhenDeletingAccount()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    "Morning Yoga", teacher, List.of(user));

            // Act
            deleteUser(user.getId(), token)
                    .andExpect(status().isOk());

            // Assert
            Session remainingSession = sessionRepository
                    .findById(session.getId())
                    .orElseThrow();

            assertTrue(remainingSession.getUsers().isEmpty());
            assertFalse(userRepository.existsById(user.getId()));
        }

        @Test
        void shouldRemoveUserFromMultipleSessions()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session first = createSession(
                    "Morning Yoga", teacher, List.of(user));

            Session second = createSession(
                    "Evening Yoga", teacher, List.of(user));

            // Act
            deleteUser(user.getId(), token)
                    .andExpect(status().isOk());

            // Assert
            assertAll(
                    () -> assertTrue(
                            sessionRepository.findById(first.getId())
                                    .orElseThrow()
                                    .getUsers()
                                    .isEmpty()
                    ),
                    () -> assertTrue(
                            sessionRepository.findById(second.getId())
                                    .orElseThrow()
                                    .getUsers()
                                    .isEmpty()
                    ),
                    () -> assertEquals(2L, sessionRepository.count()),
                    () -> assertFalse(
                            userRepository.existsById(user.getId()))
            );
        }

        @Test
        void shouldPreserveOtherParticipants()
                throws Exception {

            // Arrange
            User owner = createUser(OWNER_EMAIL, false);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(owner);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    "Group Yoga", teacher, List.of(owner, other));

            // Act
            deleteUser(owner.getId(), token)
                    .andExpect(status().isOk());

            // Assert
            Session remainingSession = sessionRepository
                    .findById(session.getId())
                    .orElseThrow();

            List<Long> participantIds = remainingSession.getUsers()
                    .stream()
                    .map(User::getId)
                    .toList();

            assertEquals(List.of(other.getId()), participantIds);
            assertTrue(userRepository.existsById(other.getId()));
            assertFalse(userRepository.existsById(owner.getId()));
        }

        @Test
        void shouldPreserveSessionAndTeacherAfterAccountDeletion()
                throws Exception {

            // Arrange
            User user = createUser(OWNER_EMAIL, false);
            String token = authenticateUser(user);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    "Morning Yoga", teacher, List.of(user));

            // Act
            deleteUser(user.getId(), token)
                    .andExpect(status().isOk());

            // Assert
            Session remainingSession = sessionRepository
                    .findById(session.getId())
                    .orElseThrow();

            assertAll(
                    () -> assertEquals(
                            "Morning Yoga",
                            remainingSession.getName()
                    ),
                    () -> assertEquals(
                            teacher.getId(),
                            remainingSession.getTeacher().getId()
                    ),
                    () -> assertTrue(
                            teacherRepository.existsById(teacher.getId())
                    ),
                    () -> assertEquals(1L, sessionRepository.count()),
                    () -> assertEquals(1L, teacherRepository.count())
            );
        }

        @Test
        void shouldPreserveParticipantsWhenDeletionIsForbidden()
                throws Exception {

            // Arrange
            User requester = createUser(OWNER_EMAIL, false);
            User other = createUser(OTHER_EMAIL, false);

            String token = authenticateUser(requester);

            Teacher teacher = createTeacher("Sophie", "Martin");

            Session session = createSession(
                    "Morning Yoga", teacher, List.of(other));

            // Act
            deleteUser(other.getId(), token)
                    .andExpect(status().isForbidden());

            // Assert
            Session remainingSession = sessionRepository
                    .findById(session.getId())
                    .orElseThrow();

            List<Long> participantIds = remainingSession.getUsers()
                    .stream()
                    .map(User::getId)
                    .toList();

            assertEquals(List.of(other.getId()), participantIds);
            assertTrue(userRepository.existsById(other.getId()));
            assertTrue(userRepository.existsById(requester.getId()));
        }
    }

    // =========================================================
    // HTTP helpers
    // =========================================================

    private ResultActions getUser(Long id, String token)
            throws Exception {

        return mockMvc.perform(get(USER_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions deleteUser(Long id, String token)
            throws Exception {

        return mockMvc.perform(delete(USER_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token));
    }
}
