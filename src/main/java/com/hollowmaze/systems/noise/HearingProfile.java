package com.hollowmaze.systems.noise;

/**
 * Configuración auditiva reutilizable e independiente de cualquier entidad.
 *
 * rangeMultiplier escala el radio declarado por cada evento. minimumIntensity
 * establece la intensidad mínima que el perfil puede percibir.
 */
public record HearingProfile(
        float rangeMultiplier,
        float minimumIntensity
) {

    public HearingProfile {
        if (!Float.isFinite(rangeMultiplier) || rangeMultiplier <= 0f) {
            throw new IllegalArgumentException(
                    "El multiplicador de alcance debe ser finito y mayor que cero."
            );
        }
        if (!Float.isFinite(minimumIntensity)
                || minimumIntensity < 0f
                || minimumIntensity > 100f) {
            throw new IllegalArgumentException(
                    "La intensidad mínima debe estar entre 0 y 100."
            );
        }
    }

    /** Perfil neutro: conserva el alcance del evento y no añade umbral. */
    public static HearingProfile neutral() {
        return new HearingProfile(1f, 0f);
    }
}
