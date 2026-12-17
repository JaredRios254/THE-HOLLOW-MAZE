package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoisePerceptionTest {

    @Test
    void neutralProfileUsesEventRadiusWithoutIntensityThreshold() {
        NoisePerception perception = new NoisePerception(HearingProfile.neutral());
        NoiseEvent event = event(5f, 1f, Vector3f.ZERO);

        assertTrue(perception.canHear(event, new Vector3f(5f, 0f, 0f)));
        assertFalse(perception.canHear(event, new Vector3f(5.01f, 0f, 0f)));
    }

    @Test
    void minimumIntensityFiltersQuietEvents() {
        NoisePerception perception = new NoisePerception(
                new HearingProfile(1f, 30f)
        );

        assertFalse(perception.canHear(event(5f, 29.9f, Vector3f.ZERO), Vector3f.ZERO));
        assertTrue(perception.canHear(event(5f, 30f, Vector3f.ZERO), Vector3f.ZERO));
    }

    @Test
    void rangeMultiplierChangesEffectiveDetectionDistance() {
        NoisePerception perception = new NoisePerception(
                new HearingProfile(1.5f, 0f)
        );

        assertTrue(perception.canHear(event(4f, 20f, Vector3f.ZERO),
                new Vector3f(6f, 0f, 0f)));
        assertFalse(perception.canHear(event(4f, 20f, Vector3f.ZERO),
                new Vector3f(6.01f, 0f, 0f)));
    }

    @Test
    void intensityAndRangeMustBothPass() {
        NoisePerception perception = new NoisePerception(
                new HearingProfile(2f, 40f)
        );
        NoiseEvent quiet = event(5f, 39f, Vector3f.ZERO);
        NoiseEvent loud = event(5f, 40f, new Vector3f(11f, 0f, 0f));

        assertFalse(perception.canHear(quiet, Vector3f.ZERO));
        assertFalse(perception.canHear(loud, Vector3f.ZERO));
    }

    @Test
    void findAudibleEventsReturnsOnlyEventsPassingBothConditions() {
        NoisePerception perception = new NoisePerception(
                new HearingProfile(1.5f, 25f)
        );
        NoiseEvent audible = event(4f, 30f, new Vector3f(5f, 0f, 0f));
        NoiseEvent tooQuiet = event(4f, 20f, Vector3f.ZERO);
        NoiseEvent tooFar = event(4f, 50f, new Vector3f(7f, 0f, 0f));

        assertEquals(List.of(audible), perception.findAudibleEvents(
                List.of(audible, tooQuiet, tooFar), Vector3f.ZERO
        ));
    }

    @Test
    void audibleResultIsImmutable() {
        NoisePerception perception = new NoisePerception(HearingProfile.neutral());
        List<NoiseEvent> result = perception.findAudibleEvents(
                List.of(event(5f, 20f, Vector3f.ZERO)), Vector3f.ZERO
        );

        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void profileRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new HearingProfile(0f, 10f));
        assertThrows(IllegalArgumentException.class,
                () -> new HearingProfile(Float.NaN, 10f));
        assertThrows(IllegalArgumentException.class,
                () -> new HearingProfile(1f, -1f));
        assertThrows(IllegalArgumentException.class,
                () -> new HearingProfile(1f, 101f));
    }

    @Test
    void perceptionRejectsNullProfileAndInvalidPosition() {
        assertThrows(NullPointerException.class,
                () -> new NoisePerception(null));

        NoisePerception perception = new NoisePerception(HearingProfile.neutral());
        NoiseEvent event = event(5f, 20f, Vector3f.ZERO);
        assertThrows(IllegalArgumentException.class,
                () -> perception.canHear(event, new Vector3f(Float.NaN, 0f, 0f)));
    }

    @Test
    void perceptionRejectsNullEvents() {
        NoisePerception perception = new NoisePerception(HearingProfile.neutral());
        assertThrows(NullPointerException.class,
                () -> perception.canHear(null, Vector3f.ZERO));
        assertThrows(NullPointerException.class,
                () -> perception.findAudibleEvents(null, Vector3f.ZERO));
    }

    private NoiseEvent event(float radius, float intensity, Vector3f origin) {
        return new NoiseEvent(
                1L, NoiseEventType.FOOTSTEP, intensity, radius, origin, 1f
        );
    }
}
