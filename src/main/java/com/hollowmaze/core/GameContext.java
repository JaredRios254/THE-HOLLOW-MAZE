
package com.hollowmaze.core;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputBindings;
import com.hollowmaze.resources.GameAssetManager;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseEventRegistry;

import java.util.function.Consumer;

import com.jme3.asset.AssetManager;
import com.jme3.app.state.AppStateManager;
import com.jme3.input.InputManager;
import com.jme3.renderer.Camera;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;

/**
 * Contexto compartido de THE HOLLOW MAZE.
 *
 * Centraliza las referencias a los principales
 * servicios y componentes de jMonkeyEngine.
 *
 * Permite que los sistemas del juego accedan
 * a los servicios compartidos sin crear dependencias
 * innecesarias entre ellos.
 *
 * También coordina la liberación de los servicios
 * que administra directamente.
 */
public final class GameContext {

    private final AssetManager assetManager;
    private final InputManager inputManager;
    private final Camera camera;
    private final AppStateManager stateManager;
    private final Node rootNode;
    private final ViewPort viewPort;

    private final GameErrorHandler errorHandler;
    private final GameAssetManager gameAssetManager;

    private final InputBindings inputBindings;
    private final GameInputHandler gameInputHandler;
    private final NoiseEventDispatcher noiseEventDispatcher;
    private final NoiseEventRegistry noiseEventRegistry;
    private final Consumer<NoiseEvent> noiseEventListener;

    private boolean destroyed;

    public GameContext(
            AssetManager assetManager,
            InputManager inputManager,
            Camera camera,
            AppStateManager stateManager,
            Node rootNode,
            ViewPort viewPort,
            GameErrorHandler errorHandler
    ) {
        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager no puede ser null."
            );
        }

        if (inputManager == null) {
            throw new IllegalArgumentException(
                    "InputManager no puede ser null."
            );
        }

        if (camera == null) {
            throw new IllegalArgumentException(
                    "Camera no puede ser null."
            );
        }

        if (stateManager == null) {
            throw new IllegalArgumentException(
                    "AppStateManager no puede ser null."
            );
        }

        if (rootNode == null) {
            throw new IllegalArgumentException(
                    "RootNode no puede ser null."
            );
        }

        if (viewPort == null) {
            throw new IllegalArgumentException(
                    "ViewPort no puede ser null."
            );
        }

        if (errorHandler == null) {
            throw new IllegalArgumentException(
                    "GameErrorHandler no puede ser null."
            );
        }

        this.assetManager = assetManager;
        this.inputManager = inputManager;
        this.camera = camera;
        this.stateManager = stateManager;
        this.rootNode = rootNode;
        this.viewPort = viewPort;
        this.errorHandler = errorHandler;

        this.gameAssetManager = new GameAssetManager(
                assetManager,
                errorHandler
        );

        this.inputBindings = new InputBindings();

        this.gameInputHandler = new GameInputHandler(
                inputManager,
                inputBindings
        );

        this.noiseEventDispatcher = new NoiseEventDispatcher();
        this.noiseEventRegistry = new NoiseEventRegistry();
        this.noiseEventListener = noiseEventRegistry::onEvent;
        this.noiseEventDispatcher.addListener(noiseEventListener);
    }

    /**
     * Libera los servicios administrados por este contexto.
     *
     * Elimina los listeners y mappings del sistema de entrada,
     * retira la suscripción del registro sonoro y limpia sus eventos.
     *
     * Puede ejecutarse más de una vez sin duplicar
     * las operaciones de limpieza.
     */
    public void destroy() {
        if (destroyed) {
            return;
        }

        gameInputHandler.destroy();
        noiseEventDispatcher.removeListener(noiseEventListener);
        noiseEventRegistry.clear();
        noiseEventDispatcher.clear();
        destroyed = true;
    }

    /**
     * Indica si el contexto ya fue destruido.
     */
    public boolean isDestroyed() {
        return destroyed;
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public InputManager getInputManager() {
        return inputManager;
    }

    public Camera getCamera() {
        return camera;
    }

    public AppStateManager getStateManager() {
        return stateManager;
    }

    public Node getRootNode() {
        return rootNode;
    }

    public ViewPort getViewPort() {
        return viewPort;
    }

    public GameErrorHandler getErrorHandler() {
        return errorHandler;
    }

    public GameAssetManager getGameAssetManager() {
        return gameAssetManager;
    }

    public InputBindings getInputBindings() {
        return inputBindings;
    }

    public GameInputHandler getGameInputHandler() {
        return gameInputHandler;
    }

    /**
     * Devuelve el distribuidor compartido de eventos sonoros.
     * Todos los sistemas activos deben utilizar esta misma instancia.
     */
    public NoiseEventDispatcher getNoiseEventDispatcher() {
        return noiseEventDispatcher;
    }

    /**
     * Devuelve el registro compartido de eventos sonoros activos.
     * El registro recibe automáticamente los eventos publicados
     * por el distribuidor de este mismo contexto.
     */
    public NoiseEventRegistry getNoiseEventRegistry() {
        return noiseEventRegistry;
    }

    /**
     * Avanza la vigencia de los eventos sonoros activos.
     * Debe llamarse una sola vez por actualización del juego,
     * antes de que los sistemas publiquen eventos en ese mismo ciclo.
     */
    public void updateNoiseEvents(float deltaTime) {
        if (destroyed) {
            throw new IllegalStateException(
                    "No se pueden actualizar eventos de un contexto destruido."
            );
        }
        noiseEventRegistry.update(deltaTime);
    }

    /**
     * Descarta la cola de publicación después de que los sistemas del ciclo
     * actual hayan recibido los eventos mediante suscriptores.
     * El registro compartido ya conserva los eventos activos por duración.
     * Debe llamarse al final del ciclo, después de todos los emisores.
     */
    public void discardPendingNoiseEvents() {
        if (destroyed) {
            throw new IllegalStateException(
                    "No se pueden limpiar eventos de un contexto destruido."
            );
        }
        noiseEventDispatcher.drainPendingEvents();
    }
}
