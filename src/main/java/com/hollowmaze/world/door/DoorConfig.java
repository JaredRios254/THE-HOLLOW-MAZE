
package com.hollowmaze.world.door;

import java.util.Objects;

/**
 * Configuración independiente de una puerta.
 *
 * Los tiempos representan la duración completa de cada transición.
 */
public record DoorConfig(
        String id,
        float openingDurationSeconds,
        float closingDurationSeconds,
        boolean startsLocked
) {

    public DoorConfig {

        Objects.requireNonNull(id, "Door id cannot be null");

        if (id.isBlank()) {
            throw new IllegalArgumentException(
                    "Door id cannot be blank"
            );
        }

        if (!Float.isFinite(openingDurationSeconds)
                || openingDurationSeconds <= 0f) {

            throw new IllegalArgumentException(
                    "Opening duration must be finite and positive"
            );
        }

        if (!Float.isFinite(closingDurationSeconds)
                || closingDurationSeconds <= 0f) {

            throw new IllegalArgumentException(
                    "Closing duration must be finite and positive"
            );
        }
    }

    public static DoorConfig developmentConfig(String id) {

        return new DoorConfig(
                id,
                1.2f,
                1.0f,
                false
        );
    }
}
