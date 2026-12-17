
package com.hollowmaze.entity.creatures.susurrante;

/**
 * Configuración del ciclo de comportamiento de El Susurrante.
 */
public record SusurranteBehaviorConfig(
        float investigationDurationSeconds
) {

    public SusurranteBehaviorConfig {
        if (!Float.isFinite(investigationDurationSeconds)
                || investigationDurationSeconds <= 0f) {
            throw new IllegalArgumentException(
                    "La duración de investigación debe ser positiva y finita."
            );
        }
    }

    /**
     * Configuración provisional para desarrollo.
     */
    public static SusurranteBehaviorConfig developmentConfig() {
        return new SusurranteBehaviorConfig(3f);
    }
}
