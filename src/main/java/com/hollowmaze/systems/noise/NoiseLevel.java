package com.hollowmaze.systems.noise;

/** Nivel discreto derivado del valor continuo del medidor (0 a 100). */
public enum NoiseLevel {

    SILENT(0, 0f, 0f, IndicatorBand.GRAY, 0),
    LEVEL_1(1, 0f, 20f, IndicatorBand.GREEN, 1),
    LEVEL_2(2, 20f, 40f, IndicatorBand.GREEN, 1),
    LEVEL_3(3, 40f, 60f, IndicatorBand.YELLOW, 2),
    LEVEL_4(4, 60f, 80f, IndicatorBand.YELLOW, 2),
    LEVEL_5(5, 80f, 100f, IndicatorBand.RED, 3);

    private final int value;
    private final float lowerExclusive;
    private final float upperInclusive;
    private final IndicatorBand indicatorBand;
    private final int activeBars;

    NoiseLevel(
            int value,
            float lowerExclusive,
            float upperInclusive,
            IndicatorBand indicatorBand,
            int activeBars
    ) {
        this.value = value;
        this.lowerExclusive = lowerExclusive;
        this.upperInclusive = upperInclusive;
        this.indicatorBand = indicatorBand;
        this.activeBars = activeBars;
    }

    public int value() {
        return value;
    }

    public IndicatorBand indicatorBand() {
        return indicatorBand;
    }

    public int activeBars() {
        return activeBars;
    }

    public static NoiseLevel fromNoise(float noise) {
        if (!Float.isFinite(noise) || noise < 0f || noise > 100f) {
            throw new IllegalArgumentException("El ruido debe estar entre 0 y 100.");
        }
        if (noise == 0f) {
            return SILENT;
        }
        for (NoiseLevel level : values()) {
            if (noise > level.lowerExclusive && noise <= level.upperInclusive) {
                return level;
            }
        }
        throw new IllegalStateException("No se pudo clasificar el nivel de ruido.");
    }

    public enum IndicatorBand {
        GRAY,
        GREEN,
        YELLOW,
        RED
    }
}
