package com.hollowmaze.ui.hud;

import com.hollowmaze.systems.noise.NoiseLevel;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

/**
 * Indicador visual del nivel de ruido para el HUD.
 *
 * <p>Este componente solo representa un NoiseLevel. No calcula ruido,
 * no publica eventos y no consulta entidades ni sistemas de IA.</p>
 *
 * <p>Debe adjuntarse al nodo GUI de la interfaz. Las coordenadas se expresan
 * en unidades de pantalla de jMonkeyEngine.</p>
 */
public final class NoiseIndicator extends Node {

    private static final float BAR_WIDTH = 4f;
    private static final float BAR_GAP = 3f;
    private static final float BAR_BASE_Y = 1f;
    private static final float[] BAR_HEIGHTS = {6f, 10f, 14f};

    private static final ColorRGBA COLOR_GRAY = new ColorRGBA(0.48f, 0.50f, 0.53f, 0.72f);
    private static final ColorRGBA COLOR_GREEN = new ColorRGBA(0.25f, 0.88f, 0.42f, 1f);
    private static final ColorRGBA COLOR_YELLOW = new ColorRGBA(1f, 0.78f, 0.18f, 1f);
    private static final ColorRGBA COLOR_RED = new ColorRGBA(0.95f, 0.20f, 0.20f, 1f);

    private final Material grayMaterial;
    private final Material activeMaterial;
    private final Geometry[] bars = new Geometry[3];
    private final Geometry speakerBody;
    private final Geometry speakerCone;
    private final Geometry waveNear;
    private final Geometry waveFar;

    private NoiseLevel currentLevel = NoiseLevel.SILENT;

    /**
     * Crea el indicador en su posición local inicial (0, 0, 0).
     *
     * @param assetManager administrador de assets de jMonkeyEngine
     */
    public NoiseIndicator(AssetManager assetManager) {
        if (assetManager == null) {
            throw new IllegalArgumentException("AssetManager no puede ser null.");
        }

        grayMaterial = createMaterial(assetManager, COLOR_GRAY);
        activeMaterial = createMaterial(assetManager, COLOR_GREEN);

        // Icono sencillo de altavoz construido con geometría, sin depender de fuentes.
        speakerBody = createRectangle("NoiseSpeakerBody", 3f, 5f, 0f, 4f, grayMaterial);
        speakerCone = createRectangle("NoiseSpeakerCone", 4f, 8f, 2f, 2.5f, grayMaterial);
        waveNear = createRectangle("NoiseSpeakerWaveNear", 1.2f, 5f, 7f, 4f, grayMaterial);
        waveFar = createRectangle("NoiseSpeakerWaveFar", 1.2f, 8f, 9f, 2.5f, grayMaterial);

        attachChild(speakerBody);
        attachChild(speakerCone);
        attachChild(waveNear);
        attachChild(waveFar);

        float firstBarX = 15f;
        for (int i = 0; i < bars.length; i++) {
            bars[i] = createRectangle(
                    "NoiseBar" + (i + 1),
                    BAR_WIDTH,
                    BAR_HEIGHTS[i],
                    firstBarX + i * (BAR_WIDTH + BAR_GAP),
                    BAR_BASE_Y,
                    grayMaterial
            );
            attachChild(bars[i]);
        }

        setNoiseLevel(NoiseLevel.SILENT);
    }

    /**
     * Actualiza la representación visual usando el nivel discreto actual.
     */
    public void setNoiseLevel(NoiseLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("NoiseLevel no puede ser null.");
        }

        currentLevel = level;
        ColorRGBA color = colorFor(level.indicatorBand());
        activeMaterial.setColor("Color", color);

        speakerBody.setMaterial(activeMaterial);
        speakerCone.setMaterial(activeMaterial);
        waveNear.setMaterial(activeMaterial);
        waveFar.setMaterial(activeMaterial);

        int activeBars = level.activeBars();
        for (int i = 0; i < bars.length; i++) {
            bars[i].setMaterial(i < activeBars ? activeMaterial : grayMaterial);
        }

        if (level == NoiseLevel.SILENT) {
            speakerBody.setMaterial(grayMaterial);
            speakerCone.setMaterial(grayMaterial);
            waveNear.setMaterial(grayMaterial);
            waveFar.setMaterial(grayMaterial);
        }
    }

    public NoiseLevel getNoiseLevel() {
        return currentLevel;
    }

    /** Devuelve cuántas barras deben iluminarse para el nivel indicado. */
    public static int getActiveBarCount(NoiseLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("NoiseLevel no puede ser null.");
        }
        return level.activeBars();
    }

    /** Devuelve una copia del color asociado a la banda del indicador. */
    public static ColorRGBA getBandColor(NoiseLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("NoiseLevel no puede ser null.");
        }
        return colorFor(level.indicatorBand()).clone();
    }

    private static ColorRGBA colorFor(NoiseLevel.IndicatorBand band) {
        return switch (band) {
            case GRAY -> COLOR_GRAY;
            case GREEN -> COLOR_GREEN;
            case YELLOW -> COLOR_YELLOW;
            case RED -> COLOR_RED;
        };
    }

    private Material createMaterial(AssetManager assetManager, ColorRGBA color) {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", color);
        return material;
    }

    private Geometry createRectangle(
            String name,
            float width,
            float height,
            float x,
            float y,
            Material material
    ) {
        Geometry geometry = new Geometry(name, new Quad(width, height));
        geometry.setMaterial(material);
        geometry.setLocalTranslation(x, y, 0f);
        return geometry;
    }
}
