package com.hollowmaze.systems.interaction;

import com.hollowmaze.systems.noise.NoiseAction;
import com.hollowmaze.systems.noise.NoiseEventProfile;

import java.util.Objects;
import java.util.Optional;

/**
 * Declara el ruido que produce una acción exitosa de un objeto.
 * El evento espacial es opcional: una acción puede aumentar el medidor
 * sin publicar un evento detectable por otros sistemas.
 */
public record InteractionNoiseProfile(
        NoiseAction action,
        float amount,
        Optional<NoiseEventProfile> eventProfile
) {
    public InteractionNoiseProfile {
        if (action == null) {
            throw new IllegalArgumentException("La acción de ruido es obligatoria.");
        }
        if (!action.accepts(amount)) {
            throw new IllegalArgumentException(
                    "La cantidad de ruido no pertenece al rango permitido para " + action + "."
            );
        }
        Objects.requireNonNull(eventProfile, "El contenedor del evento no puede ser null.");
    }

    public static InteractionNoiseProfile meterOnly(NoiseAction action, float amount) {
        return new InteractionNoiseProfile(action, amount, Optional.empty());
    }
}
