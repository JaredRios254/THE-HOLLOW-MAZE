package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Crea y distribuye eventos sonoros a suscriptores, conservando una cola
 * para que sistemas futuros puedan consultar los eventos pendientes.
 * No decide qué entidades escuchan ni cómo reaccionan.
 */
public final class NoiseEventDispatcher {

    private final List<Consumer<NoiseEvent>> listeners = new ArrayList<>();
    private final List<NoiseEvent> pendingEvents = new ArrayList<>();
    private long nextId = 1L;

    /** Crea, registra y distribuye un evento sonoro. */
    public NoiseEvent publish(
            NoiseEventType type,
            float intensity,
            float detectionRadius,
            Vector3f origin,
            float durationSeconds
    ) {
        NoiseEvent event = new NoiseEvent(
                nextId++, type, intensity, detectionRadius, origin, durationSeconds
        );
        pendingEvents.add(event);
        for (Consumer<NoiseEvent> listener : List.copyOf(listeners)) {
            listener.accept(event);
        }
        return event;
    }

    /** Registra un suscriptor; no admite referencias nulas ni duplicadas. */
    public void addListener(Consumer<NoiseEvent> listener) {
        Objects.requireNonNull(listener, "El suscriptor es obligatorio.");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /** Retira un suscriptor previamente registrado. */
    public void removeListener(Consumer<NoiseEvent> listener) {
        listeners.remove(listener);
    }

    /** Devuelve una copia de los eventos aún no consumidos. */
    public List<NoiseEvent> getPendingEvents() {
        return List.copyOf(pendingEvents);
    }

    /** Entrega y elimina todos los eventos pendientes. */
    public List<NoiseEvent> drainPendingEvents() {
        List<NoiseEvent> events = List.copyOf(pendingEvents);
        pendingEvents.clear();
        return events;
    }

    /** Elimina eventos pendientes y reinicia la secuencia de identificadores. */
    public void reset() {
        pendingEvents.clear();
        nextId = 1L;
    }

    /**
     * Libera todos los recursos internos al finalizar el ciclo de vida
     * del contexto que administra este distribuidor.
     */
    public void clear() {
        pendingEvents.clear();
        listeners.clear();
        nextId = 1L;
    }

    public int getPendingEventCount() {
        return pendingEvents.size();
    }

    public int getListenerCount() {
        return listeners.size();
    }
}
