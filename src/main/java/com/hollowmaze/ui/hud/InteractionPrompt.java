package com.hollowmaze.ui.hud;

import com.hollowmaze.systems.interaction.InteractionAction;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Node;

import java.util.Objects;

/**
 * Indicador contextual y discreto que aparece junto a la mira.
 *
 * No detecta objetivos ni ejecuta acciones. Recibe la acción ya resuelta
 * por el sistema de interacción y se limita a presentarla.
 */
public final class InteractionPrompt {

    private static final String DEFAULT_FONT = "Interface/Fonts/Default.fnt";

    private static final float KEY_TEXT_SIZE = 16f;
    private static final float ACTION_TEXT_SIZE = 14f;

    private static final float KEY_OFFSET_X = 17f;
    private static final float PROMPT_OFFSET_Y = 24f;
    private static final float ACTION_OFFSET_X = 47f;

    private static final float FADE_SPEED = 8f;

    private static final ColorRGBA KEY_COLOR =
            new ColorRGBA(0.96f, 0.96f, 0.96f, 1f);

    private static final ColorRGBA ACTION_COLOR =
            new ColorRGBA(0.78f, 0.80f, 0.83f, 1f);

    private final Camera camera;
    private final Node promptNode;
    private final BitmapText keyText;
    private final BitmapText actionText;

    private String currentLabel = "";
    private float alpha;
    private float targetAlpha;
    private boolean destroyed;

    public InteractionPrompt(
            AssetManager assetManager,
            Camera camera,
            Node guiNode
    ) {
        Objects.requireNonNull(assetManager, "AssetManager no puede ser null.");
        this.camera = Objects.requireNonNull(camera, "Camera no puede ser null.");
        Objects.requireNonNull(guiNode, "GuiNode no puede ser null.");

        BitmapFont font = assetManager.loadFont(DEFAULT_FONT);
        if (font == null) {
            throw new IllegalStateException(
                    "No se pudo cargar la fuente predeterminada de jMonkeyEngine."
            );
        }

        promptNode = new Node("HollowMazeInteractionPrompt");

        keyText = new BitmapText(font);
        keyText.setSize(KEY_TEXT_SIZE);
        keyText.setText("[E]");
        keyText.setColor(KEY_COLOR);
        keyText.setQueueBucket(RenderQueue.Bucket.Gui);

        actionText = new BitmapText(font);
        actionText.setSize(ACTION_TEXT_SIZE);
        actionText.setColor(ACTION_COLOR);
        actionText.setQueueBucket(RenderQueue.Bucket.Gui);

        promptNode.attachChild(keyText);
        promptNode.attachChild(actionText);
        guiNode.attachChild(promptNode);

        updateLayout();
        applyAlpha();
    }

    /**
     * Actualiza el contenido contextual.
     *
     * @param action acción válida del objetivo seleccionado
     * @param enabled indica si el jugador está en primera persona
     */
    public void setAction(InteractionAction action, boolean enabled) {
        if (destroyed) {
            return;
        }

        if (!enabled || action == null) {
            targetAlpha = 0f;
            return;
        }

        String label = getActionLabel(action);
        if (label.isBlank()) {
            targetAlpha = 0f;
            return;
        }

        if (!label.equals(currentLabel)) {
            currentLabel = label;
            actionText.setText(label);
        }
        targetAlpha = 1f;
        updateLayout();
    }

    /**
     * Oculta el indicador inmediatamente cuando el estado de juego deja
     * de actualizarse, por ejemplo al abrir una interfaz o una pausa.
     */
    public void hideImmediately() {
        if (destroyed) {
            return;
        }

        targetAlpha = 0f;
        alpha = 0f;
        currentLabel = "";
        actionText.setText("");
        applyAlpha();
    }

    /**
     * Avanza la transición de aparición/desaparición.
     */
    public void update(float tpf) {
        if (destroyed) {
            return;
        }

        float safeTpf = Float.isFinite(tpf) && tpf > 0f ? tpf : 0f;
        float difference = targetAlpha - alpha;
        float step = FADE_SPEED * safeTpf;

        if (Math.abs(difference) <= step) {
            alpha = targetAlpha;
        } else if (difference > 0f) {
            alpha += step;
        } else {
            alpha -= step;
        }

        alpha = Math.max(0f, Math.min(1f, alpha));

        if (alpha == 0f && targetAlpha == 0f && !currentLabel.isEmpty()) {
            currentLabel = "";
            actionText.setText("");
        }

        updateLayout();
        applyAlpha();
    }

    private void updateLayout() {
        float centerX = camera.getWidth() * 0.5f;
        float centerY = camera.getHeight() * 0.5f;

        keyText.setLocalTranslation(
                centerX + KEY_OFFSET_X,
                centerY - PROMPT_OFFSET_Y,
                0f
        );

        actionText.setLocalTranslation(
                centerX + ACTION_OFFSET_X,
                centerY - PROMPT_OFFSET_Y,
                0f
        );
    }

    private void applyAlpha() {
        keyText.setAlpha(alpha);
        actionText.setAlpha(alpha);
    }

    /**
     * Traduce las acciones internas a verbos cortos de interfaz.
     */
    public static String getActionLabel(InteractionAction action) {
        if (action == null) {
            return "";
        }

        return switch (action) {
            case EXAMINE -> "EXAMINAR";
            case PICK_UP -> "RECOGER";
            case OPEN -> "ABRIR";
            case CLOSE -> "CERRAR";
            case ACTIVATE -> "ACTIVAR";
            case INVESTIGATE -> "INVESTIGAR";
            case USE -> "USAR";
        };
    }

    public float getAlpha() {
        return alpha;
    }

    public boolean isShowing() {
        return targetAlpha > 0f;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * Retira los elementos visuales de la interfaz.
     */
    public void destroy() {
        if (destroyed) {
            return;
        }

        promptNode.removeFromParent();
        alpha = 0f;
        targetAlpha = 0f;
        currentLabel = "";
        destroyed = true;
    }
}
