package com.hollowmaze.systems.noise;

/** Parámetros del medidor de ruido y de su disminución natural. */
public record NoiseConfig(
        float maximumNoise,
        float walkingNoisePerSecond,
        float runningNoisePerSecond,
        float crouchingNoisePerSecond,
        float decay100To80Seconds,
        float decay80To60Seconds,
        float decay60To40Seconds,
        float decay40To20Seconds,
        float decay20To0Seconds
) {
    public NoiseConfig {
        requirePositive("El ruido máximo", maximumNoise);
        if (maximumNoise != 100f) {
            throw new IllegalArgumentException("El medidor de ruido debe tener un máximo de 100.");
        }
        requireNonNegative("El ruido al caminar", walkingNoisePerSecond);
        requireNonNegative("El ruido al correr", runningNoisePerSecond);
        requireNonNegative("El ruido al desplazarse agachado", crouchingNoisePerSecond);
        requirePositive("La duración de disminución de 100 a 80", decay100To80Seconds);
        requirePositive("La duración de disminución de 80 a 60", decay80To60Seconds);
        requirePositive("La duración de disminución de 60 a 40", decay60To40Seconds);
        requirePositive("La duración de disminución de 40 a 20", decay40To20Seconds);
        requirePositive("La duración de disminución de 20 a 0", decay20To0Seconds);
    }

    public static NoiseConfig defaultConfig() {
        return new NoiseConfig(
                100f,
                2f,
                5f,
                0.5f,
                1.3f,
                1.2f,
                1.1f,
                0.8f,
                2.3f
        );
    }

    private static void requirePositive(String name, float value) {
        if (!Float.isFinite(value) || value <= 0f) {
            throw new IllegalArgumentException(name + " debe ser mayor que cero.");
        }
    }

    private static void requireNonNegative(String name, float value) {
        if (!Float.isFinite(value) || value < 0f) {
            throw new IllegalArgumentException(name + " no puede ser negativo.");
        }
    }
}
