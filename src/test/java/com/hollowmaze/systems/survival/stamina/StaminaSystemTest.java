package com.hollowmaze.systems.survival.stamina;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaminaSystemTest {

    private StaminaSystem stamina;

    @BeforeEach
    void setUp() {
        stamina = new StaminaSystem();
    }

    @Test
    void shouldStartAtMaximumAndResting() {
        assertEquals(100f, stamina.getCurrentStamina());
        assertEquals(1f, stamina.getNormalizedStamina());
        assertEquals(StaminaState.RESTING, stamina.getState());
        assertTrue(stamina.canSprint());
    }

    @Test
    void shouldConsumeFivePointsPerSecond() {
        stamina.update(1f, true);
        assertEquals(95f, stamina.getCurrentStamina(), 0.0001f);
        assertEquals(StaminaState.SPRINTING, stamina.getState());
    }

    @Test
    void shouldAllowTwentySecondsOfSprintFromFullStamina() {
        stamina.update(20f, true);
        assertEquals(0f, stamina.getCurrentStamina(), 0.0001f);
        assertFalse(stamina.canSprint());
        assertTrue(stamina.isExhausted());
    }

    @Test
    void shouldNotRegenerateWhileSprintIsConsumingStamina() {
        stamina.update(5f, true);
        assertEquals(75f, stamina.getCurrentStamina(), 0.0001f);
        stamina.update(1f, true);
        assertEquals(70f, stamina.getCurrentStamina(), 0.0001f);
        assertEquals(StaminaState.SPRINTING, stamina.getState());
    }

    @Test
    void shouldApplyDelayAfterVoluntarySprintStop() {
        stamina.update(1f, true);
        stamina.update(0.25f, false);
        assertEquals(95f, stamina.getCurrentStamina(), 0.0001f);
        assertEquals(0.5f, stamina.getRecoveryDelayRemaining(), 0.0001f);
    }

    @Test
    void shouldRecoverTenPointsPerSecondAfterDelay() {
        stamina.update(1f, true);
        stamina.update(0.75f, false);
        stamina.update(1f, false);
        assertEquals(100f, stamina.getCurrentStamina(), 0.0001f);
    }

    @Test
    void shouldRecoverNormallyAtTenPointsPerSecondAndClampAtMaximum() {
        stamina.update(5f, true); // 75
        stamina.update(0.75f, false); // delay expires
        stamina.update(1f, false); // 85
        assertEquals(85f, stamina.getCurrentStamina(), 0.0001f);
    }

    @Test
    void shouldNotRecoverWhileSprintIsHeldAndAvailable() {
        stamina.update(10f, true);
        assertEquals(50f, stamina.getCurrentStamina(), 0.0001f);
        stamina.update(1f, true);
        assertEquals(45f, stamina.getCurrentStamina(), 0.0001f);
    }

    @Test
    void shouldEnterExhaustionAndRecoverAtFivePointsPerSecond() {
        stamina.update(20f, true);
        assertEquals(0f, stamina.getCurrentStamina(), 0.0001f);
        stamina.update(1f, false);
        assertEquals(5f, stamina.getCurrentStamina(), 0.0001f);
        assertEquals(StaminaState.EXHAUSTED, stamina.getState());
        assertTrue(stamina.isExhausted());
    }

    @Test
    void shouldKeepSprintLockedUntilFullRecovery() {
        stamina.update(20f, true);
        stamina.update(10f, false);
        assertEquals(50f, stamina.getCurrentStamina(), 0.0001f);
        assertFalse(stamina.canSprint());
        assertTrue(stamina.isExhausted());

        stamina.update(9.9f, false);
        assertEquals(99.5f, stamina.getCurrentStamina(), 0.0001f);
        assertFalse(stamina.canSprint());

        stamina.update(0.1f, false);
        assertEquals(100f, stamina.getCurrentStamina(), 0.0001f);
        assertTrue(stamina.canSprint());
        assertFalse(stamina.isExhausted());
    }

    @Test
    void shouldAllowSprintAtAnyPositiveAmountBeforeExhaustion() {
        stamina.update(19f, true);
        assertEquals(5f, stamina.getCurrentStamina(), 0.0001f);
        assertTrue(stamina.canSprint());
        assertEquals(StaminaState.SPRINTING, stamina.getState());
    }

    @Test
    void shouldRestoreStaminaThroughSpecialItemEvenDuringSprint() {
        stamina.update(10f, true);
        stamina.restore(15f);
        assertEquals(65f, stamina.getCurrentStamina(), 0.0001f);
    }

    @Test
    void shouldResetAllRuntimeValues() {
        stamina.update(20f, true);
        stamina.update(1f, false);
        stamina.reset();
        assertEquals(100f, stamina.getCurrentStamina());
        assertEquals(0f, stamina.getRecoveryDelayRemaining());
        assertEquals(StaminaState.RESTING, stamina.getState());
        assertTrue(stamina.canSprint());
        assertFalse(stamina.isExhausted());
    }

    @Test
    void shouldRejectInvalidDeltaTimeAndRestoreAmount() {
        assertThrows(IllegalArgumentException.class, () -> stamina.update(-0.1f, false));
        assertThrows(IllegalArgumentException.class, () -> stamina.update(Float.NaN, false));
        assertThrows(IllegalArgumentException.class, () -> stamina.restore(-1f));
        assertThrows(IllegalArgumentException.class, () -> stamina.restore(Float.NaN));
    }

    @Test
    void shouldAcceptZeroDeltaTimeWithoutChangingState() {
        stamina.update(0f, true);
        assertEquals(100f, stamina.getCurrentStamina());
        assertEquals(StaminaState.RESTING, stamina.getState());
    }
}
