
package com.hollowmaze.world;

import com.hollowmaze.core.GameContext;
import com.hollowmaze.entity.creatures.susurrante.Susurrante;
import com.hollowmaze.entity.creatures.susurrante.SusurranteConfig;
import com.hollowmaze.entity.creatures.susurrante.SusurranteMovementConfig;
import com.hollowmaze.entity.creatures.susurrante.model.SusurranteAppearance;
import com.hollowmaze.entity.creatures.susurrante.model.SusurranteModel;
import com.hollowmaze.entity.player.PlayerCameraControl;
import com.hollowmaze.entity.player.PlayerCharacter;
import com.hollowmaze.entity.player.PlayerMovementControl;
import com.hollowmaze.input.CursorModeController;
import com.hollowmaze.input.MouseLookControl;
import com.hollowmaze.settings.PlayerMovementConfig;
import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.interaction.InteractionController;
import com.hollowmaze.systems.interaction.InteractionExecutor;
import com.hollowmaze.systems.interaction.InteractionNoiseProcessor;
import com.hollowmaze.systems.interaction.InteractionResult;
import com.hollowmaze.systems.interaction.InteractionSystem;
import com.hollowmaze.systems.interaction.InteractionTarget;
import com.hollowmaze.systems.noise.HearingProfile;
import com.hollowmaze.systems.noise.MovementSoundConfig;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.hollowmaze.systems.survival.stamina.StaminaSystem;
import com.hollowmaze.ui.hud.InteractionPrompt;
import com.hollowmaze.ui.hud.NoiseIndicator;
import com.hollowmaze.ui.hud.StaminaIndicator;
import com.hollowmaze.world.door.DoorConfig;
import com.hollowmaze.world.door.DoorController;
import com.hollowmaze.world.door.DoorSystem;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.FogFilter;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Estado responsable de la escena tridimensional provisional,
 * el jugador y las entidades visuales utilizadas durante el desarrollo.
 *
 * Incluye una puerta provisional que puede ser abierta por el jugador
 * mediante interacción o por El Susurrante cuando necesita atravesarla.
 */
public final class DevelopmentSceneState extends BaseAppState {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DevelopmentSceneState.class);

    private static final Vector3f SUSURRANTE_INITIAL_POSITION =
            new Vector3f(8.5f, 0f, 8.5f);

    private static final String DEVELOPMENT_DOOR_ID =
            "development.susurrante.door";

    private static final float DEVELOPMENT_DOOR_CENTER_X = 4.5f;
    private static final float DEVELOPMENT_DOOR_CENTER_Z = 5.5f;

    private static final float DEVELOPMENT_DOOR_HALF_WIDTH = 0.08f;
    private static final float DEVELOPMENT_DOOR_HALF_DEPTH = 0.42f;

    private final GameContext gameContext;

    private GameMap map;
    private Node scene;
    private CollisionWorld collisionWorld;

    private FilterPostProcessor atmosphereProcessor;
    private FogFilter atmosphereFog;

    private PlayerCharacter player;
    private PlayerCameraControl cameraControl;
    private PlayerMovementControl movementControl;

    private StaminaSystem staminaSystem;
    private NoiseSystem noiseSystem;
    private NoiseEventDispatcher noiseEventDispatcher;
    private InteractionNoiseProcessor interactionNoiseProcessor;

    private CursorModeController cursorModeController;
    private MouseLookControl mouseLookControl;

    private InteractionSystem interactionSystem;
    private InteractionExecutor interactionExecutor;
    private InteractionController interactionController;
    private InteractionPrompt interactionPrompt;

    private StaminaIndicator staminaIndicator;
    private NoiseIndicator noiseIndicator;

    private Node interactionTestObject;
    private DevelopmentTestInteractable developmentTestInteractable;

    private Susurrante susurrante;
    private long lastLoggedSusurranteTargetId = -1L;

    private DoorController developmentDoorController;
    private Node developmentDoorVisual;
    private DevelopmentDoorInteractable developmentDoorInteractable;

    public DevelopmentSceneState(GameContext gameContext) {

        if (gameContext == null) {
            throw new IllegalArgumentException(
                    "El contexto del juego no puede ser null."
            );
        }

        this.gameContext = gameContext;
    }

    @Override
    protected void initialize(Application app) {

        if (!(app instanceof SimpleApplication simpleApplication)) {
            throw new IllegalStateException(
                    "DevelopmentSceneState requiere SimpleApplication."
            );
        }

        map = DevelopmentScene.createDoorTestMap();

        collisionWorld = new CollisionWorld();

        scene = DevelopmentScene.create(
                gameContext.getAssetManager(),
                map
        );

        gameContext.getRootNode().attachChild(scene);

        initializeSusurrante();
        initializeDevelopmentDoor();

        player = new PlayerCharacter(
                new Vector3f(1.5f, 0f, 1.5f)
        );

        gameContext.getRootNode().attachChild(player.getNode());

        cameraControl = new PlayerCameraControl(
                gameContext.getCamera(),
                player
        );

        staminaSystem = new StaminaSystem();
        noiseSystem = new NoiseSystem();

        noiseEventDispatcher = gameContext.getNoiseEventDispatcher();

        interactionNoiseProcessor = new InteractionNoiseProcessor(
                noiseSystem,
                noiseEventDispatcher
        );

        movementControl = new PlayerMovementControl(
                player,
                cameraControl,
                gameContext.getGameInputHandler(),
                map,
                PlayerMovementConfig.defaultConfig(),
                collisionWorld,
                staminaSystem,
                noiseSystem,
                noiseEventDispatcher,
                MovementSoundConfig.defaultConfig()
        );

        mouseLookControl = new MouseLookControl(
                gameContext.getInputManager(),
                cameraControl
        );

        cursorModeController = new CursorModeController(
                gameContext.getAssetManager(),
                gameContext.getInputManager(),
                gameContext.getCamera(),
                simpleApplication.getGuiNode()
        );

        interactionPrompt = new InteractionPrompt(
                gameContext.getAssetManager(),
                gameContext.getCamera(),
                simpleApplication.getGuiNode()
        );

        staminaIndicator = new StaminaIndicator(
                gameContext.getAssetManager(),
                gameContext.getCamera(),
                simpleApplication.getGuiNode()
        );

        noiseIndicator = new NoiseIndicator(
                gameContext.getAssetManager()
        );

        noiseIndicator.setLocalTranslation(
                34f,
                88f,
                0f
        );

        simpleApplication.getGuiNode().attachChild(noiseIndicator);

        cameraControl.update();

        initializeAtmosphere();

        interactionSystem = new InteractionSystem(
                gameContext.getCamera(),
                gameContext.getRootNode()
        );

        /*
         * La puerta utiliza su propio objeto Interactable.
         *
         * InteractionSystem detecta las geometrías hijas de la puerta
         * y resuelve el objetivo subiendo hasta su Node registrado.
         */
        interactionSystem.registerTarget(
                developmentDoorVisual,
                developmentDoorInteractable
        );

        interactionExecutor = new InteractionExecutor(
                gameContext.getErrorHandler()
        );

        interactionController = new InteractionController(
                interactionSystem,
                interactionExecutor,
                gameContext.getGameInputHandler(),
                interactionNoiseProcessor
        );

        /*
         * El gabinete de desarrollo conserva su comportamiento original.
         */
        collisionWorld.registerBox(
                "development.test-cabinet",
                CollisionMode.SOLID,
                DevelopmentScene.TEST_OBJECT_CENTER_X,
                DevelopmentScene.TEST_OBJECT_CENTER_Z,
                DevelopmentScene.TEST_OBJECT_HALF_WIDTH,
                DevelopmentScene.TEST_OBJECT_HALF_DEPTH
        );

        interactionTestObject =
                DevelopmentScene.createInteractionTestObject(
                        gameContext.getAssetManager()
                );

        scene.attachChild(interactionTestObject);

        developmentTestInteractable =
                new DevelopmentTestInteractable();

        interactionSystem.registerTarget(
                interactionTestObject,
                developmentTestInteractable
        );

        LOGGER.info(
                "Objeto de prueba registrado: {}",
                developmentTestInteractable.getDisplayName()
        );

        LOGGER.info(
                "Puerta interactuable registrada: {}",
                developmentDoorInteractable.getDisplayName()
        );
    }

    /**
     * Crea e incorpora a El Susurrante con su perfil auditivo
     * y sistema de navegación.
     */
    private void initializeSusurrante() {

        HearingProfile hearingProfile =
                SusurranteConfig.developmentConfig().hearingProfile();

        susurrante = new Susurrante(
                gameContext.getAssetManager(),
                gameContext.getNoiseEventRegistry(),
                hearingProfile,
                SUSURRANTE_INITIAL_POSITION
        );

        susurrante.configureMovement(
                map,
                collisionWorld,
                SusurranteMovementConfig.developmentConfig()
        );

        scene.attachChild(
                susurrante.getRootNode()
        );

        LOGGER.info(
                "El Susurrante inicializado: apariencia={}, posición={}, perfil auditivo={}",
                susurrante.getAppearance(),
                susurrante.getWorldPosition(),
                hearingProfile
        );
    }

    /**
     * Registra la puerta en el DoorSystem de El Susurrante,
     * crea su geometría y prepara su implementación Interactable.
     */
    private void initializeDevelopmentDoor() {

        DoorSystem doorSystem = susurrante.getDoorSystem()
                .orElseThrow(() -> new IllegalStateException(
                        "El DoorSystem de El Susurrante no está configurado."
                ));

        DoorController controller = new DoorController(
                DoorConfig.developmentConfig(DEVELOPMENT_DOOR_ID)
        );

        CollisionBox doorCollision = new CollisionBox(
                DEVELOPMENT_DOOR_ID,
                CollisionMode.SOLID,
                DEVELOPMENT_DOOR_CENTER_X,
                DEVELOPMENT_DOOR_CENTER_Z,
                DEVELOPMENT_DOOR_HALF_WIDTH,
                DEVELOPMENT_DOOR_HALF_DEPTH
        );

        doorSystem.register(
                controller,
                doorCollision
        );

        developmentDoorController = controller;

        developmentDoorVisual =
                DevelopmentScene.createDevelopmentDoor(
                        gameContext.getAssetManager()
                );

        developmentDoorVisual.setLocalTranslation(
                DEVELOPMENT_DOOR_CENTER_X,
                0f,
                DEVELOPMENT_DOOR_CENTER_Z
                        - DEVELOPMENT_DOOR_HALF_DEPTH
        );

        scene.attachChild(developmentDoorVisual);

        developmentDoorInteractable =
                new DevelopmentDoorInteractable(
                        doorSystem,
                        DEVELOPMENT_DOOR_ID
                );

        updateDevelopmentDoorVisual();
    }

    /**
     * Sincroniza la representación visual con el progreso de apertura.
     *
     * La colisión se administra exclusivamente mediante DoorSystem.
     */
    private void updateDevelopmentDoorVisual() {

        if (developmentDoorController == null
                || developmentDoorVisual == null) {
            return;
        }

        float progress =
                developmentDoorController.getOpenProgress();

        progress = Math.max(
                0f,
                Math.min(1f, progress)
        );

        Quaternion rotation = new Quaternion();

        rotation.fromAngleAxis(
                progress * FastMath.HALF_PI,
                Vector3f.UNIT_Y
        );

        developmentDoorVisual.setLocalRotation(rotation);
    }

    private void initializeAtmosphere() {

        atmosphereProcessor = new FilterPostProcessor(
                gameContext.getAssetManager()
        );

        atmosphereFog = new FogFilter(
                new ColorRGBA(0.035f, 0.045f, 0.060f, 1f),
                0.18f,
                5.5f
        );

        atmosphereProcessor.addFilter(atmosphereFog);

        gameContext.getViewPort().addProcessor(
                atmosphereProcessor
        );
    }

    @Override
    public void update(float tpf) {

        gameContext.updateNoiseEvents(tpf);

        if (movementControl != null) {
            movementControl.update(tpf);
        }

        if (interactionController != null) {
            interactionController.update(isFirstPersonMode())
                    .ifPresent(this::logInteractionResult);
        }

        updateSusurrantePerception(tpf);
        updateInteractionPrompt(tpf);

        if (staminaIndicator != null && staminaSystem != null) {
            staminaIndicator.update(
                    staminaSystem,
                    tpf,
                    isFirstPersonMode()
            );
        }

        if (noiseIndicator != null && noiseSystem != null) {

            noiseIndicator.setNoiseLevel(
                    noiseSystem.getLevel()
            );

            noiseIndicator.setCullHint(
                    isFirstPersonMode()
                            ? Spatial.CullHint.Inherit
                            : Spatial.CullHint.Always
            );
        }

        if (cursorModeController != null) {
            cursorModeController.update();
        }

        gameContext.discardPendingNoiseEvents();
    }

    /**
     * Actualiza percepción acústica, comportamiento y puerta.
     *
     * El Susurrante conserva la facultad de abrir puertas cuando
     * necesita atravesarlas durante una investigación.
     */
    private void updateSusurrantePerception(float tpf) {

        if (susurrante == null) {
            return;
        }

        Optional<NoiseEvent> target =
                susurrante.updateBehavior(tpf);

        updateDevelopmentDoorVisual();

        if (target.isPresent()) {

            NoiseEvent event = target.orElseThrow();

            if (event.id() != lastLoggedSusurranteTargetId) {

                lastLoggedSusurranteTargetId = event.id();

                LOGGER.info(
                        "[Susurrante] Investigando sonido: tipo={}, intensidad={}, origen={}, estado={}",
                        event.type(),
                        event.intensity(),
                        event.origin(),
                        susurrante.getBehaviorState()
                );
            }
        }
    }

    private void logInteractionResult(InteractionResult result) {

        if (result.successful()) {
            LOGGER.info(
                    "Interacción completada: {}",
                    result.message()
            );
        } else {
            LOGGER.warn(
                    "Interacción no completada: {}",
                    result.message()
            );
        }
    }

    private void updateInteractionPrompt(float tpf) {

        if (interactionPrompt == null) {
            return;
        }

        InteractionTarget target = interactionSystem == null
                ? null
                : interactionSystem.getCurrentTarget().orElse(null);

        Optional<InteractionAction> action =
                interactionExecutor == null
                        ? Optional.empty()
                        : interactionExecutor.getActionFor(target);

        interactionPrompt.setAction(
                action.orElse(null),
                isFirstPersonMode()
        );

        interactionPrompt.update(tpf);
    }

    @Override
    protected void onEnable() {

        if (scene != null) {
            scene.setCullHint(Spatial.CullHint.Inherit);
        }

        if (player != null) {
            player.getNode().setCullHint(
                    Spatial.CullHint.Inherit
            );
        }

        setFirstPersonMode(true);
    }

    @Override
    protected void onDisable() {

        if (scene != null) {
            scene.setCullHint(Spatial.CullHint.Always);
        }

        if (player != null) {
            player.getNode().setCullHint(
                    Spatial.CullHint.Always
            );
        }

        setFirstPersonMode(false);
    }

    @Override
    protected void cleanup(Application app) {

        if (interactionController != null) {
            interactionController.reset();
        }

        if (atmosphereProcessor != null) {
            gameContext.getViewPort().removeProcessor(
                    atmosphereProcessor
            );
        }

        if (interactionSystem != null) {
            interactionSystem.clearTargets();
        }

        /*
         * El DoorSystem retira las colisiones que administra.
         */
        if (susurrante != null) {

            susurrante.getDoorSystem().ifPresent(
                    DoorSystem::clear
            );

            susurrante.detach();
        }

        if (collisionWorld != null) {
            collisionWorld.clear();
        }

        if (interactionTestObject != null) {
            interactionTestObject.removeFromParent();
        }

        if (developmentDoorVisual != null) {
            developmentDoorVisual.removeFromParent();
        }

        if (interactionPrompt != null) {
            interactionPrompt.destroy();
        }

        if (staminaIndicator != null) {
            staminaIndicator.destroy();
        }

        if (noiseIndicator != null) {
            noiseIndicator.removeFromParent();
        }

        if (mouseLookControl != null) {
            mouseLookControl.destroy();
        }

        if (cursorModeController != null) {
            cursorModeController.destroy();
        }

        if (player != null) {
            player.getNode().removeFromParent();
        }

        if (scene != null) {
            scene.removeFromParent();
        }

        interactionPrompt = null;
        staminaIndicator = null;
        noiseIndicator = null;

        interactionTestObject = null;
        developmentTestInteractable = null;

        developmentDoorVisual = null;
        developmentDoorController = null;
        developmentDoorInteractable = null;

        susurrante = null;
        lastLoggedSusurranteTargetId = -1L;

        interactionController = null;
        interactionExecutor = null;
        interactionSystem = null;

        mouseLookControl = null;
        cursorModeController = null;

        movementControl = null;
        staminaSystem = null;
        noiseSystem = null;
        noiseEventDispatcher = null;
        interactionNoiseProcessor = null;

        cameraControl = null;
        player = null;

        scene = null;
        map = null;
        collisionWorld = null;

        atmosphereFog = null;
        atmosphereProcessor = null;
    }

    /**
     * Cambia entre primera persona e interfaz.
     *
     * Primera persona:
     * - Mouse capturado.
     * - Cursor oculto.
     * - Mira visible.
     * - Rotación de cámara habilitada.
     *
     * Interfaz:
     * - Cursor visible.
     * - Mira oculta.
     * - Rotación de cámara deshabilitada.
     */
    public void setFirstPersonMode(boolean enabled) {

        if (cursorModeController != null) {
            cursorModeController.setFirstPersonMode(enabled);
        }

        if (mouseLookControl != null) {
            mouseLookControl.setEnabled(enabled);
        }

        if (interactionPrompt != null && !enabled) {
            interactionPrompt.hideImmediately();
        }

        if (noiseIndicator != null) {
            noiseIndicator.setCullHint(
                    enabled
                            ? Spatial.CullHint.Inherit
                            : Spatial.CullHint.Always
            );
        }
    }

    public boolean isFirstPersonMode() {

        return cursorModeController != null
                && cursorModeController.isFirstPersonMode();
    }

    public void showSusurrantePhysicalModel() {

        if (susurrante != null) {
            susurrante.setAppearance(
                    SusurranteAppearance.PHYSICAL
            );
        }
    }

    public void showSusurrantePsychologicalModel() {

        if (susurrante != null) {
            susurrante.setAppearance(
                    SusurranteAppearance.PSYCHOLOGICAL
            );
        }
    }

    public SusurranteModel getSusurranteModel() {
        return susurrante == null
                ? null
                : susurrante.getModel();
    }

    public Susurrante getSusurrante() {
        return susurrante;
    }

    public DoorController getDevelopmentDoorController() {
        return developmentDoorController;
    }

    public Node getDevelopmentDoorVisual() {
        return developmentDoorVisual;
    }

    public DevelopmentDoorInteractable getDevelopmentDoorInteractable() {
        return developmentDoorInteractable;
    }

    public PlayerCharacter getPlayer() {
        return player;
    }

    public PlayerCameraControl getCameraControl() {
        return cameraControl;
    }

    public StaminaSystem getStaminaSystem() {
        return staminaSystem;
    }

    public NoiseSystem getNoiseSystem() {
        return noiseSystem;
    }

    public NoiseIndicator getNoiseIndicator() {
        return noiseIndicator;
    }

    public MouseLookControl getMouseLookControl() {
        return mouseLookControl;
    }

    public GameMap getMap() {
        return map;
    }

    public CursorModeController getCursorModeController() {
        return cursorModeController;
    }

    public InteractionSystem getInteractionSystem() {
        return interactionSystem;
    }

    public InteractionController getInteractionController() {
        return interactionController;
    }

    public InteractionPrompt getInteractionPrompt() {
        return interactionPrompt;
    }

    public DevelopmentTestInteractable getDevelopmentTestInteractable() {
        return developmentTestInteractable;
    }

    public CollisionWorld getCollisionWorld() {
        return collisionWorld;
    }
}
