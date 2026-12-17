
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.entity.creatures.susurrante.SusurranteMovementConfig;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Controla el desplazamiento de una criatura siguiendo
 * las rutas calculadas por GridPathfinder.
 *
 * No implementa percepción, selección de objetivos ni persecución.
 */
public final class SusurranteMovementController {

    private static final float DISTANCE_EPSILON = 0.000001f;

    public enum MovementStatus {
        IDLE,
        MOVING,
        ARRIVED,
        NO_PATH,
        BLOCKED
    }

    private final GridPathfinder pathfinder;
    private final GameMap map;
    private final CollisionWorld collisionWorld;

    private final Supplier<Vector3f> positionSupplier;
    private final Consumer<Vector3f> positionConsumer;

    private final SusurranteMovementConfig config;

    private final List<Vector3f> waypoints = new ArrayList<>();

    private Vector3f destination;
    private int currentWaypointIndex;

    private MovementStatus status = MovementStatus.IDLE;

    public SusurranteMovementController(
            GridPathfinder pathfinder,
            GameMap map,
            CollisionWorld collisionWorld,
            Supplier<Vector3f> positionSupplier,
            Consumer<Vector3f> positionConsumer,
            SusurranteMovementConfig config
    ) {
        this.pathfinder = Objects.requireNonNull(
                pathfinder,
                "GridPathfinder cannot be null"
        );

        this.map = Objects.requireNonNull(
                map,
                "GameMap cannot be null"
        );

        this.collisionWorld = Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null"
        );

        this.positionSupplier = Objects.requireNonNull(
                positionSupplier,
                "Position supplier cannot be null"
        );

        this.positionConsumer = Objects.requireNonNull(
                positionConsumer,
                "Position consumer cannot be null"
        );

        this.config = Objects.requireNonNull(
                config,
                "Movement config cannot be null"
        );
    }

    /**
     * Establece un destino y calcula una nueva ruta.
     */
    public MovementStatus setDestination(Vector3f newDestination) {
        validatePosition(newDestination);

        destination = newDestination.clone();

        return calculatePath();
    }

    /**
     * Recalcula la ruta hacia el destino actual.
     *
     * Es útil si un obstáculo dinámico cambia de posición.
     */
    public MovementStatus replan() {
        if (destination == null) {
            clearDestination();
            return status;
        }

        return calculatePath();
    }

    private MovementStatus calculatePath() {
        waypoints.clear();
        currentWaypointIndex = 0;

        Vector3f currentPosition = getCurrentPosition();

        if (!GridOccupancy.canOccupy(
                map,
                collisionWorld,
                currentPosition.x,
                currentPosition.z,
                config.collisionRadius()
        )) {
            status = MovementStatus.BLOCKED;
            return status;
        }

        Optional<List<Vector3f>> result = pathfinder.findPath(
                currentPosition,
                destination,
                config.collisionRadius()
        );

        if (result.isEmpty()) {
            status = MovementStatus.NO_PATH;
            return status;
        }

        for (Vector3f waypoint : result.orElseThrow()) {
            waypoints.add(waypoint.clone());
        }

        status = waypoints.isEmpty()
                ? MovementStatus.ARRIVED
                : MovementStatus.MOVING;

        return status;
    }

    /**
     * Avanza hacia los puntos de la ruta utilizando el tiempo recibido.
     *
     * La posición se comprueba en pequeños pasos para evitar
     * atravesar paredes y objetos sólidos.
     */
    public MovementStatus update(float tpf) {

        if (!Float.isFinite(tpf) || tpf < 0f) {
            throw new IllegalArgumentException(
                    "El tiempo de actualización debe ser finito y no negativo."
            );
        }

        if (status != MovementStatus.MOVING || tpf == 0f) {
            return status;
        }

        float remainingDistance = config.speed() * tpf;

        while (remainingDistance > DISTANCE_EPSILON
                && currentWaypointIndex < waypoints.size()) {

            Vector3f currentPosition = getCurrentPosition();

            Vector3f waypoint =
                    waypoints.get(currentWaypointIndex);

            float dx = waypoint.x - currentPosition.x;
            float dz = waypoint.z - currentPosition.z;

            float distance = (float) Math.sqrt(
                    dx * dx + dz * dz
            );

            if (distance <= config.arrivalTolerance()) {
                if (!moveTo(waypoint, currentPosition.y)) {
                    return status;
                }

                currentWaypointIndex++;
                continue;
            }

            float travelDistance = Math.min(
                    remainingDistance,
                    distance
            );

            int steps = Math.max(
                    1,
                    (int) Math.ceil(
                            travelDistance / config.maxStepDistance()
                    )
            );

            float stepDistance = travelDistance / steps;

            float directionX = dx / distance;
            float directionZ = dz / distance;

            Vector3f stepPosition = currentPosition.clone();

            for (int i = 0; i < steps; i++) {

                stepPosition.x += directionX * stepDistance;
                stepPosition.z += directionZ * stepDistance;

                if (!moveTo(stepPosition, currentPosition.y)) {
                    return status;
                }
            }

            remainingDistance -= travelDistance;

            if (travelDistance >= distance - DISTANCE_EPSILON) {

                Vector3f exactWaypoint = new Vector3f(
                        waypoint.x,
                        currentPosition.y,
                        waypoint.z
                );

                if (!moveTo(exactWaypoint, currentPosition.y)) {
                    return status;
                }

                currentWaypointIndex++;
            } else {
                break;
            }
        }

        if (currentWaypointIndex >= waypoints.size()) {
            status = MovementStatus.ARRIVED;
        }

        return status;
    }

    private boolean moveTo(Vector3f position, float y) {

        Vector3f candidate = new Vector3f(
                position.x,
                y,
                position.z
        );

        if (!GridOccupancy.canOccupy(
                map,
                collisionWorld,
                candidate.x,
                candidate.z,
                config.collisionRadius()
        )) {
            status = MovementStatus.BLOCKED;
            waypoints.clear();
            currentWaypointIndex = 0;
            return false;
        }

        positionConsumer.accept(candidate.clone());

        return true;
    }

    /**
     * Cancela el desplazamiento y elimina el destino.
     */
    public void clearDestination() {
        destination = null;
        waypoints.clear();
        currentWaypointIndex = 0;
        status = MovementStatus.IDLE;
    }

    public MovementStatus getStatus() {
        return status;
    }

    public Optional<Vector3f> getDestination() {
        return destination == null
                ? Optional.empty()
                : Optional.of(destination.clone());
    }

    public List<Vector3f> getRemainingWaypoints() {
        List<Vector3f> result = new ArrayList<>();

        for (int i = currentWaypointIndex; i < waypoints.size(); i++) {
            result.add(waypoints.get(i).clone());
        }

        return List.copyOf(result);
    }

    public boolean isMoving() {
        return status == MovementStatus.MOVING;
    }

    private Vector3f getCurrentPosition() {
        Vector3f position = Objects.requireNonNull(
                positionSupplier.get(),
                "La posición actual no puede ser null."
        );

        validatePosition(position);

        return position.clone();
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
