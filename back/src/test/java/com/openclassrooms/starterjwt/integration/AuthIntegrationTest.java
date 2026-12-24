package com.openclassrooms.starterjwt.integration;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthIntegrationTest extends AbstractIntegrationTest {

    private static final String REGISTER_URL = "/api/auth/register";
    private static final String LOGIN_URL = "/api/auth/login";

    private static final String EMAIL = "user@example.com";
    private static final String FIRST_NAME = "Test";
    private static final String LAST_NAME = "User";
    private static final String PASSWORD = "Password123!";

    @Autowired
    private JwtUtils jwtUtils;

    // =========================================================
    // Registration
    // =========================================================

    @Nested
    class RegistrationTests {

        @Test
        void shouldRegisterUserSuccessfully() throws Exception {

            // Act & Assert
            register(validRegistration())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("User registered successfully!"));

            assertEquals(1L, userRepository.count());
        }

        @Test
        void shouldPersistRegisteredUserInDatabase() throws Exception {

            // Act
            register(validRegistration())
                    .andExpect(status().isOk());

            // Assert
            User user = findRegisteredUser();

            assertAll(
                    () -> assertNotNull(user.getId()),
                    () -> assertEquals(EMAIL, user.getEmail()),
                    () -> assertEquals(FIRST_NAME, user.getFirstName()),
                    () -> assertEquals(LAST_NAME, user.getLastName())
            );
        }

        @Test
        void shouldEncodePasswordBeforePersistingUser() throws Exception {

            // Act
            register(validRegistration())
                    .andExpect(status().isOk());

            // Assert
            User user = findRegisteredUser();

            assertNotEquals(PASSWORD, user.getPassword());

            assertTrue(passwordEncoder.matches(
                    PASSWORD,
                    user.getPassword()
            ));
        }

        @Test
        void shouldRegisterUserAsNonAdministrator() throws Exception {

            // Act
            register(validRegistration())
                    .andExpect(status().isOk());

            // Assert
            assertFalse(findRegisteredUser().isAdmin());
        }

        @Test
        void shouldPreventAdministratorPrivilegeEscalation()
                throws Exception {

            // Arrange
            Map<String, Object> request = validRegistration();
            request.put("admin", true);

            // Act
            register(request)
                    .andExpect(status().isOk());

            // Assert
            assertFalse(findRegisteredUser().isAdmin());
        }

        @Test
        void shouldRejectDuplicateEmail() throws Exception {

            // Arrange
            createUser(false);

            // Act & Assert
            register(validRegistration())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Error: Email is already taken!"));

            assertEquals(1L, userRepository.count());
        }

        @Test
        void shouldAcceptMinimumAllowedFieldLengths()
                throws Exception {

            // Arrange
            Map<String, Object> request = validRegistration();

            request.put("firstName", "Ana");
            request.put("lastName", "Doe");
            request.put("password", "123456");

            // Act & Assert
            register(request)
                    .andExpect(status().isOk());

            assertEquals(1L, userRepository.count());
        }

        @Test
        void shouldAcceptMaximumAllowedFieldLengths()
                throws Exception {

            // Arrange
            Map<String, Object> request = validRegistration();

            String email = "a".repeat(38) + "@example.com";

            request.put("email", email);
            request.put("firstName", "A".repeat(20));
            request.put("lastName", "B".repeat(20));
            request.put("password", "P".repeat(40));

            // Act & Assert
            register(request)
                    .andExpect(status().isOk());

            assertTrue(userRepository.existsByEmail(email));
        }
    }

    // =========================================================
    // Registration validation
    // =========================================================

    @Nested
    class RegistrationValidationTests {

        @ParameterizedTest(name = "[{index}] Invalid {0}")
        @MethodSource(
                "com.openclassrooms.starterjwt.integration."
                        + "AuthIntegrationTest#invalidRegistrationFields"
        )
        void shouldRejectInvalidRegistrationField(
                String field,
                Object value
        ) throws Exception {

            // Arrange
            Map<String, Object> request = validRegistration();
            request.put(field, value);

            // Act & Assert
            register(request)
                    .andExpect(status().isBadRequest());

            assertEquals(0L, userRepository.count());
        }

        @Test
        void shouldRejectMalformedRegistrationJson()
                throws Exception {

            // Act & Assert
            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(new byte[]{'{'}))
                    .andExpect(status().isBadRequest());

            assertEquals(0L, userRepository.count());
        }

        @Test
        void shouldRejectMissingRegistrationBody()
                throws Exception {

            // Act & Assert
            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            assertEquals(0L, userRepository.count());
        }
    }

    // =========================================================
    // Authentication
    // =========================================================

    @Nested
    class AuthenticationTests {

        @Test
        void shouldAuthenticateRegisteredUser()
                throws Exception {

            // Arrange
            User user = createUser(false);

            // Act & Assert
            login(validLogin())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.type").value("Bearer"))
                    .andExpect(jsonPath("$.id").value(user.getId()))
                    .andExpect(jsonPath("$.username").value(EMAIL))
                    .andExpect(jsonPath("$.firstName").value(FIRST_NAME))
                    .andExpect(jsonPath("$.lastName").value(LAST_NAME))
                    .andExpect(jsonPath("$.admin").value(false))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        void shouldAuthenticateAdministrator()
                throws Exception {

            // Arrange
            User admin = createUser(true);

            // Act & Assert
            login(validLogin())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.id").value(admin.getId()))
                    .andExpect(jsonPath("$.admin").value(true));
        }

        @Test
        void shouldRejectIncorrectPassword()
                throws Exception {

            // Arrange
            createUser(false);

            Map<String, Object> request = validLogin();
            request.put("password", "IncorrectPassword!");

            // Act & Assert
            login(request)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.token").doesNotExist());
        }

        @Test
        void shouldRejectUnknownUser()
                throws Exception {

            // Act & Assert
            login(validLogin())
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.token").doesNotExist());
        }

        @Test
        void shouldGenerateValidJwtForAuthenticatedUser()
                throws Exception {

            // Arrange
            createUser(false);

            // Act
            String token = authenticateAndGetToken();

            // Assert
            assertNotNull(token);
            assertFalse(token.isBlank());

            assertEquals(
                    EMAIL,
                    jwtUtils.validateAndExtractUsername(token)
            );
        }
    }

    // =========================================================
    // Authentication validation
    // =========================================================

    @Nested
    class AuthenticationValidationTests {

        @ParameterizedTest(name = "[{index}] Invalid {0}")
        @MethodSource(
                "com.openclassrooms.starterjwt.integration."
                        + "AuthIntegrationTest#invalidLoginFields"
        )
        void shouldRejectInvalidLoginField(
                String field,
                Object value
        ) throws Exception {

            // Arrange
            Map<String, Object> request = validLogin();
            request.put(field, value);

            // Act & Assert
            login(request)
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldRejectMalformedLoginJson()
                throws Exception {

            // Act & Assert
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(new byte[]{'{'}))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldRejectMissingLoginBody()
                throws Exception {

            // Act & Assert
            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================
    // Complete authentication workflows
    // =========================================================

    @Nested
    class AuthenticationWorkflowTests {

        @Test
        void shouldRegisterAndAuthenticateNewUser()
                throws Exception {

            // Arrange
            register(validRegistration())
                    .andExpect(status().isOk());

            User user = findRegisteredUser();

            // Act & Assert
            login(validLogin())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.id").value(user.getId()))
                    .andExpect(jsonPath("$.username").value(EMAIL))
                    .andExpect(jsonPath("$.admin").value(false));
        }

        @Test
        void shouldAccessProtectedResourceWithGeneratedJwt()
                throws Exception {

            // Arrange
            register(validRegistration())
                    .andExpect(status().isOk());

            User user = findRegisteredUser();
            String token = authenticateAndGetToken();

            // Act & Assert
            mockMvc.perform(get("/api/user/{id}", user.getId())
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(user.getId()))
                    .andExpect(jsonPath("$.email").value(EMAIL));
        }
    }

    // =========================================================
    // Parameterized test data
    // =========================================================

    @SuppressWarnings("unused")
    static Stream<Arguments> invalidRegistrationFields() {

        return Stream.of(

                // Email
                Arguments.of("email", null),
                Arguments.of("email", ""),
                Arguments.of("email", "   "),
                Arguments.of("email", "invalid-email"),
                Arguments.of("email",
                        "a".repeat(39) + "@example.com"),

                // First name
                Arguments.of("firstName", null),
                Arguments.of("firstName", ""),
                Arguments.of("firstName", "   "),
                Arguments.of("firstName", "Ab"),
                Arguments.of("firstName", "A".repeat(21)),

                // Last name
                Arguments.of("lastName", null),
                Arguments.of("lastName", ""),
                Arguments.of("lastName", "   "),
                Arguments.of("lastName", "Ab"),
                Arguments.of("lastName", "B".repeat(21)),

                // Password
                Arguments.of("password", null),
                Arguments.of("password", ""),
                Arguments.of("password", "      "),
                Arguments.of("password", "12345"),
                Arguments.of("password", "P".repeat(41))
        );
    }

    @SuppressWarnings("unused")
    static Stream<Arguments> invalidLoginFields() {

        return Stream.of(
                Arguments.of("email", null),
                Arguments.of("email", ""),
                Arguments.of("email", "   "),
                Arguments.of("password", null),
                Arguments.of("password", ""),
                Arguments.of("password", "   ")
        );
    }

    // =========================================================
    // Test helpers
    // =========================================================

    private Map<String, Object> validRegistration() {

        Map<String, Object> request = new HashMap<>();

        request.put("email", EMAIL);
        request.put("firstName", FIRST_NAME);
        request.put("lastName", LAST_NAME);
        request.put("password", PASSWORD);

        return request;
    }

    private Map<String, Object> validLogin() {

        Map<String, Object> request = new HashMap<>();

        request.put("email", EMAIL);
        request.put("password", PASSWORD);

        return request;
    }

    private ResultActions register(Map<String, Object> request)
            throws Exception {

        return mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    private ResultActions login(Map<String, Object> request)
            throws Exception {

        return mockMvc.perform(post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    private User createUser(boolean admin) {

        User user = User.builder()
                .email(EMAIL)
                .firstName(FIRST_NAME)
                .lastName(LAST_NAME)
                .password(passwordEncoder.encode(PASSWORD))
                .admin(admin)
                .build();

        return userRepository.saveAndFlush(user);
    }

    private User findRegisteredUser() {

        return userRepository.findByEmail(EMAIL)
                .orElseThrow();
    }

    private String authenticateAndGetToken()
            throws Exception {

        String response = login(validLogin())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .get("token")
                .asText();
    }
}
