package com.hollowmaze.ui.hud;

import com.hollowmaze.systems.noise.NoiseLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoiseIndicatorTest {

    @Test
    void silentLevelHasNoActiveBars() {
        assertEquals(0, NoiseIndicator.getActiveBarCount(NoiseLevel.SILENT));
    }

    @Test
    void levelsOneAndTwoHaveOneActiveBar() {
        assertEquals(1, NoiseIndicator.getActiveBarCount(NoiseLevel.LEVEL_1));
        assertEquals(1, NoiseIndicator.getActiveBarCount(NoiseLevel.LEVEL_2));
    }

    @Test
    void levelsThreeAndFourHaveTwoActiveBars() {
        assertEquals(2, NoiseIndicator.getActiveBarCount(NoiseLevel.LEVEL_3));
        assertEquals(2, NoiseIndicator.getActiveBarCount(NoiseLevel.LEVEL_4));
    }

    @Test
    void levelFiveHasThreeActiveBars() {
        assertEquals(3, NoiseIndicator.getActiveBarCount(NoiseLevel.LEVEL_5));
    }

    @Test
    void nullLevelIsRejectedForBarCount() {
        assertThrows(IllegalArgumentException.class,
                () -> NoiseIndicator.getActiveBarCount(null));
    }

    @Test
    void nullLevelIsRejectedForColor() {
        assertThrows(IllegalArgumentException.class,
                () -> NoiseIndicator.getBandColor(null));
    }
}
