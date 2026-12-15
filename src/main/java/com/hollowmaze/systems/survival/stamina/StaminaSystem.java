package com.hollowmaze.systems.survival.stamina;

/**
 * Administra la resistencia independientemente del movimiento y del HUD.
 * La regeneración natural nunca ocurre mientras el sprint está consumiendo
 * resistencia. Los objetos especiales podrán modificar el recurso mediante
 * una API específica cuando se implemente el sistema de consumibles.
 */
public final class StaminaSystem {

    private final StaminaConfig config;
    private float currentStamina;
    private float recoveryDelayRemaining;
    private StaminaState state;
    private boolean sprintRequestedLastUpdate;
    private boolean exhaustedLock;

    public StaminaSystem() {
        this(StaminaConfig.defaultConfig());
    }

    public StaminaSystem(StaminaConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("La configuración de resistencia es obligatoria.");
        }
        this.config = config;
        reset();
    }

    public void update(float deltaTime, boolean sprintRequested) {
        validateDeltaTime(deltaTime);
        if (deltaTime == 0f) {
            return;
        }

        // Si el sprint está disponible y se solicita, solo se consume.
        if (!exhaustedLock && sprintRequested && currentStamina > 0f) {
            drain(deltaTime);
            sprintRequestedLastUpdate = true;
            return;
        }

        // Tras llegar a cero, el bloqueo persiste hasta recuperar el máximo.
        // El jugador ya no está corriendo: por eso puede regenerar lentamente.
        if (exhaustedLock) {
            sprintRequestedLastUpdate = false;
            recoveryDelayRemaining = 0f;
            recover(deltaTime, config.exhaustedRecoveryPerSecond());
            if (currentStamina >= config.maximumStamina()) {
                exhaustedLock = false;
                state = StaminaState.RESTING;
            } else {
                state = StaminaState.EXHAUSTED;
            }
            return;
        }

        // Retraso únicamente al dejar de consumir resistencia voluntariamente.
        if (sprintRequestedLastUpdate) {
            recoveryDelayRemaining = config.recoveryDelaySeconds();
        }
        sprintRequestedLastUpdate = false;

        if (recoveryDelayRemaining > 0f) {
            recoveryDelayRemaining = Math.max(0f, recoveryDelayRemaining - deltaTime);
            state = StaminaState.RECOVERING;
            return;
        }

        if (currentStamina < config.maximumStamina()) {
            recover(deltaTime, config.recoveryPerSecond());
            state = currentStamina >= config.maximumStamina()
                    ? StaminaState.RESTING
                    : StaminaState.RECOVERING;
        } else {
            state = StaminaState.RESTING;
        }
    }

    private void drain(float deltaTime) {
        currentStamina = Math.max(
                0f,
                currentStamina - config.sprintDrainPerSecond() * deltaTime
        );
        if (currentStamina <= 0f) {
            exhaustedLock = true;
            recoveryDelayRemaining = 0f;
            state = StaminaState.EXHAUSTED;
        } else {
            state = StaminaState.SPRINTING;
        }
    }

    private void recover(float deltaTime, float rate) {
        currentStamina = Math.min(
                config.maximumStamina(),
                currentStamina + rate * deltaTime
        );
    }

    /** El sprint se bloquea desde el agotamiento hasta recuperar el 100%. */
    public boolean canSprint() {
        return currentStamina > 0f && !exhaustedLock;
    }

    public float getCurrentStamina() {
        return currentStamina;
    }

    public float getMaximumStamina() {
        return config.maximumStamina();
    }

    public float getNormalizedStamina() {
        return currentStamina / config.maximumStamina();
    }

    public StaminaState getState() {
        return state;
    }

    public float getRecoveryDelayRemaining() {
        return recoveryDelayRemaining;
    }

    public boolean isExhausted() {
        return exhaustedLock;
    }

    public StaminaConfig getConfig() {
        return config;
    }

    /** Restaura resistencia; reservado para objetos y efectos especiales. */
    public void restore(float amount) {
        if (!Float.isFinite(amount) || amount < 0f) {
            throw new IllegalArgumentException("La cantidad restaurada debe ser finita y no negativa.");
        }
        currentStamina = Math.min(config.maximumStamina(), currentStamina + amount);
        if (exhaustedLock && currentStamina >= config.maximumStamina()) {
            exhaustedLock = false;
            state = StaminaState.RESTING;
        } else if (!exhaustedLock && currentStamina >= config.maximumStamina()) {
            state = StaminaState.RESTING;
        }
    }

    public void reset() {
        currentStamina = config.maximumStamina();
        recoveryDelayRemaining = 0f;
        state = StaminaState.RESTING;
        sprintRequestedLastUpdate = false;
        exhaustedLock = false;
    }

    private void validateDeltaTime(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("El tiempo de actualización debe ser finito y no negativo.");
        }
    }
}
