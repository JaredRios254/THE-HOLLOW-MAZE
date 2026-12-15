package com.hollowmaze.systems.noise;

import static org.junit.jupiter.api.Assertions.*;
import com.jme3.math.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class NoiseEventDispatcherTest {

    @Test
    void shouldCreateSequentialIdsAndQueueEvents() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        NoiseEvent first = publish(dispatcher);
        NoiseEvent second = publish(dispatcher);
        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
        assertEquals(2, dispatcher.getPendingEventCount());
    }

    @Test
    void shouldNotifyListeners() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        List<NoiseEvent> received = new ArrayList<>();
        dispatcher.addListener(received::add);
        NoiseEvent event = publish(dispatcher);
        assertEquals(List.of(event), received);
    }

    @Test
    void shouldAvoidDuplicateListeners() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        Consumer<NoiseEvent> listener = event -> { };
        dispatcher.addListener(listener);
        dispatcher.addListener(listener);
        assertEquals(1, dispatcher.getListenerCount());
    }

    @Test
    void shouldRemoveListener() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        Consumer<NoiseEvent> listener = event -> { };
        dispatcher.addListener(listener);
        dispatcher.removeListener(listener);
        assertEquals(0, dispatcher.getListenerCount());
    }

    @Test
    void shouldReturnImmutablePendingSnapshot() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        publish(dispatcher);
        List<NoiseEvent> snapshot = dispatcher.getPendingEvents();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }

    @Test
    void shouldDrainPendingEvents() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        publish(dispatcher);
        List<NoiseEvent> drained = dispatcher.drainPendingEvents();
        assertEquals(1, drained.size());
        assertEquals(0, dispatcher.getPendingEventCount());
    }

    @Test
    void shouldResetQueueAndIdsWithoutRemovingListeners() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        Consumer<NoiseEvent> listener = event -> { };
        dispatcher.addListener(listener);
        publish(dispatcher);
        dispatcher.reset();
        NoiseEvent next = publish(dispatcher);
        assertEquals(1L, next.id());
        assertEquals(1, dispatcher.getListenerCount());
        assertEquals(1, dispatcher.getPendingEventCount());
    }

    @Test
    void shouldClearListenersEventsAndRestartIds() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        dispatcher.addListener(event -> { });
        publish(dispatcher);

        dispatcher.clear();
        NoiseEvent next = publish(dispatcher);

        assertEquals(0, dispatcher.getListenerCount());
        assertEquals(1, dispatcher.getPendingEventCount());
        assertEquals(1L, next.id());
    }

    @Test
    void shouldRejectNullListener() {
        NoiseEventDispatcher dispatcher = new NoiseEventDispatcher();
        assertThrows(NullPointerException.class, () -> dispatcher.addListener(null));
    }

    private NoiseEvent publish(NoiseEventDispatcher dispatcher) {
        return dispatcher.publish(NoiseEventType.IMPACT, 35f, 8f, Vector3f.ZERO, 0f);
    }
}
