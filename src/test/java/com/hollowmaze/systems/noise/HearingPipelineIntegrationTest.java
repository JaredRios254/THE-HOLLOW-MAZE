
package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HearingPipelineIntegrationTest {

    private NoiseEventDispatcher dispatcher;
    private NoiseEventRegistry registry;

    @BeforeEach
    void setUp() {
        dispatcher = new NoiseEventDispatcher();
        registry = new NoiseEventRegistry();

        dispatcher.addListener(registry::onEvent);
    }

    @Test
    void shouldTransmitPublishedSoundToHearingComponent() {
        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> Vector3f.ZERO
        );

        dispatcher.publish(
                NoiseEventType.FOOTSTEP,
                20f,
                5f,
                new Vector3f(3f, 0f, 0f),
                1f
        );

        List<NoiseEvent> audibleEvents = hearing.findAudibleEvents();

        assertEquals(1, audibleEvents.size());
        assertEquals(20f, audibleEvents.getFirst().intensity());
        assertTrue(hearing.canHear(audibleEvents.getFirst()));
    }

    @Test
    void shouldApplyDifferentHearingProfilesToSameSound() {
        HearingComponent normalHearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> Vector3f.ZERO
        );

        HearingComponent enhancedHearing = new HearingComponent(
                registry,
                new HearingProfile(2f, 30f),
                () -> Vector3f.ZERO
        );

        dispatcher.publish(
                NoiseEventType.FOOTSTEP,
                35f,
                5f,
                new Vector3f(8f, 0f, 0f),
                1f
        );

        assertTrue(normalHearing.findAudibleEvents().isEmpty());
        assertEquals(1, enhancedHearing.findAudibleEvents().size());
    }

    @Test
    void shouldStopPerceivingSoundAfterItsExpiration() {
        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> Vector3f.ZERO
        );

        dispatcher.publish(
                NoiseEventType.FOOTSTEP,
                20f,
                5f,
                Vector3f.ZERO,
                1f
        );

        assertEquals(1, hearing.findAudibleEvents().size());

        registry.update(1f);

        assertTrue(hearing.findAudibleEvents().isEmpty());
    }

    @Test
    void shouldAllowMultipleEntitiesToPerceiveSameEvent() {
        HearingComponent firstEntity = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> Vector3f.ZERO
        );

        HearingComponent secondEntity = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> new Vector3f(2f, 0f, 0f)
        );

        dispatcher.publish(
                NoiseEventType.FOOTSTEP,
                20f,
                5f,
                Vector3f.ZERO,
                1f
        );

        assertEquals(1, firstEntity.findAudibleEvents().size());
        assertEquals(1, secondEntity.findAudibleEvents().size());
    }

    @Test
    void shouldNotPerceiveSoundOutsideEachEntityEffectiveRange() {
        HearingComponent firstEntity = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                () -> Vector3f.ZERO
        );

        HearingComponent secondEntity = new HearingComponent(
                registry,
                new HearingProfile(2f, 0f),
                () -> Vector3f.ZERO
        );

        dispatcher.publish(
                NoiseEventType.FOOTSTEP,
                20f,
                5f,
                new Vector3f(7f, 0f, 0f),
                1f
        );

        assertTrue(firstEntity.findAudibleEvents().isEmpty());
        assertEquals(1, secondEntity.findAudibleEvents().size());
    }
}
