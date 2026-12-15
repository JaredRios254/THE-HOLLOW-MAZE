
package com.hollowmaze.resources;

import com.hollowmaze.core.GameErrorHandler;
import com.jme3.asset.AssetManager;
import com.jme3.audio.AudioData;
import com.jme3.font.BitmapFont;
import com.jme3.material.Material;
import com.jme3.scene.Spatial;
import com.jme3.texture.Texture;

/**
 * Administrador centralizado de recursos del juego.
 *
 * Utiliza el AssetManager de jMonkeyEngine para
 * cargar modelos, texturas, materiales, sonidos y fuentes.
 *
 * Registra los errores de carga mediante GameErrorHandler.
 */
public final class GameAssetManager {

    private final AssetManager assetManager;
    private final GameErrorHandler errorHandler;

    public GameAssetManager(
            AssetManager assetManager,
            GameErrorHandler errorHandler
    ) {
        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager no puede ser null."
            );
        }

        if (errorHandler == null) {
            throw new IllegalArgumentException(
                    "GameErrorHandler no puede ser null."
            );
        }

        this.assetManager = assetManager;
        this.errorHandler = errorHandler;
    }

    /**
     * Carga un modelo 3D.
     */
    public Spatial loadModel(String path) {
        validatePath(path);

        try {
            return assetManager.loadModel(path);
        } catch (RuntimeException exception) {
            reportLoadingError("modelo 3D", path, exception);
            throw exception;
        }
    }

    /**
     * Carga una textura.
     */
    public Texture loadTexture(String path) {
        validatePath(path);

        try {
            return assetManager.loadTexture(path);
        } catch (RuntimeException exception) {
            reportLoadingError("textura", path, exception);
            throw exception;
        }
    }

    /**
     * Carga un material.
     */
    public Material loadMaterial(String path) {
        validatePath(path);

        try {
            return assetManager.loadMaterial(path);
        } catch (RuntimeException exception) {
            reportLoadingError("material", path, exception);
            throw exception;
        }
    }

    /**
     * Carga un recurso de audio.
     */
    public AudioData loadAudio(String path) {
        validatePath(path);

        try {
            return assetManager.loadAudio(path);
        } catch (RuntimeException exception) {
            reportLoadingError("audio", path, exception);
            throw exception;
        }
    }

    /**
     * Carga una fuente BitmapFont.
     */
    public BitmapFont loadFont(String path) {
        validatePath(path);

        try {
            return assetManager.loadFont(path);
        } catch (RuntimeException exception) {
            reportLoadingError("fuente", path, exception);
            throw exception;
        }
    }

    /**
     * Devuelve el AssetManager original de jMonkeyEngine.
     */
    public AssetManager getAssetManager() {
        return assetManager;
    }

    /**
     * Devuelve el manejador central de errores.
     */
    public GameErrorHandler getErrorHandler() {
        return errorHandler;
    }

    private void validatePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException(
                    "La ruta del recurso no puede estar vacía."
            );
        }
    }

    private void reportLoadingError(
            String resourceType,
            String path,
            RuntimeException exception
    ) {
        errorHandler.reportError(
                "Carga de " + resourceType + ": " + path,
                exception
        );
    }
}
