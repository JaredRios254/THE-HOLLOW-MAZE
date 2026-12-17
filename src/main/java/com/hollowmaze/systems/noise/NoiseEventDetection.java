package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Evalúa el alcance espacial básico de eventos sonoros.
 *
 * No representa una entidad ni implementa audición, oclusión, atenuación,
 * prioridades o respuestas de inteligencia artificial. Solo comprueba
 * si una posición se encuentra dentro del radio declarado por el evento.
 */
public final class NoiseEventDetection {

    private NoiseEventDetection() {
        throw new UnsupportedOperationException("Clase de utilidades.");
    }

    /**
     * Comprueba si una posición está dentro o exactamente en el límite
     * del radio de detección del evento. La distancia es tridimensional.
     */
    public static boolean isWithinDetectionRadius(
            NoiseEvent event,
            Vector3f listenerPosition
    ) {
        Objects.requireNonNull(event, "El evento sonoro es obligatorio.");
        validatePosition(listenerPosition);

        float radius = event.detectionRadius();
        return event.origin().distanceSquared(listenerPosition) <= radius * radius;
    }

    /**
     * Devuelve los eventos cuyo radio alcanza una posición determinada.
     * El resultado es una lista inmutable y conserva el orden de entrada.
     */
    public static List<NoiseEvent> findDetectableEvents(
            Collection<NoiseEvent> events,
            Vector3f listenerPosition
    ) {
        Objects.requireNonNull(events, "La colección de eventos es obligatoria.");
        validatePosition(listenerPosition);

        List<NoiseEvent> detectable = new ArrayList<>();
        for (NoiseEvent event : events) {
            Objects.requireNonNull(event, "La colección no puede contener eventos null.");
            if (isWithinDetectionRadius(event, listenerPosition)) {
                detectable.add(event);
            }
        }
        return List.copyOf(detectable);
    }

    private static void validatePosition(Vector3f position) {
        if (position == null
                || !Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {
            throw new IllegalArgumentException(
                    "La posición de escucha debe contener coordenadas válidas."
            );
        }
    }
}
