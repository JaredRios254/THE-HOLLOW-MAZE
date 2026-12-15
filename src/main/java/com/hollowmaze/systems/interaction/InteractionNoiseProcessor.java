package com.hollowmaze.systems.interaction;

import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.jme3.math.Vector3f;

import java.util.Objects;
import java.util.Optional;

/**
 * Aplica los perfiles de ruido declarados por objetos después de una
 * interacción exitosa. Mantiene independiente el medidor acumulado
 * de la publicación de eventos sonoros.
 */
public final class InteractionNoiseProcessor {

    private final NoiseSystem noiseSystem;
    private final NoiseEventDispatcher eventDispatcher;

    public InteractionNoiseProcessor(
            NoiseSystem noiseSystem,
            NoiseEventDispatcher eventDispatcher
    ) {
        this.noiseSystem = Objects.requireNonNull(
                noiseSystem, "NoiseSystem es obligatorio."
        );
        this.eventDispatcher = Objects.requireNonNull(
                eventDispatcher, "NoiseEventDispatcher es obligatorio."
        );
    }

    /**
     * Procesa el ruido únicamente si la acción terminó correctamente.
     * Devuelve true cuando el objeto declaró y aplicó un perfil.
     */
    public boolean process(
            InteractionTarget target,
            InteractionAction action,
            InteractionResult result
    ) {
        if (target == null || action == null || result == null || !result.successful()) {
            return false;
        }

        Optional<InteractionNoiseProfile> optionalProfile =
                target.getInteractable().getNoiseProfile(action);
        if (optionalProfile == null || optionalProfile.isEmpty()) {
            return false;
        }

        InteractionNoiseProfile profile = optionalProfile.orElseThrow();
        noiseSystem.addActionNoise(profile.action(), profile.amount());

        profile.eventProfile().ifPresent(eventProfile -> {
            Vector3f origin = target.getSpatial().getWorldTranslation();
            eventDispatcher.publish(
                    eventProfile.type(),
                    eventProfile.intensity(),
                    eventProfile.detectionRadius(),
                    origin,
                    eventProfile.durationSeconds()
            );
        });
        return true;
    }
}
