package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;

/**
 * Describe un sonido individual y su información espacial.
 * Es independiente del medidor acumulado y no contiene lógica de entidades.
 */
public record NoiseEvent(
        long id,
        NoiseEventType type,
        float intensity,
        float detectionRadius,
        Vector3f origin,
        float durationSeconds
) {
    public NoiseEvent {
        if (id <= 0L) {
            throw new IllegalArgumentException("El identificador del evento debe ser positivo.");
        }
        if (type == null) {
            throw new IllegalArgumentException("El tipo de evento es obligatorio.");
        }
        if (!Float.isFinite(intensity) || intensity < 0f || intensity > 100f) {
            throw new IllegalArgumentException("La intensidad debe estar entre 0 y 100.");
        }
        if (!Float.isFinite(detectionRadius) || detectionRadius <= 0f) {
            throw new IllegalArgumentException("El radio de detección debe ser mayor que cero.");
        }
        if (origin == null || !isFinite(origin)) {
            throw new IllegalArgumentException("El origen debe contener coordenadas válidas.");
        }
        if (!Float.isFinite(durationSeconds) || durationSeconds < 0f) {
            throw new IllegalArgumentException("La duración no puede ser negativa.");
        }
        origin = origin.clone();
    }

    /** Devuelve una copia para impedir que el evento sea modificado externamente. */
    @Override
    public Vector3f origin() {
        return origin.clone();
    }

    private static boolean isFinite(Vector3f value) {
        return Float.isFinite(value.x)
                && Float.isFinite(value.y)
                && Float.isFinite(value.z);
    }
}
