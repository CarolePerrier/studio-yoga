package com.openclassrooms.starterjwt.integration;

import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TeacherIntegrationTest extends AbstractIntegrationTest {

    private static final String TEACHER_URL = "/api/teacher";

    private static final String EMAIL = "user@example.com";

    // =========================================================
    // Teacher list
    // =========================================================

    @Nested
    class TeacherListTests {

        @Test
        void shouldReturnEmptyTeacherList() throws Exception {

            // Arrange
            String token = authenticate(false);

            // Act & Assert
            getTeachers(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void shouldReturnSingleTeacher() throws Exception {

            // Arrange
            String token = authenticate(false);

            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            // Act & Assert
            getTeachers(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id")
                            .value(teacher.getId()))
                    .andExpect(jsonPath("$[0].firstName")
                            .value("Sophie"))
                    .andExpect(jsonPath("$[0].lastName")
                            .value("Martin"));
        }

        @Test
        void shouldReturnAllTeachers() throws Exception {

            // Arrange
            String token = authenticate(false);

            teacherRepository.saveAllAndFlush(List.of(
                    buildTeacher("Sophie", "Martin"),
                    buildTeacher("Jean", "Dupont"),
                    buildTeacher("Marie", "Bernard")
            ));

            // Act & Assert
            getTeachers(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[*].firstName",
                            containsInAnyOrder(
                                    "Sophie",
                                    "Jean",
                                    "Marie"
                            )))
                    .andExpect(jsonPath("$[*].lastName",
                            containsInAnyOrder(
                                    "Martin",
                                    "Dupont",
                                    "Bernard"
                            )));
        }
    }

    // =========================================================
    // Teacher details
    // =========================================================

    @Nested
    class TeacherDetailsTests {

        @Test
        void shouldReturnTeacherById() throws Exception {

            // Arrange
            String token = authenticate(false);

            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            // Act & Assert
            getTeacher(teacher.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id")
                            .value(teacher.getId()))
                    .andExpect(jsonPath("$.firstName")
                            .value("Sophie"))
                    .andExpect(jsonPath("$.lastName")
                            .value("Martin"));
        }

        @Test
        void shouldReturnTeacherDtoFields() throws Exception {

            // Arrange
            String token = authenticate(false);

            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            // Act & Assert
            getTeacher(teacher.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.firstName").isString())
                    .andExpect(jsonPath("$.lastName").isString())
                    .andExpect(jsonPath("$.createdAt").isString())
                    .andExpect(jsonPath("$.updatedAt").isString())
                    .andExpect(jsonPath("$.password").doesNotExist())
                    .andExpect(jsonPath("$.admin").doesNotExist());
        }

        @Test
        void shouldReturnNotFoundForUnknownTeacher()
                throws Exception {

            // Arrange
            String token = authenticate(false);

            createTeacher("Sophie", "Martin");

            // Act & Assert
            getTeacher(Long.MAX_VALUE, token)
                    .andExpect(status().isNotFound());
        }

        @ParameterizedTest(name = "[{index}] Invalid ID: {0}")
        @ValueSource(longs = {-1L, 0L})
        void shouldReturnNotFoundForNonPositiveId(long id)
                throws Exception {

            // Arrange
            String token = authenticate(false);

            // Act & Assert
            getTeacher(id, token)
                    .andExpect(status().isNotFound());
        }

        @ParameterizedTest(name = "[{index}] Invalid ID: {0}")
        @ValueSource(strings = {
                "invalid",
                "9223372036854775808"
        })
        void shouldRejectInvalidTeacherId(String id)
                throws Exception {

            // Arrange
            String token = authenticate(false);

            // Act & Assert
            mockMvc.perform(get(TEACHER_URL + "/{id}", id)
                            .header(
                                    "Authorization",
                                    "Bearer " + token
                            ))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================
    // Authentication and authorization
    // =========================================================

    @Nested
    class TeacherSecurityTests {

        @Test
        void shouldRejectUnauthenticatedTeacherListRequest()
                throws Exception {

            // Act & Assert
            mockMvc.perform(get(TEACHER_URL))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldRejectUnauthenticatedTeacherDetailsRequest()
                throws Exception {

            // Arrange
            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            // Act & Assert
            mockMvc.perform(get(
                            TEACHER_URL + "/{id}",
                            teacher.getId()
                    ))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldAllowAdministratorToAccessTeacherDetails()
                throws Exception {

            // Arrange
            String token = authenticate(true);

            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            // Act & Assert
            getTeacher(teacher.getId(), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id")
                            .value(teacher.getId()));
        }

        @Test
        void shouldAllowAdministratorToAccessTeacherList()
                throws Exception {

            // Arrange
            String token = authenticate(true);

            createTeacher("Sophie", "Martin");

            // Act & Assert
            getTeachers(token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }
    }

    // =========================================================
    // Database integrity
    // =========================================================

    @Nested
    class TeacherDatabaseTests {

        @Test
        void shouldPreserveTeacherDataAfterReadRequests()
                throws Exception {

            // Arrange
            String token = authenticate(false);

            Teacher teacher = createTeacher(
                    "Sophie",
                    "Martin"
            );

            Long teacherId = teacher.getId();

            Teacher before = teacherRepository
                    .findById(teacherId)
                    .orElseThrow();

            // Act
            getTeachers(token)
                    .andExpect(status().isOk());

            getTeacher(teacherId, token)
                    .andExpect(status().isOk());

            // Assert
            Teacher after = teacherRepository
                    .findById(teacherId)
                    .orElseThrow();

            assertAll(
                    () -> assertEquals(
                            before.getId(),
                            after.getId()
                    ),
                    () -> assertEquals(
                            before.getFirstName(),
                            after.getFirstName()
                    ),
                    () -> assertEquals(
                            before.getLastName(),
                            after.getLastName()
                    ),
                    () -> assertEquals(
                            before.getCreatedAt(),
                            after.getCreatedAt()
                    ),
                    () -> assertEquals(
                            before.getUpdatedAt(),
                            after.getUpdatedAt()
                    ),
                    () -> assertEquals(
                            1L,
                            teacherRepository.count()
                    )
            );
        }
    }

    // =========================================================
    // Test helpers
    // =========================================================

    private String authenticate(boolean admin) throws Exception {

        User user = createUser(EMAIL, admin);

        return authenticateUser(user);
    }

    private ResultActions getTeachers(String token)
            throws Exception {

        return mockMvc.perform(get(TEACHER_URL)
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions getTeacher(Long id, String token)
            throws Exception {

        return mockMvc.perform(get(TEACHER_URL + "/{id}", id)
                .header("Authorization", "Bearer " + token));
    }
}
