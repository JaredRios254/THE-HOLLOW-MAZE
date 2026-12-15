package com.hollowmaze.resources;

import com.hollowmaze.core.GameErrorHandler;
import com.jme3.asset.AssetManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameAssetManagerTest {

    private AssetManager assetManager;
    private GameErrorHandler errorHandler;
    private GameAssetManager gameAssetManager;
    private List<String> invokedMethods;

    @BeforeEach
    void setUp() {

        invokedMethods = new ArrayList<>();

        assetManager = (AssetManager) Proxy.newProxyInstance(
                AssetManager.class.getClassLoader(),
                new Class<?>[]{AssetManager.class},
                (proxy, method, args) -> {

                    invokedMethods.add(method.getName());

                    return null;
                }
        );

        errorHandler = new GameErrorHandler();

        gameAssetManager = new GameAssetManager(
                assetManager,
                errorHandler
        );
    }

    @Test
    void shouldRejectNullAssetManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameAssetManager(
                        null,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullErrorHandler() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameAssetManager(
                        assetManager,
                        null
                )
        );
    }

    @Test
    void shouldReturnOriginalAssetManager() {

        assertSame(
                assetManager,
                gameAssetManager.getAssetManager()
        );
    }

    @Test
    void shouldReturnErrorHandler() {

        assertSame(
                errorHandler,
                gameAssetManager.getErrorHandler()
        );
    }

    @Test
    void shouldRejectNullModelPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadModel(null)
        );
    }

    @Test
    void shouldRejectBlankModelPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadModel(" ")
        );
    }

    @Test
    void shouldRejectNullTexturePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadTexture(null)
        );
    }

    @Test
    void shouldRejectBlankTexturePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadTexture("")
        );
    }

    @Test
    void shouldRejectNullMaterialPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadMaterial(null)
        );
    }

    @Test
    void shouldRejectBlankMaterialPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadMaterial(" ")
        );
    }

    @Test
    void shouldRejectNullAudioPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadAudio(null)
        );
    }

    @Test
    void shouldRejectBlankAudioPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadAudio("")
        );
    }

    @Test
    void shouldRejectNullFontPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadFont(null)
        );
    }

    @Test
    void shouldRejectBlankFontPath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gameAssetManager.loadFont(" ")
        );
    }

    @Test
    void shouldDelegateModelLoading() {

        gameAssetManager.loadModel("Models/test.j3o");

        assertTrue(invokedMethods.contains("loadModel"));
    }

    @Test
    void shouldDelegateTextureLoading() {

        gameAssetManager.loadTexture("Textures/test.png");

        assertTrue(invokedMethods.contains("loadTexture"));
    }

    @Test
    void shouldDelegateMaterialLoading() {

        gameAssetManager.loadMaterial("Materials/test.j3m");

        assertTrue(invokedMethods.contains("loadMaterial"));
    }

    @Test
    void shouldDelegateAudioLoading() {

        gameAssetManager.loadAudio("Sounds/test.ogg");

        assertTrue(invokedMethods.contains("loadAudio"));
    }

    @Test
    void shouldDelegateFontLoading() {

        gameAssetManager.loadFont("Interface/Fonts/test.fnt");

        assertTrue(invokedMethods.contains("loadFont"));
    }

    @Test
    void shouldPropagateModelLoadingErrors() {

        AssetManager failingAssetManager =
                (AssetManager) Proxy.newProxyInstance(
                        AssetManager.class.getClassLoader(),
                        new Class<?>[]{AssetManager.class},
                        (proxy, method, args) -> {
                            throw new IllegalStateException(
                                    "Error de carga simulado."
                            );
                        }
                );

        GameAssetManager failingManager =
                new GameAssetManager(
                        failingAssetManager,
                        errorHandler
                );

        assertThrows(
                IllegalStateException.class,
                () -> failingManager.loadModel(
                        "Models/missing.j3o"
                )
        );
    }
}
