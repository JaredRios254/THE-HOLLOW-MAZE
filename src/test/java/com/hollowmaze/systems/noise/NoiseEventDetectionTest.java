package com.hollowmaze.systems.noise;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.math.Vector3f;
import java.util.List;
import org.junit.jupiter.api.Test;

class NoiseEventDetectionTest {

    @Test
    void shouldDetectPositionInsideRadius() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        assertTrue(NoiseEventDetection.isWithinDetectionRadius(
                event, new Vector3f(3f, 0f, 0f)
        ));
    }

    @Test
    void shouldIncludeExactRadiusBoundary() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        assertTrue(NoiseEventDetection.isWithinDetectionRadius(
                event, new Vector3f(3f, 4f, 0f)
        ));
    }

    @Test
    void shouldRejectPositionOutsideRadius() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        assertFalse(NoiseEventDetection.isWithinDetectionRadius(
                event, new Vector3f(5.01f, 0f, 0f)
        ));
    }

    @Test
    void shouldUseThreeDimensionalDistance() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        assertFalse(NoiseEventDetection.isWithinDetectionRadius(
                event, new Vector3f(0f, 0f, 5.1f)
        ));
    }

    @Test
    void shouldReturnOnlyEventsThatReachPosition() {
        NoiseEvent near = eventAt(Vector3f.ZERO, 5f);
        NoiseEvent far = eventAt(new Vector3f(20f, 0f, 0f), 2f);
        NoiseEvent boundary = eventAt(new Vector3f(10f, 0f, 0f), 10f);

        List<NoiseEvent> result = NoiseEventDetection.findDetectableEvents(
                List.of(near, far, boundary), Vector3f.ZERO
        );

        assertEquals(List.of(near, boundary), result);
    }

    @Test
    void shouldReturnImmutableResult() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        List<NoiseEvent> result = NoiseEventDetection.findDetectableEvents(
                List.of(event), Vector3f.ZERO
        );
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void shouldRejectNullEvent() {
        assertThrows(NullPointerException.class, () ->
                NoiseEventDetection.isWithinDetectionRadius(null, Vector3f.ZERO)
        );
    }

    @Test
    void shouldRejectInvalidListenerPosition() {
        NoiseEvent event = eventAt(Vector3f.ZERO, 5f);
        assertThrows(IllegalArgumentException.class, () ->
                NoiseEventDetection.isWithinDetectionRadius(
                        event, new Vector3f(Float.NaN, 0f, 0f)
                )
        );
    }

    @Test
    void shouldRejectNullEventCollection() {
        assertThrows(NullPointerException.class, () ->
                NoiseEventDetection.findDetectableEvents(null, Vector3f.ZERO)
        );
    }

    private NoiseEvent eventAt(Vector3f origin, float radius) {
        return new NoiseEvent(
                1L, NoiseEventType.FOOTSTEP, 20f, radius, origin, 0.2f
        );
    }
}
