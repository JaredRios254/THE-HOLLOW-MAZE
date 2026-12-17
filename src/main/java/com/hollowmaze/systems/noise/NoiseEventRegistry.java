package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Mantiene los eventos sonoros activos durante su duración configurada.
 * Puede suscribirse a NoiseEventDispatcher mediante el método onEvent.
 * No implementa percepción, oclusión ni reacción de entidades.
 */
public final class NoiseEventRegistry {

    private final Map<Long, ActiveEvent> activeEvents = new LinkedHashMap<>();

    /** Recibe un evento publicado y lo registra durante su duración. */
    public void onEvent(NoiseEvent event) {
        register(event);
    }

    /**
     * Registra un evento. Los eventos de duración cero son instantáneos
     * y no permanecen en el registro de eventos activos.
     */
    public void register(NoiseEvent event) {
        Objects.requireNonNull(event, "El evento sonoro es obligatorio.");
        if (event.durationSeconds() <= 0f) {
            return;
        }
        if (activeEvents.containsKey(event.id())) {
            throw new IllegalArgumentException("Ya existe un evento activo con ese identificador.");
        }
        activeEvents.put(event.id(), new ActiveEvent(event, event.durationSeconds()));
    }

    /** Avanza el tiempo y elimina los eventos cuya duración haya terminado. */
    public void update(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("deltaTime debe ser finito y no negativo.");
        }
        if (deltaTime == 0f || activeEvents.isEmpty()) {
            return;
        }
        List<Long> expired = new ArrayList<>();
        for (Map.Entry<Long, ActiveEvent> entry : activeEvents.entrySet()) {
            ActiveEvent active = entry.getValue();
            active.remainingSeconds -= deltaTime;
            if (active.remainingSeconds <= 0f) {
                expired.add(entry.getKey());
            }
        }
        expired.forEach(activeEvents::remove);
    }

    /** Devuelve una instantánea inmutable de todos los eventos activos. */
    public List<NoiseEvent> getActiveEvents() {
        return activeEvents.values().stream().map(active -> active.event).toList();
    }

    /** Devuelve los eventos activos cuyo radio alcanza la posición indicada. */
    public List<NoiseEvent> findDetectableEvents(Vector3f listenerPosition) {
        return NoiseEventDetection.findDetectableEvents(getActiveEvents(), listenerPosition);
    }

    public int getActiveEventCount() {
        return activeEvents.size();
    }

    /** Elimina todos los eventos activos. */
    public void clear() {
        activeEvents.clear();
    }

    private static final class ActiveEvent {
        private final NoiseEvent event;
        private float remainingSeconds;

        private ActiveEvent(NoiseEvent event, float remainingSeconds) {
            this.event = event;
            this.remainingSeconds = remainingSeconds;
        }
    }
}
