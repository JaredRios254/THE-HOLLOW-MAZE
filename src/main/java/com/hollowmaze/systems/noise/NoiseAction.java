
package com.hollowmaze.systems.noise;

/**
 * Acciones discretas que pueden producir ruido.
 *
 * Los rangos permiten que objetos o situaciones concretas ajusten
 * el valor sin modificar el sistema central.
 */
public enum NoiseAction {

    OPEN_DRAWER_CAREFULLY(4f, 4f),
    OPEN_DRAWER_BRUSQUELY(10f, 10f),

    OPEN_DOOR_CAREFULLY(8f, 8f),
    OPEN_DOOR_BRUSQUELY(18f, 18f),
    CLOSE_DOOR_CAREFULLY(8f, 8f),

    DROP_SMALL_OBJECT(8f, 8f),
    DROP_HEAVY_OBJECT(20f, 20f),

    THROW_SMALL_OBJECT(15f, 15f),
    THROW_HEAVY_OBJECT(30f, 30f),

    USE_SILENT_OBJECT(0f, 3f),
    USE_MECHANICAL_OBJECT(8f, 15f),

    CAUSE_ACCIDENT(15f, 35f);

    private final float minimumNoise;
    private final float maximumNoise;

    NoiseAction(float minimumNoise, float maximumNoise) {
        this.minimumNoise = minimumNoise;
        this.maximumNoise = maximumNoise;
    }

    public float minimumNoise() {
        return minimumNoise;
    }

    public float maximumNoise() {
        return maximumNoise;
    }

    public boolean accepts(float amount) {
        return Float.isFinite(amount)
                && amount >= minimumNoise
                && amount <= maximumNoise;
    }
}
