package com.hollowmaze.systems.noise;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.math.Vector3f;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NoiseEventRegistryTest {

    private NoiseEventRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new NoiseEventRegistry();
    }

    @Test
    void shouldRegisterEventForItsConfiguredDuration() {
        NoiseEvent event = event(1L, 1f);
        registry.register(event);
        assertEquals(List.of(event), registry.getActiveEvents());
    }

    @Test
    void shouldExpireEventAfterItsDuration() {
        registry.register(event(1L, 1f));
        registry.update(1f);
        assertTrue(registry.getActiveEvents().isEmpty());
    }

    @Test
    void shouldKeepEventUntilDurationHasElapsed() {
        NoiseEvent event = event(1L, 1f);
        registry.register(event);
        registry.update(0.99f);
        assertEquals(List.of(event), registry.getActiveEvents());
    }

    @Test
    void shouldSupportMultipleEventsWithIndependentDurations() {
        NoiseEvent shortEvent = event(1L, 0.5f);
        NoiseEvent longEvent = event(2L, 2f);
        registry.register(shortEvent);
        registry.register(longEvent);
        registry.update(0.5f);
        assertEquals(List.of(longEvent), registry.getActiveEvents());
    }

    @Test
    void shouldIgnoreInstantaneousEvents() {
        registry.register(event(1L, 0f));
        assertEquals(0, registry.getActiveEventCount());
    }

    @Test
    void shouldFindOnlyActiveEventsWithinDetectionRadius() {
        NoiseEvent near = event(1L, 2f);
        NoiseEvent far = new NoiseEvent(2L, NoiseEventType.FOOTSTEP, 20f, 2f,
                new Vector3f(20f, 0f, 0f), 2f);
        registry.register(near);
        registry.register(far);
        assertEquals(List.of(near), registry.findDetectableEvents(Vector3f.ZERO));
    }

    @Test
    void shouldRejectDuplicateActiveIdentifiers() {
        registry.register(event(1L, 1f));
        assertThrows(IllegalArgumentException.class, () -> registry.register(event(1L, 2f)));
    }

    @Test
    void shouldRejectInvalidDeltaTime() {
        assertThrows(IllegalArgumentException.class, () -> registry.update(-0.1f));
        assertThrows(IllegalArgumentException.class, () -> registry.update(Float.NaN));
    }

    @Test
    void shouldClearAllActiveEvents() {
        registry.register(event(1L, 1f));
        registry.register(event(2L, 1f));
        registry.clear();
        assertEquals(0, registry.getActiveEventCount());
    }

    @Test
    void shouldReceiveEventsFromDispatcherListener() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        dispatcher.addListener(registry::onEvent);
        dispatcher.publish(NoiseEventType.FOOTSTEP, 20f, 5f, Vector3f.ZERO, 1f);
        assertEquals(1, registry.getActiveEventCount());
    }

    private NoiseEvent event(long id, float duration) {
        return new NoiseEvent(id, NoiseEventType.FOOTSTEP, 20f, 5f, Vector3f.ZERO, duration);
    }
}
