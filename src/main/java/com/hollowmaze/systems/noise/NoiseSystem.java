package com.hollowmaze.systems.noise;

/**
 * Administra el medidor continuo de ruido generado por Adriel.
 * No crea eventos sonoros ni conoce entidades, posiciones o elementos del HUD.
 */
public final class NoiseSystem {

    private static final float BAND_WIDTH = 20f;
    private static final float TIME_EPSILON = 0.000001f;

    private final NoiseConfig config;
    private float currentNoise;

    public NoiseSystem() {
        this(NoiseConfig.defaultConfig());
    }

    public NoiseSystem(NoiseConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("La configuración de ruido es obligatoria.");
        }
        this.config = config;
        reset();
    }

    /** Añade ruido continuo durante el tiempo indicado. */
    public void addMovementNoise(NoiseSource source, float deltaTime) {
        if (source == null) {
            throw new IllegalArgumentException("La fuente de ruido es obligatoria.");
        }
        validateDeltaTime(deltaTime);

        float rate = switch (source) {
            case WALKING -> config.walkingNoisePerSecond();
            case RUNNING -> config.runningNoisePerSecond();
            case CROUCHING -> config.crouchingNoisePerSecond();
        };
        addNoise(rate * deltaTime);
    }

    /** Añade ruido producido por una acción concreta, dentro de su rango permitido. */
    public void addActionNoise(NoiseAction action, float amount) {
        if (action == null) {
            throw new IllegalArgumentException("La acción que produce ruido es obligatoria.");
        }
        if (!action.accepts(amount)) {
            throw new IllegalArgumentException(
                    "La cantidad de ruido no pertenece al rango permitido para " + action + "."
            );
        }
        addNoise(amount);
    }

    /**
     * Asegura un nivel mínimo para acciones que posteriormente se clasifiquen
     * como alertas especiales. La lista de esas acciones aún no está definida.
     */
    public void ensureAtLeastLevel(NoiseLevel minimumLevel) {
        if (minimumLevel == null) {
            throw new IllegalArgumentException("El nivel mínimo es obligatorio.");
        }
        float minimumNoise = switch (minimumLevel) {
            case SILENT -> 0f;
            case LEVEL_1 -> 1f;
            case LEVEL_2 -> 21f;
            case LEVEL_3 -> 41f;
            case LEVEL_4 -> 61f;
            case LEVEL_5 -> 81f;
        };
        currentNoise = Math.max(currentNoise, minimumNoise);
    }

    /**
     * Actualiza la disminución natural. Mientras exista una fuente continua
     * activa, el medidor no disminuye en este paso.
     */
    public void update(float deltaTime, boolean noiseSourceActive) {
        validateDeltaTime(deltaTime);
        if (deltaTime == 0f || noiseSourceActive || currentNoise <= 0f) {
            return;
        }
        decay(deltaTime);
    }

    private void decay(float deltaTime) {
        float remainingTime = deltaTime;
        while (remainingTime > TIME_EPSILON && currentNoise > 0f) {
            float lowerBoundary;
            float duration;

            if (currentNoise > 80f) {
                lowerBoundary = 80f;
                duration = config.decay100To80Seconds();
            } else if (currentNoise > 60f) {
                lowerBoundary = 60f;
                duration = config.decay80To60Seconds();
            } else if (currentNoise > 40f) {
                lowerBoundary = 40f;
                duration = config.decay60To40Seconds();
            } else if (currentNoise > 20f) {
                lowerBoundary = 20f;
                duration = config.decay40To20Seconds();
            } else {
                lowerBoundary = 0f;
                duration = config.decay20To0Seconds();
            }

            float pointsPerSecond = BAND_WIDTH / duration;
            float timeToBoundary = (currentNoise - lowerBoundary) / pointsPerSecond;

            if (remainingTime >= timeToBoundary) {
                currentNoise = lowerBoundary;
                remainingTime -= timeToBoundary;
            } else {
                currentNoise = Math.max(
                        lowerBoundary,
                        currentNoise - pointsPerSecond * remainingTime
                );
                remainingTime = 0f;
            }
        }
    }

    private void addNoise(float amount) {
        if (!Float.isFinite(amount) || amount < 0f) {
            throw new IllegalArgumentException("El ruido añadido debe ser finito y no negativo.");
        }
        currentNoise = Math.min(config.maximumNoise(), currentNoise + amount);
    }

    public float getCurrentNoise() {
        return currentNoise;
    }

    public float getMaximumNoise() {
        return config.maximumNoise();
    }

    public float getNormalizedNoise() {
        return currentNoise / config.maximumNoise();
    }

    public NoiseLevel getLevel() {
        return NoiseLevel.fromNoise(currentNoise);
    }

    public NoiseConfig getConfig() {
        return config;
    }

    public void reset() {
        currentNoise = 0f;
    }

    private void validateDeltaTime(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("El tiempo de actualización debe ser finito y no negativo.");
        }
    }
}
