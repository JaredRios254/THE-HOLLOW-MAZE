
package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class HearingComponentTest {

    private NoiseEventRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new NoiseEventRegistry();
    }

    @Test
    void shouldDetectEventWithinAudibleRange() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        NoiseEvent event = event(
                1L,
                5f,
                20f,
                new Vector3f(3f, 0f, 0f),
                2f
        );

        assertTrue(hearing.canHear(event));
    }

    @Test
    void shouldNotDetectEventOutsideAudibleRange() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        NoiseEvent event = event(
                1L,
                5f,
                20f,
                new Vector3f(6f, 0f, 0f),
                2f
        );

        assertFalse(hearing.canHear(event));
    }

    @Test
    void shouldUseCurrentPositionInsteadOfInitialPosition() {
        AtomicReference<Vector3f> position =
                new AtomicReference<>(Vector3f.ZERO);

        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                position::get
        );

        NoiseEvent event = event(
                1L,
                2f,
                20f,
                new Vector3f(10f, 0f, 0f),
                2f
        );

        assertFalse(hearing.canHear(event));

        position.set(new Vector3f(9f, 0f, 0f));

        assertTrue(hearing.canHear(event));
    }

    @Test
    void shouldApplyHearingProfileToEventDetection() {
        HearingComponent hearing = component(
                new HearingProfile(2f, 30f),
                Vector3f.ZERO
        );

        NoiseEvent audible = event(
                1L,
                5f,
                30f,
                new Vector3f(9f, 0f, 0f),
                2f
        );

        NoiseEvent tooQuiet = event(
                2L,
                5f,
                29f,
                Vector3f.ZERO,
                2f
        );

        assertTrue(hearing.canHear(audible));
        assertFalse(hearing.canHear(tooQuiet));
    }

    @Test
    void shouldFindOnlyAudibleActiveEvents() {
        HearingComponent hearing = component(
                new HearingProfile(1.5f, 25f),
                Vector3f.ZERO
        );

        NoiseEvent audible = event(
                1L,
                4f,
                30f,
                new Vector3f(5f, 0f, 0f),
                2f
        );

        NoiseEvent tooQuiet = event(
                2L,
                4f,
                20f,
                Vector3f.ZERO,
                2f
        );

        NoiseEvent tooFar = event(
                3L,
                4f,
                50f,
                new Vector3f(7f, 0f, 0f),
                2f
        );

        registry.register(audible);
        registry.register(tooQuiet);
        registry.register(tooFar);

        assertEquals(
                List.of(audible),
                hearing.findAudibleEvents()
        );
    }

    @Test
    void shouldIgnoreExpiredEvents() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        NoiseEvent event = event(
                1L,
                5f,
                20f,
                Vector3f.ZERO,
                1f
        );

        registry.register(event);
        registry.update(1f);

        assertTrue(hearing.findAudibleEvents().isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoEventsAreActive() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        assertTrue(hearing.findAudibleEvents().isEmpty());
    }

    @Test
    void shouldReturnImmutableAudibleEvents() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        registry.register(event(
                1L,
                5f,
                20f,
                Vector3f.ZERO,
                2f
        ));

        List<NoiseEvent> result = hearing.findAudibleEvents();

        assertThrows(
                UnsupportedOperationException.class,
                result::clear
        );
    }

    @Test
    void shouldRejectNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new HearingComponent(
                        null,
                        HearingProfile.neutral(),
                        () -> Vector3f.ZERO
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new HearingComponent(
                        registry,
                        null,
                        () -> Vector3f.ZERO
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new HearingComponent(
                        registry,
                        HearingProfile.neutral(),
                        null
                )
        );
    }

    @Test
    void shouldRejectNullPositionReturnedBySupplier() {
        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> null
        );

        assertThrows(
                NullPointerException.class,
                hearing::findAudibleEvents
        );
    }

    @Test
    void shouldRejectInvalidPositionReturnedBySupplier() {
        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> new Vector3f(Float.NaN, 0f, 0f)
        );

        assertThrows(
                IllegalArgumentException.class,
                hearing::findAudibleEvents
        );
    }

    @Test
    void shouldRejectNullEvent() {
        HearingComponent hearing = component(
                HearingProfile.neutral(),
                Vector3f.ZERO
        );

        assertThrows(
                NullPointerException.class,
                () -> hearing.canHear(null)
        );
    }

    private HearingComponent component(
            HearingProfile profile,
            Vector3f position
    ) {
        return new HearingComponent(
                registry,
                profile,
                () -> position
        );
    }

    private NoiseEvent event(
            long id,
            float radius,
            float intensity,
            Vector3f origin,
            float duration
    ) {
        return new NoiseEvent(
                id,
                NoiseEventType.FOOTSTEP,
                intensity,
                radius,
                origin,
                duration
        );
    }
}
