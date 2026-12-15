package com.hollowmaze.systems.noise;

/**
 * Parámetros espaciales de un evento sonoro concreto.
 * Los valores deben definirse en cada objeto o mecanismo que produzca el sonido;
 * el sistema no asigna radios ni duraciones universales.
 */
public record NoiseEventProfile(
        NoiseEventType type,
        float intensity,
        float detectionRadius,
        float durationSeconds
) {
    public NoiseEventProfile {
        if (type == null) {
            throw new IllegalArgumentException("El tipo del evento sonoro es obligatorio.");
        }
        if (!Float.isFinite(intensity) || intensity < 0f || intensity > 100f) {
            throw new IllegalArgumentException("La intensidad debe estar entre 0 y 100.");
        }
        if (!Float.isFinite(detectionRadius) || detectionRadius <= 0f) {
            throw new IllegalArgumentException("El radio de detección debe ser mayor que cero.");
        }
        if (!Float.isFinite(durationSeconds) || durationSeconds < 0f) {
            throw new IllegalArgumentException("La duración debe ser finita y no negativa.");
        }
    }
}
