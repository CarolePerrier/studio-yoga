package com.openclassrooms.starterjwt.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    protected static final String TEST_PASSWORD = "Password123!";

    // ========================================
    // MYSQL TEST CONTAINER
    // ========================================

    // Shared container for all integration tests.
    // Lifecycle cleanup is managed by Testcontainers (Ryuk).
    @SuppressWarnings("resource")
    private static final MySQLContainer<?> MYSQL_CONTAINER =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("yoga_test")
                    .withUsername("yoga_test")
                    .withPassword("yoga_test_password");

    static {
        MYSQL_CONTAINER.start();
    }

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                MYSQL_CONTAINER::getJdbcUrl);

        registry.add(
                "spring.datasource.username",
                MYSQL_CONTAINER::getUsername);

        registry.add(
                "spring.datasource.password",
                MYSQL_CONTAINER::getPassword);
    }

    // ========================================
    // DEPENDENCIES
    // ========================================

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected TeacherRepository teacherRepository;

    @Autowired
    protected SessionRepository sessionRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    // ========================================
    // DATABASE CLEANUP
    // ========================================

    @BeforeEach
    void cleanDatabase() {

        sessionRepository.deleteAll();
        teacherRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ========================================
    // USER HELPERS
    // ========================================

    protected User createUser(String email, boolean admin) {

        User user = User.builder()
                .email(email)
                .firstName("Test")
                .lastName("User")
                .password(passwordEncoder.encode(TEST_PASSWORD))
                .admin(admin)
                .build();

        return userRepository.saveAndFlush(user);
    }

    protected String authenticateUser(User user)
            throws Exception {

        Map<String, String> request = Map.of(
                "email", user.getEmail(),
                "password", TEST_PASSWORD
        );

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .get("token")
                .asText();
    }

    // ========================================
    // TEACHER HELPERS
    // ========================================

    protected Teacher buildTeacher(
            String firstName,
            String lastName) {

        return Teacher.builder()
                .firstName(firstName)
                .lastName(lastName)
                .build();
    }

    protected Teacher createTeacher(
            String firstName,
            String lastName) {

        return teacherRepository.saveAndFlush(
                buildTeacher(firstName, lastName)
        );
    }

    // ========================================
    // SESSION HELPERS
    // ========================================

    protected Session createSession(
            String name,
            Teacher teacher,
            List<User> users) {

        Session session = Session.builder()
                .name(name)
                .description("Integration test yoga session")
                .date(Date.from(
                        Instant.parse("2030-06-15T10:00:00Z")
                ))
                .teacher(teacher)
                .users(new ArrayList<>(users))
                .build();

        return sessionRepository.saveAndFlush(session);
    }
}
