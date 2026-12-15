
package com.hollowmaze.bootstrap;

import com.hollowmaze.core.GameContext;
import com.hollowmaze.core.GameErrorHandler;
import com.hollowmaze.core.GameStateController;
import com.hollowmaze.settings.EngineConfig;
import com.hollowmaze.world.DevelopmentSceneState;

import com.jme3.app.SimpleApplication;
import com.jme3.math.ColorRGBA;
import com.jme3.system.AppSettings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Aplicación principal de THE HOLLOW MAZE.
 *
 * Coordina el inicio del motor, los servicios
 * compartidos y los estados principales.
 */
public final class HollowMazeApplication extends SimpleApplication {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HollowMazeApplication.class);

    private GameContext gameContext;
    private GameStateController gameStateController;
    private GameErrorHandler errorHandler;

    /**
     * Inicia la aplicación.
     */
    public static void launch(String[] args) {

        HollowMazeApplication application =
                new HollowMazeApplication();

        EngineConfig config = EngineConfig.defaultConfig();

        AppSettings settings = new AppSettings(true);

        settings.setTitle(config.title());
        settings.setResolution(config.width(), config.height());
        settings.setVSync(config.vSync());
        settings.setFrameRate(config.targetFps());
        settings.setFullscreen(config.fullscreen());

        application.setSettings(settings);
        application.setShowSettings(false);

        LOGGER.info("Iniciando THE HOLLOW MAZE...");

        application.start();
    }

    /**
     * Inicialización ejecutada por jMonkeyEngine.
     */
    @Override
    public void simpleInitApp() {

        errorHandler = new GameErrorHandler();

        try {
            initializeGame();

        } catch (RuntimeException | Error exception) {

            errorHandler.reportError(
                    "Inicialización principal de THE HOLLOW MAZE",
                    exception
            );

            throw exception;
        }
    }

    /**
     * Inicializa los servicios y el escenario.
     */
    private void initializeGame() {

        LOGGER.info("Inicializando los sistemas del motor...");

        viewPort.setBackgroundColor(
                new ColorRGBA(0.018f, 0.024f, 0.034f, 1f)
        );

        // La cámara será controlada por el personaje.
        flyCam.setEnabled(false);

        gameContext = new GameContext(
                assetManager,
                inputManager,
                cam,
                stateManager,
                rootNode,
                viewPort,
                errorHandler
        );

        LOGGER.info("Contexto compartido creado correctamente.");

        gameStateController = new GameStateController(
                stateManager
        );

        gameStateController.activate(
                new DevelopmentSceneState(gameContext)
        );

        setDisplayFps(true);
        setDisplayStatView(true);

        LOGGER.info("Aplicación inicializada correctamente.");
    }

    /**
     * Libera los servicios antes de destruir el motor.
     */
    @Override
    public void destroy() {

        try {

            if (gameContext != null) {

                gameContext.destroy();

                LOGGER.info(
                        "Contexto compartido liberado correctamente."
                );
            }

        } catch (RuntimeException exception) {

            LOGGER.error(
                    "Error al liberar los servicios del juego.",
                    exception
            );

            if (errorHandler != null) {

                try {

                    errorHandler.reportError(
                            "Cierre de los servicios de THE HOLLOW MAZE",
                            exception
                    );

                } catch (RuntimeException loggingException) {

                    LOGGER.error(
                            "No se pudo registrar el error de cierre.",
                            loggingException
                    );
                }
            }

        } finally {
            super.destroy();
        }
    }

    public GameContext getGameContext() {
        return gameContext;
    }

    public GameStateController getGameStateController() {
        return gameStateController;
    }

    public GameErrorHandler getErrorHandler() {
        return errorHandler;
    }
}
