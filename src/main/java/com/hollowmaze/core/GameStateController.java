
package com.hollowmaze.core;

import com.jme3.app.state.AppStateManager;
import com.jme3.app.state.BaseAppState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controlador central de los estados principales
 * de THE HOLLOW MAZE.
 *
 * Administra la activación y desactivación de estados
 * mediante el AppStateManager de jMonkeyEngine.
 */
public final class GameStateController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GameStateController.class);

    private final AppStateManager stateManager;

    private BaseAppState activeState;

    /**
     * Construye el controlador utilizando el administrador
     * de estados proporcionado por jMonkeyEngine.
     */
    public GameStateController(AppStateManager stateManager) {

        if (stateManager == null) {
            throw new IllegalArgumentException(
                    "AppStateManager no puede ser null."
            );
        }

        this.stateManager = stateManager;
    }

    /**
     * Activa un nuevo estado principal.
     *
     * Si existe otro estado activo, primero lo retira.
     */
    public void activate(BaseAppState nextState) {

        if (nextState == null) {
            throw new IllegalArgumentException(
                    "El estado que se desea activar no puede ser null."
            );
        }

        if (activeState == nextState) {
            LOGGER.debug(
                    "El estado solicitado ya está activo: {}",
                    nextState.getClass().getSimpleName()
            );
            return;
        }

        deactivateCurrent();

        stateManager.attach(nextState);

        activeState = nextState;

        LOGGER.info(
                "Estado activado: {}",
                nextState.getClass().getSimpleName()
        );
    }

    /**
     * Desactiva y retira el estado principal actual.
     */
    public void deactivateCurrent() {

        if (activeState == null) {
            return;
        }

        LOGGER.info(
                "Retirando estado: {}",
                activeState.getClass().getSimpleName()
        );

        stateManager.detach(activeState);

        activeState = null;
    }

    /**
     * Devuelve el estado principal actualmente administrado.
     */
    public BaseAppState getActiveState() {
        return activeState;
    }

    /**
     * Indica si existe un estado principal activo.
     */
    public boolean hasActiveState() {
        return activeState != null;
    }
}
