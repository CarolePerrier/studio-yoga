package com.openclassrooms.starterjwt.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class InfrastructureIntegrationTest
        extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    // ========================================
    // SPRING CONTEXT
    // ========================================

    @Test
    void shouldLoadSpringContext() {

        assertNotNull(mockMvc);
        assertNotNull(objectMapper);
        assertNotNull(userRepository);
        assertNotNull(teacherRepository);
        assertNotNull(sessionRepository);
        assertNotNull(passwordEncoder);
    }

    // ========================================
    // DATABASE CONNECTION
    // ========================================

    @Test
    void shouldConnectToDedicatedMySqlDatabase()
            throws SQLException {

        try (Connection connection =
                     dataSource.getConnection()) {

            assertTrue(connection.isValid(5));

            assertEquals(
                    "MySQL",
                    connection.getMetaData()
                            .getDatabaseProductName());

            assertEquals(
                    "yoga_test",
                    connection.getCatalog());
        }
    }

    // ========================================
    // DATABASE ISOLATION
    // ========================================

    @Test
    void shouldStartWithEmptyDatabase() {

        assertEquals(0L, userRepository.count());
        assertEquals(0L, teacherRepository.count());
        assertEquals(0L, sessionRepository.count());
    }
}
