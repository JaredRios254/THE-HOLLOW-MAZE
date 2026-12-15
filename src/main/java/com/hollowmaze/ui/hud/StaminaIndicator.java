package com.hollowmaze.ui.hud;

import com.hollowmaze.systems.survival.stamina.StaminaState;
import com.hollowmaze.systems.survival.stamina.StaminaSystem;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

import java.util.Objects;

/**
 * Representación visual de la resistencia. No modifica sus reglas ni valores.
 * La barra refleja valores fraccionarios para que la recuperación se vea fluida.
 */
public final class StaminaIndicator {

    private static final float BAR_WIDTH = 190f;
    private static final float BAR_HEIGHT = 7f;
    private static final float LEFT_MARGIN = 34f;
    private static final float BOTTOM_MARGIN = 42f;

    private static final ColorRGBA BACKGROUND_COLOR =
            new ColorRGBA(0.12f, 0.13f, 0.14f, 0.88f);
    private static final ColorRGBA NORMAL_COLOR =
            new ColorRGBA(0.66f, 0.69f, 0.66f, 0.95f);
    private static final ColorRGBA EXHAUSTED_COLOR =
            new ColorRGBA(0.72f, 0.08f, 0.07f, 1f);
    private static final ColorRGBA LABEL_COLOR =
            new ColorRGBA(0.76f, 0.78f, 0.78f, 0.9f);

    private final Camera camera;
    private final Node indicatorNode = new Node("HollowMazeStaminaIndicator");
    private final Geometry fillGeometry;
    private final BitmapText label;

    private float blinkTime;
    private boolean destroyed;

    public StaminaIndicator(AssetManager assetManager, Camera camera, Node guiNode) {
        Objects.requireNonNull(assetManager, "AssetManager no puede ser null.");
        this.camera = Objects.requireNonNull(camera, "Camera no puede ser null.");
        Objects.requireNonNull(guiNode, "GuiNode no puede ser null.");

        Material backgroundMaterial = createMaterial(assetManager, BACKGROUND_COLOR);
        Geometry background = new Geometry(
                "StaminaBarBackground",
                new Quad(BAR_WIDTH, BAR_HEIGHT)
        );
        background.setMaterial(backgroundMaterial);
        background.setQueueBucket(RenderQueue.Bucket.Gui);
        indicatorNode.attachChild(background);

        fillGeometry = new Geometry(
                "StaminaBarFill",
                new Quad(BAR_WIDTH, BAR_HEIGHT)
        );
        fillGeometry.setMaterial(createMaterial(assetManager, NORMAL_COLOR));
        fillGeometry.setQueueBucket(RenderQueue.Bucket.Gui);
        indicatorNode.attachChild(fillGeometry);

        BitmapFont font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        if (font == null) {
            throw new IllegalStateException("No se pudo cargar la fuente predeterminada.");
        }
        label = new BitmapText(font);
        label.setSize(12f);
        label.setText("RESISTENCIA");
        label.setColor(LABEL_COLOR);
        label.setQueueBucket(RenderQueue.Bucket.Gui);
        indicatorNode.attachChild(label);

        guiNode.attachChild(indicatorNode);
        updateLayout();
    }

    public void update(StaminaSystem staminaSystem, float tpf, boolean visible) {
        if (destroyed || staminaSystem == null) {
            return;
        }

        indicatorNode.setCullHint(visible
                ? com.jme3.scene.Spatial.CullHint.Inherit
                : com.jme3.scene.Spatial.CullHint.Always);
        if (!visible) {
            return;
        }

        updateLayout();
        float safeTpf = Float.isFinite(tpf) && tpf > 0f ? tpf : 0f;
        float normalized = Math.max(0f, Math.min(1f, staminaSystem.getNormalizedStamina()));
        fillGeometry.setLocalScale(normalized, 1f, 1f);

        if (staminaSystem.getState() == StaminaState.EXHAUSTED
                || staminaSystem.isExhausted()) {
            blinkTime += safeTpf;
            float pulse = 0.35f + 0.65f
                    * (0.5f + 0.5f * (float) Math.sin(blinkTime * 9f));
            fillGeometry.getMaterial().setColor(
                    "Color",
                    new ColorRGBA(
                            EXHAUSTED_COLOR.r,
                            EXHAUSTED_COLOR.g,
                            EXHAUSTED_COLOR.b,
                            pulse
                    )
            );
        } else {
            blinkTime = 0f;
            fillGeometry.getMaterial().setColor("Color", NORMAL_COLOR);
        }
    }

    private Material createMaterial(AssetManager assetManager, ColorRGBA color) {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", color);
        return material;
    }

    private void updateLayout() {
        float x = LEFT_MARGIN;
        float y = BOTTOM_MARGIN;
        indicatorNode.setLocalTranslation(x, y, 0f);
        label.setLocalTranslation(0f, BAR_HEIGHT + 17f, 0f);
        fillGeometry.setLocalTranslation(0f, 0f, 0.1f);
    }

    public void destroy() {
        if (destroyed) {
            return;
        }
        indicatorNode.removeFromParent();
        destroyed = true;
    }

    public boolean isDestroyed() {
        return destroyed;
    }
}
