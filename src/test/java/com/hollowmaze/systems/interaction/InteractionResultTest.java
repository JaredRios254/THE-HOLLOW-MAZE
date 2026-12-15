package com.hollowmaze.systems.interaction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InteractionResultTest {

    @Test
    void shouldCreateSuccessfulResult() {
        InteractionResult result = InteractionResult.success("La puerta se abrió.");

        assertTrue(result.successful());
        assertEquals("La puerta se abrió.", result.message());
    }

    @Test
    void shouldCreateRejectedResult() {
        InteractionResult result = InteractionResult.rejected("Está bloqueada.");

        assertFalse(result.successful());
        assertEquals("Está bloqueada.", result.message());
    }

    @Test
    void shouldAllowAnEmptyMessage() {
        InteractionResult result = InteractionResult.success("");

        assertTrue(result.successful());
        assertEquals("", result.message());
    }

    @Test
    void shouldRejectNullMessage() {
        assertThrows(
                NullPointerException.class,
                () -> new InteractionResult(true, null)
        );
    }
}
