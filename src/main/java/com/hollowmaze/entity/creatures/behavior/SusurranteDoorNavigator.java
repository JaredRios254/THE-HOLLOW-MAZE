
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.hollowmaze.world.door.DoorState;
import com.hollowmaze.world.door.DoorSystem;
import com.jme3.math.Vector3f;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Identifica las puertas que bloquean la ruta de El Susurrante
 * y solicita su apertura mediante DoorSystem.
 *
 * No modifica directamente CollisionWorld.
 */
public final class SusurranteDoorNavigator {

    private final DoorRouteProbe routeProbe;
    private final DoorSystem doorSystem;
    private final Supplier<Vector3f> positionSupplier;
    private final float collisionRadius;

    public SusurranteDoorNavigator(
            GameMap map,
            CollisionWorld collisionWorld,
            DoorSystem doorSystem,
            Supplier<Vector3f> positionSupplier,
            float collisionRadius
    ) {
        this.routeProbe = new DoorRouteProbe(
                Objects.requireNonNull(map, "GameMap cannot be null"),
                Objects.requireNonNull(
                        collisionWorld,
                        "CollisionWorld cannot be null"
                )
        );

        this.doorSystem = Objects.requireNonNull(
                doorSystem,
                "DoorSystem cannot be null"
        );

        this.positionSupplier = Objects.requireNonNull(
                positionSupplier,
                "Position supplier cannot be null"
        );

        if (!Float.isFinite(collisionRadius) || collisionRadius <= 0f) {
            throw new IllegalArgumentException(
                    "El radio de colisión debe ser positivo y finito."
            );
        }

        this.collisionRadius = collisionRadius;
    }

    /**
     * Busca la puerta que impide llegar al destino y solicita abrirla.
     *
     * Solo considera puertas registradas, cerradas o en transición,
     * cuya colisión siga presente en CollisionWorld.
     *
     * @return el ID de la puerta si la solicitud fue aceptada.
     */
    public Optional<String> requestOpenBlockingDoor(
            Vector3f targetPosition
    ) {
        validatePosition(targetPosition);

        List<String> candidates =
                doorSystem.getOpenableDoorCollisionIds();

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        Vector3f currentPosition = Objects.requireNonNull(
                positionSupplier.get(),
                "La posición actual no puede ser null."
        );

        validatePosition(currentPosition);

        Optional<String> blockingDoor = routeProbe.findBlockingDoor(
                currentPosition,
                targetPosition,
                collisionRadius,
                candidates
        );

        if (blockingDoor.isEmpty()) {
            return Optional.empty();
        }

        String doorId = blockingDoor.orElseThrow();

        return doorSystem.requestOpen(doorId)
                ? Optional.of(doorId)
                : Optional.empty();
    }

    /**
     * Solicita reabrir una puerta concreta.
     *
     * Se utiliza si una puerta comienza a cerrarse mientras
     * El Susurrante todavía espera para atravesarla.
     */
    public boolean requestOpen(String doorId) {
        return doorSystem.requestOpen(doorId);
    }

    public Optional<DoorState> getDoorState(String doorId) {
        return doorSystem.getState(doorId);
    }

    public boolean isDoorOpen(String doorId) {
        return doorSystem.isOpen(doorId);
    }

    private static void validatePosition(Vector3f position) {
        Objects.requireNonNull(
                position,
                "La posición no puede ser null."
        );

        if (!Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {
            throw new IllegalArgumentException(
                    "La posición debe contener coordenadas finitas."
            );
        }
    }
}
