package com.hollowmaze.systems.noise;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoiseSystemTest {

    private NoiseSystem noise;

    @BeforeEach
    void setUp() {
        noise = new NoiseSystem();
    }

    @Test
    void shouldStartSilent() {
        assertEquals(0f, noise.getCurrentNoise());
        assertEquals(0f, noise.getNormalizedNoise());
        assertEquals(NoiseLevel.SILENT, noise.getLevel());
    }

    @Test
    void shouldAccumulateWalkingRunningAndCrouchingNoiseByTime() {
        noise.addMovementNoise(NoiseSource.WALKING, 2f);
        assertEquals(4f, noise.getCurrentNoise(), 0.0001f);

        noise.addMovementNoise(NoiseSource.RUNNING, 2f);
        assertEquals(14f, noise.getCurrentNoise(), 0.0001f);

        noise.addMovementNoise(NoiseSource.CROUCHING, 2f);
        assertEquals(15f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldAccumulateDiscreteActionNoise() {
        noise.addActionNoise(NoiseAction.OPEN_DRAWER_CAREFULLY, 4f);
        noise.addActionNoise(NoiseAction.THROW_HEAVY_OBJECT, 30f);
        assertEquals(34f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldAllowVariableActionAmountsOnlyWithinTheirRanges() {
        noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 2f);
        noise.addActionNoise(NoiseAction.USE_MECHANICAL_OBJECT, 12f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 25f);
        assertEquals(39f, noise.getCurrentNoise(), 0.0001f);

        assertThrows(IllegalArgumentException.class,
                () -> noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 4f));
        assertThrows(IllegalArgumentException.class,
                () -> noise.addActionNoise(NoiseAction.OPEN_DOOR_CAREFULLY, 9f));
    }

    @Test
    void shouldClampNoiseAtOneHundred() {
        noise.addActionNoise(NoiseAction.THROW_HEAVY_OBJECT, 30f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        assertEquals(100f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldEnforceMinimumYellowLevelForFutureAlertActions() {
        noise.ensureAtLeastLevel(NoiseLevel.LEVEL_3);
        assertEquals(41f, noise.getCurrentNoise(), 0.0001f);
        assertEquals(NoiseLevel.LEVEL_3, noise.getLevel());

        noise.addActionNoise(NoiseAction.THROW_HEAVY_OBJECT, 30f);
        noise.ensureAtLeastLevel(NoiseLevel.LEVEL_3);
        assertEquals(71f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldNotDecayWhileAContinuousSourceIsActive() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.update(1f, true);
        assertEquals(35f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldReachZeroFromTwentyPointsInTwoPointThreeSeconds() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 20f);
        noise.update(2.3f, false);
        assertEquals(0f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldReachZeroFromFortyPointsInThreePointOneSeconds() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addMovementNoise(NoiseSource.WALKING, 2.5f);
        noise.update(3.1f, false);
        assertEquals(0f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldReachZeroFromSixtyPointsInFourPointTwoSeconds() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 25f);
        noise.update(4.2f, false);
        assertEquals(0f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldReachZeroFromEightyPointsInFivePointFourSeconds() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 3f);
        noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 3f);
        noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 3f);
        noise.addActionNoise(NoiseAction.USE_SILENT_OBJECT, 1f);
        assertEquals(80f, noise.getCurrentNoise(), 0.0001f);
        noise.update(5.4f, false);
        assertEquals(0f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldReachZeroFromOneHundredPointsInSixPointSevenSeconds() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 30f);
        noise.update(6.7f, false);
        assertEquals(0f, noise.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldSupportPartialDecayAndCrossMultipleBandsInOneUpdate() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 30f);
        noise.update(1.3f, false);
        assertEquals(80f, noise.getCurrentNoise(), 0.0001f);

        noise.update(0.6f, false);
        assertEquals(70f, noise.getCurrentNoise(), 0.001f);
    }

    @Test
    void shouldResetToSilence() {
        noise.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 35f);
        noise.reset();
        assertEquals(0f, noise.getCurrentNoise());
        assertEquals(NoiseLevel.SILENT, noise.getLevel());
    }

    @Test
    void shouldRejectInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> noise.addMovementNoise(null, 1f));
        assertThrows(IllegalArgumentException.class,
                () -> noise.addMovementNoise(NoiseSource.WALKING, -1f));
        assertThrows(IllegalArgumentException.class,
                () -> noise.addActionNoise(null, 1f));
        assertThrows(IllegalArgumentException.class,
                () -> noise.update(Float.NaN, false));
        assertThrows(IllegalArgumentException.class,
                () -> noise.ensureAtLeastLevel(null));
    }
}
