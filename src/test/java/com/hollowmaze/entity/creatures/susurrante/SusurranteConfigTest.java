package com.hollowmaze.entity.creatures.susurrante;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SusurranteConfigTest {

    @Test
    void shouldProvideDevelopmentHearingProfile() {

        SusurranteConfig config =
                SusurranteConfig.developmentConfig();

        assertEquals(
                2.0f,
                config.hearingProfile().rangeMultiplier()
        );

        assertEquals(
                1.0f,
                config.hearingProfile().minimumIntensity()
        );
    }

    @Test
    void shouldRejectNullHearingProfile() {

        assertThrows(
                NullPointerException.class,
                () -> new SusurranteConfig(null)
        );
    }
}