
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.entity.creatures.susurrante.SusurranteBehaviorConfig;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.world.door.DoorState;

import java.util.Objects;
import java.util.Optional;

/**
 * Coordina la escucha, selección, desplazamiento e investigación
 * acústica de El Susurrante.
 *
 * La navegación mediante puertas es opcional y no altera
 * el comportamiento acústico existente.
 */
public final class SusurranteBehaviorController {

    public enum BehaviorState {
        LISTENING,
        MOVING_TO_SOUND,
        INVESTIGATING
    }

    private static final float RETRY_INTERVAL_SECONDS = 0.5f;
    private static final int MAX_REPLAN_ATTEMPTS = 3;

    private final NoiseTargetSelector targetSelector;
    private final SusurranteMovementController movementController;
    private final SusurranteBehaviorConfig config;
    private final SusurranteDoorNavigator doorNavigator;

    private BehaviorState state = BehaviorState.LISTENING;

    private NoiseEvent currentTarget;

    private float investigationRemainingSeconds;

    private boolean recoveringRoute;
    private float retryRemainingSeconds;
    private int replanAttempts;

    private String waitingForDoorId;

    /**
     * Constructor original conservado por compatibilidad.
     */
    public SusurranteBehaviorController(
            NoiseTargetSelector targetSelector,
            SusurranteMovementController movementController,
            SusurranteBehaviorConfig config
    ) {
        this(
                targetSelector,
                movementController,
                config,
                null
        );
    }

    /**
     * Constructor con navegación opcional mediante puertas.
     */
    public SusurranteBehaviorController(
            NoiseTargetSelector targetSelector,
            SusurranteMovementController movementController,
            SusurranteBehaviorConfig config,
            SusurranteDoorNavigator doorNavigator
    ) {
        this.targetSelector = Objects.requireNonNull(
                targetSelector,
                "NoiseTargetSelector cannot be null"
        );

        this.movementController = Objects.requireNonNull(
                movementController,
                "MovementController cannot be null"
        );

        this.config = Objects.requireNonNull(
                config,
                "Behavior config cannot be null"
        );

        this.doorNavigator = doorNavigator;
    }

    /**
     * Actualiza el ciclo completo de investigación.
     */
    public Optional<NoiseEvent> update(float tpf) {

        if (!Float.isFinite(tpf) || tpf < 0f) {
            throw new IllegalArgumentException(
                    "El tiempo de actualización debe ser finito y no negativo."
            );
        }

        Optional<NoiseEvent> selectedTarget = targetSelector.update();

        if (hasDifferentTarget(selectedTarget)) {
            beginMovement(selectedTarget.orElseThrow());
        }

        switch (state) {
            case LISTENING -> {
                // La selección acústica se actualiza al principio del ciclo.
            }

            case MOVING_TO_SOUND -> updateMovement(tpf);

            case INVESTIGATING -> updateInvestigation(tpf);
        }

        return Optional.ofNullable(currentTarget);
    }

    private boolean hasDifferentTarget(
            Optional<NoiseEvent> selectedTarget
    ) {
        if (selectedTarget.isEmpty()) {
            return false;
        }

        NoiseEvent selected = selectedTarget.orElseThrow();

        return currentTarget == null
                || selected.id() != currentTarget.id();
    }

    private void beginMovement(NoiseEvent target) {

        currentTarget = target;
        investigationRemainingSeconds = 0f;

        resetRouteRecovery();

        SusurranteMovementController.MovementStatus movementStatus =
                movementController.setDestination(target.origin());

        handleMovementStatus(movementStatus);
    }

    private void updateMovement(float tpf) {

        if (waitingForDoorId != null) {
            updateDoorWaiting();
            return;
        }

        if (recoveringRoute) {
            updateRouteRecovery(tpf);
            return;
        }

        SusurranteMovementController.MovementStatus movementStatus =
                movementController.update(tpf);

        handleMovementStatus(movementStatus);
    }

    private void handleMovementStatus(
            SusurranteMovementController.MovementStatus movementStatus
    ) {
        switch (movementStatus) {

            case MOVING -> {
                recoveringRoute = false;
                retryRemainingSeconds = 0f;
                state = BehaviorState.MOVING_TO_SOUND;
            }

            case ARRIVED -> {
                resetRouteRecovery();
                beginInvestigation();
            }

            case NO_PATH, BLOCKED -> beginRouteRecovery();

            case IDLE -> {
                if (currentTarget != null) {
                    abandonUnreachableTarget();
                } else {
                    state = BehaviorState.LISTENING;
                }
            }
        }
    }

    /**
     * Intenta abrir la puerta responsable antes de iniciar
     * la recuperación convencional de rutas.
     *
     * Si no existe una puerta que pueda resolver el bloqueo,
     * respeta el límite máximo de reintentos.
     */
    private void beginRouteRecovery() {

        if (tryOpenBlockingDoor()) {
            recoveringRoute = false;
            retryRemainingSeconds = 0f;
            state = BehaviorState.MOVING_TO_SOUND;
            return;
        }

        waitingForDoorId = null;

        // El límite se comprueba inmediatamente después de que
        // una replanificación haya vuelto a fallar.
        if (replanAttempts >= MAX_REPLAN_ATTEMPTS) {
            abandonUnreachableTarget();
            return;
        }

        recoveringRoute = true;
        retryRemainingSeconds = RETRY_INTERVAL_SECONDS;
        state = BehaviorState.MOVING_TO_SOUND;
    }

    private boolean tryOpenBlockingDoor() {

        if (doorNavigator == null || currentTarget == null) {
            return false;
        }

        Optional<String> requestedDoor =
                doorNavigator.requestOpenBlockingDoor(
                        currentTarget.origin()
                );

        if (requestedDoor.isEmpty()) {
            return false;
        }

        waitingForDoorId = requestedDoor.orElseThrow();
        return true;
    }

    /**
     * Espera a que la puerta sea completamente transitable.
     * OPENING nunca se considera un estado válido para cruzar.
     */
    private void updateDoorWaiting() {

        Optional<DoorState> stateOptional =
                doorNavigator.getDoorState(waitingForDoorId);

        if (stateOptional.isEmpty()) {
            waitingForDoorId = null;
            beginRouteRecovery();
            return;
        }

        DoorState doorState = stateOptional.orElseThrow();

        if (doorState == DoorState.OPEN) {

            waitingForDoorId = null;

            SusurranteMovementController.MovementStatus movementStatus =
                    movementController.replan();

            handleMovementStatus(movementStatus);
            return;
        }

        if (doorState == DoorState.OPENING) {
            return;
        }

        if (doorState == DoorState.CLOSING) {
            if (doorNavigator.requestOpen(waitingForDoorId)) {
                return;
            }
        }

        waitingForDoorId = null;
        beginRouteRecovery();
    }

    /**
     * Espera el intervalo configurado y vuelve a calcular la ruta.
     */
    private void updateRouteRecovery(float tpf) {

        retryRemainingSeconds = Math.max(
                0f,
                retryRemainingSeconds - tpf
        );

        if (retryRemainingSeconds > 0f) {
            return;
        }

        if (replanAttempts >= MAX_REPLAN_ATTEMPTS) {
            abandonUnreachableTarget();
            return;
        }

        replanAttempts++;

        movementController.replan();

        handleReplanStatus(movementController.getStatus());
    }

    private void handleReplanStatus(
            SusurranteMovementController.MovementStatus movementStatus
    ) {
        switch (movementStatus) {

            case MOVING -> {
                recoveringRoute = false;
                retryRemainingSeconds = 0f;
                state = BehaviorState.MOVING_TO_SOUND;
            }

            case ARRIVED -> {
                resetRouteRecovery();
                beginInvestigation();
            }

            case BLOCKED, NO_PATH -> beginRouteRecovery();

            case IDLE -> abandonUnreachableTarget();
        }
    }

    private void beginInvestigation() {

        resetRouteRecovery();

        state = BehaviorState.INVESTIGATING;

        investigationRemainingSeconds =
                config.investigationDurationSeconds();
    }

    private void updateInvestigation(float tpf) {

        investigationRemainingSeconds = Math.max(
                0f,
                investigationRemainingSeconds - tpf
        );

        if (investigationRemainingSeconds <= 0f) {
            finishCurrentInvestigation();
        }
    }

    private void finishCurrentInvestigation() {

        if (currentTarget != null) {
            targetSelector.markInvestigated(currentTarget.id());
        }

        movementController.clearDestination();

        currentTarget = null;
        investigationRemainingSeconds = 0f;

        resetRouteRecovery();

        state = BehaviorState.LISTENING;
    }

    private void abandonUnreachableTarget() {

        if (currentTarget != null) {
            targetSelector.markUnreachable(currentTarget.id());
        }

        movementController.clearDestination();

        currentTarget = null;
        investigationRemainingSeconds = 0f;

        resetRouteRecovery();

        state = BehaviorState.LISTENING;
    }

    private void resetRouteRecovery() {

        recoveringRoute = false;
        retryRemainingSeconds = 0f;
        replanAttempts = 0;
        waitingForDoorId = null;
    }

    /**
     * Reinicia el comportamiento sin borrar el historial
     * de sonidos investigados ni inaccesibles.
     */
    public void reset() {

        movementController.clearDestination();
        targetSelector.clearTarget();

        currentTarget = null;
        investigationRemainingSeconds = 0f;

        resetRouteRecovery();

        state = BehaviorState.LISTENING;
    }

    public BehaviorState getState() {
        return state;
    }

    public float getInvestigationRemainingSeconds() {
        return investigationRemainingSeconds;
    }

    public Optional<NoiseEvent> getCurrentTarget() {
        return Optional.ofNullable(currentTarget);
    }

    public long getCurrentTargetId() {
        return currentTarget == null
                ? -1L
                : currentTarget.id();
    }

    public boolean isRecoveringRoute() {
        return recoveringRoute;
    }

    public int getReplanAttempts() {
        return replanAttempts;
    }

    public float getRetryRemainingSeconds() {
        return retryRemainingSeconds;
    }

    public Optional<String> getWaitingForDoorId() {
        return Optional.ofNullable(waitingForDoorId);
    }
}
