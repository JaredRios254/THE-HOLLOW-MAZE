package com.hollowmaze.systems.interaction;

import com.hollowmaze.systems.noise.NoiseAction;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseEventProfile;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.systems.noise.NoiseLevel;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InteractionNoiseProcessorTest {

    private NoiseSystem noiseSystem;
    private NoiseEventDispatcher dispatcher;
    private InteractionNoiseProcessor processor;
    private Geometry spatial;

    @BeforeEach
    void setUp() {
        noiseSystem = new NoiseSystem();
        dispatcher = new NoiseEventDispatcher();
        processor = new InteractionNoiseProcessor(noiseSystem, dispatcher);
        spatial = new Geometry("TestObject", new Box(0.2f, 0.2f, 0.2f));
        spatial.setLocalTranslation(2f, 0f, 3f);
        spatial.updateGeometricState();
    }

    @Test
    void shouldApplyMeterNoiseAndPublishConfiguredEventAfterSuccess() {
        TestInteractable object = new TestInteractable(null);
        object.profile = new InteractionNoiseProfile(
                NoiseAction.OPEN_DRAWER_CAREFULLY,
                4f,
                Optional.of(new NoiseEventProfile(NoiseEventType.DRAWER, 25f, 6f, 0.4f))
        );

        boolean processed = processor.process(
                new InteractionTarget(spatial, object),
                InteractionAction.OPEN,
                InteractionResult.success("Cajón abierto.")
        );

        assertTrue(processed);
        assertEquals(4f, noiseSystem.getCurrentNoise(), 0.0001f);
        assertEquals(1, dispatcher.getPendingEventCount());
        var event = dispatcher.getPendingEvents().getFirst();
        assertEquals(NoiseEventType.DRAWER, event.type());
        assertEquals(new Vector3f(2f, 0f, 3f), event.origin());
        assertEquals(6f, event.detectionRadius(), 0.0001f);
    }

    @Test
    void shouldNotAddNoiseWhenInteractionWasRejected() {
        TestInteractable object = new TestInteractable(
                InteractionNoiseProfile.meterOnly(NoiseAction.OPEN_DRAWER_CAREFULLY, 4f)
        );

        boolean processed = processor.process(
                new InteractionTarget(spatial, object),
                InteractionAction.OPEN,
                InteractionResult.rejected("No se pudo abrir.")
        );

        assertFalse(processed);
        assertEquals(0f, noiseSystem.getCurrentNoise(), 0.0001f);
        assertEquals(0, dispatcher.getPendingEventCount());
    }

    @Test
    void shouldKeepInteractionSilentWhenNoProfileIsDeclared() {
        TestInteractable object = new TestInteractable(null);
        object.profile = null;

        boolean processed = processor.process(
                new InteractionTarget(spatial, object),
                InteractionAction.EXAMINE,
                InteractionResult.success("Examinado.")
        );

        assertFalse(processed);
        assertEquals(NoiseLevel.SILENT, noiseSystem.getLevel());
        assertEquals(0, dispatcher.getPendingEventCount());
    }

    @Test
    void shouldAllowMeterNoiseWithoutPublishingAnEvent() {
        TestInteractable object = new TestInteractable(
                InteractionNoiseProfile.meterOnly(NoiseAction.OPEN_DRAWER_CAREFULLY, 4f)
        );

        assertTrue(processor.process(
                new InteractionTarget(spatial, object),
                InteractionAction.OPEN,
                InteractionResult.success("Abierto.")
        ));
        assertEquals(4f, noiseSystem.getCurrentNoise(), 0.0001f);
        assertEquals(0, dispatcher.getPendingEventCount());
    }

    private static final class TestInteractable implements Interactable {
        private InteractionNoiseProfile profile;

        private TestInteractable(InteractionNoiseProfile profile) {
            this.profile = profile;
        }

        @Override public String getInteractionId() { return "noise-test-object"; }
        @Override public String getDisplayName() { return "Objeto de prueba"; }
        @Override public float getInteractionDistance() { return 2.5f; }
        @Override public Set<InteractionAction> getAvailableActions() {
            return Set.of(InteractionAction.OPEN, InteractionAction.EXAMINE);
        }
        @Override public boolean canInteract(InteractionAction action) { return true; }
        @Override public InteractionResult interact(InteractionAction action) {
            return InteractionResult.success("Acción completada.");
        }
        @Override public Optional<InteractionNoiseProfile> getNoiseProfile(InteractionAction action) {
            return Optional.ofNullable(profile);
        }
    }
}
