package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Evalúa qué eventos activos puede percibir un observador según su perfil
 * auditivo. No controla entidades ni produce reacciones o navegación.
 */
public final class NoisePerception {

    private final HearingProfile profile;

    public NoisePerception(HearingProfile profile) {
        this.profile = Objects.requireNonNull(
                profile, "El perfil auditivo es obligatorio."
        );
    }

    public HearingProfile getProfile() {
        return profile;
    }

    /** Comprueba intensidad mínima y alcance auditivo efectivo. */
    public boolean canHear(NoiseEvent event, Vector3f listenerPosition) {
        Objects.requireNonNull(event, "El evento sonoro es obligatorio.");
        validatePosition(listenerPosition);

        if (event.intensity() < profile.minimumIntensity()) {
            return false;
        }

        float effectiveRadius = event.detectionRadius() * profile.rangeMultiplier();
        return event.origin().distanceSquared(listenerPosition)
                <= effectiveRadius * effectiveRadius;
    }

    /** Devuelve los eventos perceptibles, conservando el orden de entrada. */
    public List<NoiseEvent> findAudibleEvents(
            Collection<NoiseEvent> events,
            Vector3f listenerPosition
    ) {
        Objects.requireNonNull(events, "La colección de eventos es obligatoria.");
        validatePosition(listenerPosition);

        List<NoiseEvent> audible = new ArrayList<>();
        for (NoiseEvent event : events) {
            Objects.requireNonNull(
                    event, "La colección no puede contener eventos null."
            );
            if (canHear(event, listenerPosition)) {
                audible.add(event);
            }
        }
        return List.copyOf(audible);
    }

    private static void validatePosition(Vector3f position) {
        if (position == null
                || !Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {
            throw new IllegalArgumentException(
                    "La posición de escucha debe contener coordenadas válidas."
            );
        }
    }
}
