package com.hollowmaze.world;

import com.hollowmaze.core.GameContext;
import com.hollowmaze.entity.player.PlayerCameraControl;
import com.hollowmaze.entity.player.PlayerCharacter;
import com.hollowmaze.entity.player.PlayerMovementControl;
import com.hollowmaze.settings.PlayerMovementConfig;
import com.hollowmaze.input.CursorModeController;
import com.hollowmaze.input.MouseLookControl;
import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.survival.stamina.StaminaSystem;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.MovementSoundConfig;
import com.hollowmaze.systems.interaction.InteractionController;
import com.hollowmaze.systems.interaction.InteractionNoiseProcessor;
import com.hollowmaze.systems.interaction.InteractionExecutor;
import com.hollowmaze.systems.interaction.InteractionSystem;
import com.hollowmaze.systems.interaction.InteractionResult;
import com.hollowmaze.systems.interaction.InteractionTarget;
import com.hollowmaze.ui.hud.InteractionPrompt;
import com.hollowmaze.ui.hud.StaminaIndicator;
import com.hollowmaze.ui.hud.NoiseIndicator;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.FogFilter;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Estado responsable de la escena tridimensional
 * provisional y del jugador.
 */
public final class DevelopmentSceneState extends BaseAppState {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DevelopmentSceneState.class);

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

        map = DevelopmentScene.createDefaultMap();
        collisionWorld = new CollisionWorld();

        scene = DevelopmentScene.create(
                gameContext.getAssetManager(),
                map
        );

        gameContext.getRootNode().attachChild(scene);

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
                noiseSystem, noiseEventDispatcher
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

        noiseIndicator = new NoiseIndicator(gameContext.getAssetManager());
        noiseIndicator.setLocalTranslation(34f, 88f, 0f);
        simpleApplication.getGuiNode().attachChild(noiseIndicator);

        cameraControl.update();
        initializeAtmosphere();

        interactionSystem = new InteractionSystem(
                gameContext.getCamera(),
                gameContext.getRootNode()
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

        // El gabinete es sólido e interactuable: ambas propiedades son independientes.
        collisionWorld.registerBox(
                "development.test-cabinet",
                CollisionMode.SOLID,
                DevelopmentScene.TEST_OBJECT_CENTER_X,
                DevelopmentScene.TEST_OBJECT_CENTER_Z,
                DevelopmentScene.TEST_OBJECT_HALF_WIDTH,
                DevelopmentScene.TEST_OBJECT_HALF_DEPTH
        );

        // Objeto temporal para probar la interacción real dentro del juego.
        interactionTestObject = DevelopmentScene.createInteractionTestObject(
                gameContext.getAssetManager()
        );
        scene.attachChild(interactionTestObject);
        developmentTestInteractable = new DevelopmentTestInteractable();
        interactionSystem.registerTarget(
                interactionTestObject,
                developmentTestInteractable
        );

        LOGGER.info(
                "Objeto de prueba registrado: {}",
                developmentTestInteractable.getDisplayName()
        );
    }

    private void initializeAtmosphere() {
        atmosphereProcessor = new FilterPostProcessor(gameContext.getAssetManager());
        atmosphereFog = new FogFilter(
                new ColorRGBA(0.035f, 0.045f, 0.060f, 1f),
                0.18f,
                5.5f
        );
        atmosphereProcessor.addFilter(atmosphereFog);
        gameContext.getViewPort().addProcessor(atmosphereProcessor);
    }

    @Override
    public void update(float tpf) {

        if (movementControl != null) {
            movementControl.update(tpf);
        }

        if (interactionController != null) {
            interactionController.update(isFirstPersonMode())
                    .ifPresent(this::logInteractionResult);
        }

        updateInteractionPrompt(tpf);

        if (staminaIndicator != null && staminaSystem != null) {
            staminaIndicator.update(staminaSystem, tpf, isFirstPersonMode());
        }

        if (noiseIndicator != null && noiseSystem != null) {
            noiseIndicator.setNoiseLevel(noiseSystem.getLevel());
            noiseIndicator.setCullHint(isFirstPersonMode()
                    ? Spatial.CullHint.Inherit
                    : Spatial.CullHint.Always);
        }

        if (cursorModeController != null) {
            cursorModeController.update();
        }
    }

    private void logInteractionResult(InteractionResult result) {
        if (result.successful()) {
            LOGGER.info("Interacción completada: {}", result.message());
        } else {
            LOGGER.warn("Interacción no completada: {}", result.message());
        }
    }

    private void updateInteractionPrompt(float tpf) {
        if (interactionPrompt == null) {
            return;
        }

        InteractionTarget target = interactionSystem == null
                ? null
                : interactionSystem.getCurrentTarget().orElse(null);

        Optional<InteractionAction> action = interactionExecutor == null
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
            gameContext.getViewPort().removeProcessor(atmosphereProcessor);
        }

        if (collisionWorld != null) {
            collisionWorld.clear();
        }

        if (interactionSystem != null) {
            interactionSystem.clearTargets();
        }

        if (interactionTestObject != null) {
            interactionTestObject.removeFromParent();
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
            noiseIndicator.setCullHint(enabled
                    ? Spatial.CullHint.Inherit
                    : Spatial.CullHint.Always);
        }
    }

    public boolean isFirstPersonMode() {

        return cursorModeController != null
                && cursorModeController.isFirstPersonMode();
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
