package com.hollowmaze.systems.noise;

import static org.junit.jupiter.api.Assertions.*;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

class NoiseEventTest {

    @Test
    void shouldPreserveEventDataAndCopyOrigin() {
        Vector3f origin = new Vector3f(1f, 2f, 3f);
        NoiseEvent event = new NoiseEvent(1L, NoiseEventType.IMPACT, 60f, 12f, origin, 0.5f);
        origin.set(9f, 9f, 9f);
        assertEquals(new Vector3f(1f, 2f, 3f), event.origin());
        Vector3f returned = event.origin();
        returned.set(8f, 8f, 8f);
        assertEquals(new Vector3f(1f, 2f, 3f), event.origin());
    }

    @Test
    void shouldAcceptInstantaneousEvent() {
        assertDoesNotThrow(() -> new NoiseEvent(
                1L, NoiseEventType.DROP, 20f, 5f, Vector3f.ZERO, 0f
        ));
    }

    @Test
    void shouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                0L, NoiseEventType.DROP, 20f, 5f, Vector3f.ZERO, 0f
        ));
    }

    @Test
    void shouldRejectNullType() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                1L, null, 20f, 5f, Vector3f.ZERO, 0f
        ));
    }

    @Test
    void shouldRejectIntensityOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                1L, NoiseEventType.DROP, 101f, 5f, Vector3f.ZERO, 0f
        ));
    }

    @Test
    void shouldRejectInvalidRadius() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                1L, NoiseEventType.DROP, 20f, 0f, Vector3f.ZERO, 0f
        ));
    }

    @Test
    void shouldRejectInvalidOrigin() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                1L, NoiseEventType.DROP, 20f, 5f,
                new Vector3f(Float.NaN, 0f, 0f), 0f
        ));
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseEvent(
                1L, NoiseEventType.DROP, 20f, 5f, Vector3f.ZERO, -0.1f
        ));
    }
}
