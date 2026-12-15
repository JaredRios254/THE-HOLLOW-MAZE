package com.hollowmaze.systems.noise;

/**
 * Configuración de la emisión de pasos por distancia recorrida.
 * Los valores predeterminados son parámetros iniciales de desarrollo y
 * pueden ajustarse sin modificar PlayerMovementControl.
 */
public record MovementSoundConfig(
        float walkingStepDistance,
        float runningStepDistance,
        NoiseEventProfile walkingProfile,
        NoiseEventProfile runningProfile
) {
    public MovementSoundConfig {
        if (!Float.isFinite(walkingStepDistance) || walkingStepDistance <= 0f
                || !Float.isFinite(runningStepDistance) || runningStepDistance <= 0f) {
            throw new IllegalArgumentException("Las distancias entre pasos deben ser finitas y mayores que cero.");
        }
        if (walkingProfile == null || runningProfile == null) {
            throw new IllegalArgumentException("Los perfiles sonoros de caminar y correr son obligatorios.");
        }
        if (walkingProfile.type() != NoiseEventType.FOOTSTEP
                || runningProfile.type() != NoiseEventType.FOOTSTEP) {
            throw new IllegalArgumentException("Los perfiles de desplazamiento deben ser eventos FOOTSTEP.");
        }
    }

    /** Valores provisionales para probar la cadencia; se afinarán con pruebas de juego. */
    public static MovementSoundConfig defaultConfig() {
        return new MovementSoundConfig(
                1.4f,
                1.0f,
                new NoiseEventProfile(NoiseEventType.FOOTSTEP, 18f, 6f, 0.18f),
                new NoiseEventProfile(NoiseEventType.FOOTSTEP, 32f, 10f, 0.22f)
        );
    }
}
