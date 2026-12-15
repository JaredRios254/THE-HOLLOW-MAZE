package com.hollowmaze.systems.survival.stamina;

/** Parámetros de consumo y recuperación expresados en puntos por segundo. */
public record StaminaConfig(
        float maximumStamina,
        float sprintDrainPerSecond,
        float recoveryPerSecond,
        float exhaustedRecoveryPerSecond,
        float recoveryDelaySeconds
) {
    public StaminaConfig {
        requirePositive("La resistencia máxima", maximumStamina);
        requirePositive("El consumo de sprint", sprintDrainPerSecond);
        requirePositive("La recuperación normal", recoveryPerSecond);
        requirePositive("La recuperación por agotamiento", exhaustedRecoveryPerSecond);
        requireNonNegative("El retraso de recuperación", recoveryDelaySeconds);
    }

    public static StaminaConfig defaultConfig() {
        return new StaminaConfig(100f, 5f, 10f, 5f, 0.75f);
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
