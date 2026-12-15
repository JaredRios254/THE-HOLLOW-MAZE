package com.hollowmaze.systems.noise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoiseLevelTest {

    @Test
    void shouldMapEveryBoundaryToTheAgreedLevel() {
        assertEquals(NoiseLevel.SILENT, NoiseLevel.fromNoise(0f));
        assertEquals(NoiseLevel.LEVEL_1, NoiseLevel.fromNoise(0.01f));
        assertEquals(NoiseLevel.LEVEL_1, NoiseLevel.fromNoise(20f));
        assertEquals(NoiseLevel.LEVEL_2, NoiseLevel.fromNoise(20.01f));
        assertEquals(NoiseLevel.LEVEL_2, NoiseLevel.fromNoise(40f));
        assertEquals(NoiseLevel.LEVEL_3, NoiseLevel.fromNoise(40.01f));
        assertEquals(NoiseLevel.LEVEL_3, NoiseLevel.fromNoise(60f));
        assertEquals(NoiseLevel.LEVEL_4, NoiseLevel.fromNoise(60.01f));
        assertEquals(NoiseLevel.LEVEL_4, NoiseLevel.fromNoise(80f));
        assertEquals(NoiseLevel.LEVEL_5, NoiseLevel.fromNoise(80.01f));
        assertEquals(NoiseLevel.LEVEL_5, NoiseLevel.fromNoise(100f));
    }

    @Test
    void shouldProvideTheAgreedIndicatorColorsAndBars() {
        assertEquals(NoiseLevel.IndicatorBand.GRAY, NoiseLevel.SILENT.indicatorBand());
        assertEquals(1, NoiseLevel.LEVEL_1.activeBars());
        assertEquals(NoiseLevel.IndicatorBand.GREEN, NoiseLevel.LEVEL_2.indicatorBand());
        assertEquals(2, NoiseLevel.LEVEL_3.activeBars());
        assertEquals(NoiseLevel.IndicatorBand.YELLOW, NoiseLevel.LEVEL_4.indicatorBand());
        assertEquals(3, NoiseLevel.LEVEL_5.activeBars());
        assertEquals(NoiseLevel.IndicatorBand.RED, NoiseLevel.LEVEL_5.indicatorBand());
    }

    @Test
    void shouldRejectValuesOutsideTheMeterRange() {
        assertThrows(IllegalArgumentException.class, () -> NoiseLevel.fromNoise(-0.1f));
        assertThrows(IllegalArgumentException.class, () -> NoiseLevel.fromNoise(100.1f));
        assertThrows(IllegalArgumentException.class, () -> NoiseLevel.fromNoise(Float.NaN));
    }
}
