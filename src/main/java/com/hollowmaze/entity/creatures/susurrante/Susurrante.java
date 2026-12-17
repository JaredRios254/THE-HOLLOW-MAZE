
package com.hollowmaze.entity.creatures.susurrante;

import com.hollowmaze.entity.creatures.behavior.GridPathfinder;
import com.hollowmaze.entity.creatures.behavior.NoiseTargetSelector;
import com.hollowmaze.entity.creatures.behavior.SusurranteBehaviorController;
import com.hollowmaze.entity.creatures.behavior.SusurranteDoorNavigator;
import com.hollowmaze.entity.creatures.behavior.SusurranteMovementController;
import com.hollowmaze.entity.creatures.susurrante.model.SusurranteAppearance;
import com.hollowmaze.entity.creatures.susurrante.model.SusurranteModel;
import com.hollowmaze.systems.noise.HearingComponent;
import com.hollowmaze.systems.noise.HearingProfile;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventRegistry;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.hollowmaze.world.door.DoorSystem;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;

import java.util.Objects;
import java.util.Optional;

/**
 * Entidad principal de El Susurrante.
 *
 * Administra su representación visual, percepción auditiva,
 * selección de objetivos, desplazamiento e investigación.
 *
 * También integra la navegación de puertas para permitir que
 * la criatura abra puertas registradas en el DoorSystem.
 */
public final class Susurrante {

    private final Node rootNode;
    private final SusurranteModel model;

    private final HearingComponent hearingComponent;
    private final NoiseTargetSelector noiseTargetSelector;

    private SusurranteMovementController movementController;
    private SusurranteBehaviorController behaviorController;

    private DoorSystem doorSystem;
    private SusurranteDoorNavigator doorNavigator;

    public Susurrante(
            AssetManager assetManager,
            NoiseEventRegistry noiseEventRegistry,
            HearingProfile hearingProfile,
            Vector3f initialPosition
    ) {

        Objects.requireNonNull(
                assetManager,
                "AssetManager cannot be null"
        );

        Objects.requireNonNull(
                noiseEventRegistry,
                "NoiseEventRegistry cannot be null"
        );

        Objects.requireNonNull(
                hearingProfile,
                "HearingProfile cannot be null"
        );

        validatePosition(initialPosition);

        rootNode = new Node("Susurrante");
        rootNode.setLocalTranslation(initialPosition.clone());

        model = new SusurranteModel(assetManager);
        rootNode.attachChild(model.getRootNode());

        java.util.function.Supplier<Vector3f> positionSupplier =
                () -> rootNode.getWorldTranslation().clone();

        hearingComponent = new HearingComponent(
                noiseEventRegistry,
                hearingProfile,
                positionSupplier
        );

        noiseTargetSelector = new NoiseTargetSelector(
                hearingComponent,
                positionSupplier
        );
    }

    /**
     * Configura navegación, puertas y comportamiento.
     *
     * El DoorSystem se crea para el mundo de colisiones recibido.
     * Las puertas deben registrarse en este sistema después de
     * configurar el movimiento.
     */
    public void configureMovement(
            GameMap map,
            CollisionWorld collisionWorld,
            SusurranteMovementConfig config
    ) {

        Objects.requireNonNull(map, "GameMap cannot be null");
        Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null"
        );
        Objects.requireNonNull(config, "Movement config cannot be null");

        if (movementController != null) {
            throw new IllegalStateException(
                    "El movimiento de El Susurrante ya está configurado."
            );
        }

        GridPathfinder pathfinder = new GridPathfinder(
                map,
                collisionWorld
        );

        movementController = new SusurranteMovementController(
                pathfinder,
                map,
                collisionWorld,
                () -> rootNode.getLocalTranslation().clone(),
                position -> rootNode.setLocalTranslation(position.clone()),
                config
        );

        doorSystem = new DoorSystem(collisionWorld);

        doorNavigator = new SusurranteDoorNavigator(
                map,
                collisionWorld,
                doorSystem,
                () -> rootNode.getWorldTranslation().clone(),
                config.collisionRadius()
        );

        behaviorController = new SusurranteBehaviorController(
                noiseTargetSelector,
                movementController,
                SusurranteBehaviorConfig.developmentConfig(),
                doorNavigator
        );
    }

    /**
     * Actualiza únicamente la percepción y selección acústica.
     */
    public Optional<NoiseEvent> updatePerception() {
        return noiseTargetSelector.update();
    }

    /**
     * Actualiza el sistema de puertas y el comportamiento.
     */
    public Optional<NoiseEvent> updateBehavior(float tpf) {

        requireBehaviorController();

        doorSystem.update(tpf);

        return behaviorController.update(tpf);
    }

    public SusurranteBehaviorController.BehaviorState
    getBehaviorState() {

        if (behaviorController == null) {
            return SusurranteBehaviorController.BehaviorState.LISTENING;
        }

        return behaviorController.getState();
    }

    public float getInvestigationRemainingSeconds() {

        if (behaviorController == null) {
            return 0f;
        }

        return behaviorController.getInvestigationRemainingSeconds();
    }

    public Optional<NoiseEvent> getCurrentTarget() {
        return noiseTargetSelector.getCurrentTarget();
    }

    public boolean hasTarget() {
        return noiseTargetSelector.hasTarget();
    }

    public void clearTarget() {

        if (behaviorController != null) {
            behaviorController.reset();
        } else {
            noiseTargetSelector.clearTarget();
        }
    }

    public SusurranteMovementController.MovementStatus
    setMovementDestination(Vector3f destination) {

        requireMovementController();

        return movementController.setDestination(destination);
    }

    public SusurranteMovementController.MovementStatus
    updateMovement(float tpf) {

        requireMovementController();

        return movementController.update(tpf);
    }

    public SusurranteMovementController.MovementStatus
    replanMovement() {

        requireMovementController();

        return movementController.replan();
    }

    public void clearMovementDestination() {

        if (movementController != null) {
            movementController.clearDestination();
        }
    }

    public SusurranteMovementController.MovementStatus
    getMovementStatus() {

        if (movementController == null) {
            return SusurranteMovementController.MovementStatus.IDLE;
        }

        return movementController.getStatus();
    }

    public void setLocalPosition(Vector3f position) {

        validatePosition(position);
        rootNode.setLocalTranslation(position.clone());
    }

    public Vector3f getWorldPosition() {
        return rootNode.getWorldTranslation().clone();
    }

    public void setAppearance(SusurranteAppearance appearance) {
        model.setAppearance(appearance);
    }

    public SusurranteAppearance getAppearance() {
        return model.getCurrentAppearance();
    }

    public HearingComponent getHearingComponent() {
        return hearingComponent;
    }

    public NoiseTargetSelector getNoiseTargetSelector() {
        return noiseTargetSelector;
    }

    public SusurranteModel getModel() {
        return model;
    }

    public Node getRootNode() {
        return rootNode;
    }

    /**
     * Permite registrar y administrar las puertas del mundo
     * asociadas al sistema de colisiones de esta criatura.
     */
    public Optional<DoorSystem> getDoorSystem() {
        return Optional.ofNullable(doorSystem);
    }

    public Optional<SusurranteDoorNavigator> getDoorNavigator() {
        return Optional.ofNullable(doorNavigator);
    }

    public void detach() {

        clearTarget();
        clearMovementDestination();

        rootNode.removeFromParent();
    }

    private void requireMovementController() {

        if (movementController == null) {
            throw new IllegalStateException(
                    "El movimiento de El Susurrante no está configurado."
            );
        }
    }

    private void requireBehaviorController() {

        if (behaviorController == null) {
            throw new IllegalStateException(
                    "El comportamiento de El Susurrante no está configurado."
            );
        }
    }

    private static void validatePosition(Vector3f position) {

        Objects.requireNonNull(
                position,
                "Initial position cannot be null"
        );

        if (!Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {

            throw new IllegalArgumentException(
                    "Entity position must contain finite coordinates"
            );
        }
    }
}
