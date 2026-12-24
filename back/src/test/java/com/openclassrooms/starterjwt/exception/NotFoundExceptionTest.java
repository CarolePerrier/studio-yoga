package com.openclassrooms.starterjwt.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotFoundExceptionTest {

    @Test
    void shouldPreserveCustomErrorMessage() {

        // Arrange
        String message = "Session not found";

        // Act
        NotFoundException exception =
                new NotFoundException(message);

        // Assert
        assertEquals(message, exception.getMessage());
    }
}
