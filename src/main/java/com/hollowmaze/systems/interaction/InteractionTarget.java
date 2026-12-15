package com.hollowmaze.systems.interaction;

import com.jme3.scene.Spatial;

import java.util.Objects;

/**
 * Vincula un objeto lógico interactuable con su representación espacial.
 *
 * La instancia se crea y administra mediante InteractionSystem. La
 * representación espacial puede ser un Geometry o un Node que contenga
 * varias geometrías.
 */
public final class InteractionTarget {

    private final Spatial spatial;
    private final Interactable interactable;

    InteractionTarget(Spatial spatial, Interactable interactable) {
        this.spatial = Objects.requireNonNull(spatial, "El Spatial no puede ser null.");
        this.interactable = Objects.requireNonNull(
                interactable,
                "El objeto interactuable no puede ser null."
        );
    }

    public Spatial getSpatial() {
        return spatial;
    }

    public Interactable getInteractable() {
        return interactable;
    }

    public String getInteractionId() {
        return interactable.getInteractionId();
    }

    public String getDisplayName() {
        return interactable.getDisplayName();
    }

    public float getInteractionDistance() {
        return interactable.getInteractionDistance();
    }
}
