package com.hollowmaze.entity.creatures.susurrante;

import com.hollowmaze.systems.noise.HearingProfile;

import java.util.Objects;

/**
 * Configuración propia de El Susurrante.
 *
 * Mantiene sus parámetros independientes de la escena
 * y de los valores generales del sistema de ruido.
 */
public record SusurranteConfig(
        HearingProfile hearingProfile
) {

    public SusurranteConfig {
        Objects.requireNonNull(
                hearingProfile,
                "El perfil auditivo de El Susurrante es obligatorio."
        );
    }

    /**
     * Configuración inicial para las pruebas de desarrollo.
     *
     * El alcance se multiplica por dos respecto al radio
     * declarado por cada evento sonoro.
     *
     * La intensidad mínima evita percibir eventos sin
     * intensidad sonora efectiva.
     *
     * Estos valores son provisionales y podrán ajustarse
     * después de las pruebas dentro del escenario.
     */
    public static SusurranteConfig developmentConfig() {

        return new SusurranteConfig(
                new HearingProfile(
                        2.0f,
                        1.0f
                )
        );
    }
}