
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.systems.noise.HearingComponent;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.jme3.math.Vector3f;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Selecciona los eventos acústicos audibles más cercanos.
 *
 * Conserva el objetivo actual aunque el evento expire, hasta que
 * sea sustituido por otro evento más cercano o se limpie explícitamente.
 *
 * Mantiene historiales independientes de sonidos investigados
 * y sonidos considerados inaccesibles.
 */
public final class NoiseTargetSelector {

    private final HearingComponent hearingComponent;
    private final Supplier<Vector3f> positionSupplier;

    private final Set<Long> investigatedEventIds = new HashSet<>();
    private final Set<Long> unreachableEventIds = new HashSet<>();

    private NoiseEvent currentTarget;

    public NoiseTargetSelector(
            HearingComponent hearingComponent,
            Supplier<Vector3f> positionSupplier
    ) {
        this.hearingComponent = Objects.requireNonNull(
                hearingComponent,
                "HearingComponent cannot be null"
        );

        this.positionSupplier = Objects.requireNonNull(
                positionSupplier,
                "Position supplier cannot be null"
        );
    }

    /**
     * Actualiza la selección acústica.
     *
     * Un nuevo evento solamente sustituye al objetivo actual
     * si se encuentra más cerca de la criatura.
     */
    public Optional<NoiseEvent> update() {

        if (currentTarget != null
                && isExcluded(currentTarget.id())) {
            currentTarget = null;
        }

        Vector3f currentPosition = getCurrentPosition();

        NoiseEvent nearestEvent = hearingComponent.findAudibleEvents()
                .stream()
                .filter(event -> !isExcluded(event.id()))
                .min((first, second) -> Float.compare(
                        distanceSquared(currentPosition, first.origin()),
                        distanceSquared(currentPosition, second.origin())
                ))
                .orElse(null);

        if (nearestEvent == null) {
            return Optional.ofNullable(currentTarget);
        }

        if (currentTarget == null) {
            currentTarget = nearestEvent;
            return Optional.of(currentTarget);
        }

        if (nearestEvent.id() == currentTarget.id()) {
            return Optional.of(currentTarget);
        }

        float currentDistance = distanceSquared(
                currentPosition,
                currentTarget.origin()
        );

        float nearestDistance = distanceSquared(
                currentPosition,
                nearestEvent.origin()
        );

        if (nearestDistance < currentDistance) {
            currentTarget = nearestEvent;
        }

        return Optional.of(currentTarget);
    }

    private boolean isExcluded(long eventId) {
        return investigatedEventIds.contains(eventId)
                || unreachableEventIds.contains(eventId);
    }

    /**
     * Registra un evento como investigado.
     */
    public void markInvestigated(long eventId) {

        investigatedEventIds.add(eventId);

        if (currentTarget != null && currentTarget.id() == eventId) {
            currentTarget = null;
        }
    }

    /**
     * Comprueba si un evento ya fue investigado.
     */
    public boolean isInvestigated(long eventId) {
        return investigatedEventIds.contains(eventId);
    }

    /**
     * Alias compatible con las pruebas de comportamiento.
     */
    public boolean wasInvestigated(long eventId) {
        return isInvestigated(eventId);
    }

    public int getInvestigatedEventCount() {
        return investigatedEventIds.size();
    }

    /**
     * Registra un evento como inaccesible.
     *
     * No lo añade al historial de sonidos investigados.
     */
    public void markUnreachable(long eventId) {

        unreachableEventIds.add(eventId);

        if (currentTarget != null && currentTarget.id() == eventId) {
            currentTarget = null;
        }
    }

    /**
     * Comprueba si un evento fue descartado por inaccesibilidad.
     */
    public boolean isUnreachable(long eventId) {
        return unreachableEventIds.contains(eventId);
    }

    public int getUnreachableEventCount() {
        return unreachableEventIds.size();
    }

    public Optional<NoiseEvent> getCurrentTarget() {
        return Optional.ofNullable(currentTarget);
    }

    public boolean hasTarget() {
        return currentTarget != null;
    }

    /**
     * Limpia el objetivo actual sin borrar los historiales.
     */
    public void clearTarget() {
        currentTarget = null;
    }

    private Vector3f getCurrentPosition() {

        Vector3f position = Objects.requireNonNull(
                positionSupplier.get(),
                "La posición actual no puede ser null."
        );

        if (!Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {

            throw new IllegalArgumentException(
                    "La posición debe contener coordenadas finitas."
            );
        }

        return position.clone();
    }

    private static float distanceSquared(
            Vector3f first,
            Vector3f second
    ) {
        float dx = first.x - second.x;
        float dy = first.y - second.y;
        float dz = first.z - second.z;

        return dx * dx + dy * dy + dz * dz;
    }
}
