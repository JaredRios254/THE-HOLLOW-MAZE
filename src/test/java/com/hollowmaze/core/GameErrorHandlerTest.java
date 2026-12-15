package com.hollowmaze.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameErrorHandlerTest {

    private GameErrorHandler errorHandler;

    @BeforeEach
    void setUp() {
        errorHandler = new GameErrorHandler();
    }

    @Test
    void shouldRejectNullContext() {

        assertThrows(
                IllegalArgumentException.class,
                () -> errorHandler.reportError(
                        null,
                        new RuntimeException("Error de prueba")
                )
        );
    }

    @Test
    void shouldRejectBlankContext() {

        assertThrows(
                IllegalArgumentException.class,
                () -> errorHandler.reportError(
                        " ",
                        new RuntimeException("Error de prueba")
                )
        );
    }

    @Test
    void shouldRejectNullException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> errorHandler.reportError(
                        "Inicialización",
                        null
                )
        );
    }

    @Test
    void shouldAcceptValidError() {

        RuntimeException exception =
                new RuntimeException("Error de prueba");

        assertDoesNotThrow(
                () -> errorHandler.reportError(
                        "Inicialización del juego",
                        exception
                )
        );
    }
}