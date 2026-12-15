
package com.hollowmaze.input;

import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;

/**
 * Administra el cursor y la mira de primera persona.
 *
 * Primera persona:
 * - Cursor oculto.
 * - Mira visible.
 *
 * Interfaz:
 * - Cursor visible.
 * - Mira oculta.
 */
public final class CursorModeController {

    private static final float CROSSHAIR_LENGTH = 12f;
    private static final float CROSSHAIR_THICKNESS = 2f;

    private final InputManager inputManager;
    private final Camera camera;
    private final Node crosshairNode;

    private boolean firstPersonMode;
    private boolean destroyed;

    public CursorModeController(
            AssetManager assetManager,
            InputManager inputManager,
            Camera camera,
            Node guiNode
    ) {
        if (assetManager == null || inputManager == null
                || camera == null || guiNode == null) {
            throw new IllegalArgumentException(
                    "Los componentes del controlador del cursor son obligatorios."
            );
        }

        this.inputManager = inputManager;
        this.camera = camera;

        crosshairNode = new Node("HollowMazeCrosshair");

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        material.setColor("Color", ColorRGBA.White);

        Geometry horizontal = new Geometry(
                "CrosshairHorizontal",
                new Quad(CROSSHAIR_LENGTH, CROSSHAIR_THICKNESS)
        );

        Geometry vertical = new Geometry(
                "CrosshairVertical",
                new Quad(CROSSHAIR_THICKNESS, CROSSHAIR_LENGTH)
        );

        horizontal.setMaterial(material);
        vertical.setMaterial(material);

        horizontal.setQueueBucket(RenderQueue.Bucket.Gui);
        vertical.setQueueBucket(RenderQueue.Bucket.Gui);

        horizontal.getMaterial().getAdditionalRenderState()
                .setDepthTest(false);

        horizontal.getMaterial().getAdditionalRenderState()
                .setDepthWrite(false);

        crosshairNode.attachChild(horizontal);
        crosshairNode.attachChild(vertical);

        guiNode.attachChild(crosshairNode);

        setFirstPersonMode(true);
        update();
    }

    /**
     * Activa o desactiva el modo de primera persona.
     */
    public void setFirstPersonMode(boolean enabled) {

        if (destroyed) {
            return;
        }

        firstPersonMode = enabled;

        inputManager.setCursorVisible(!enabled);

        crosshairNode.setCullHint(
                enabled
                        ? Spatial.CullHint.Inherit
                        : Spatial.CullHint.Always
        );

        update();
    }

    /**
     * Actualiza la posición de la mira para mantenerla
     * centrada incluso cuando cambia la resolución.
     */
    public void update() {

        if (destroyed) {
            return;
        }

        float centerX = camera.getWidth() * 0.5f;
        float centerY = camera.getHeight() * 0.5f;

        Spatial horizontal =
                crosshairNode.getChild("CrosshairHorizontal");

        Spatial vertical =
                crosshairNode.getChild("CrosshairVertical");

        if (horizontal != null) {
            horizontal.setLocalTranslation(
                    centerX - CROSSHAIR_LENGTH * 0.5f,
                    centerY - CROSSHAIR_THICKNESS * 0.5f,
                    0f
            );
        }

        if (vertical != null) {
            vertical.setLocalTranslation(
                    centerX - CROSSHAIR_THICKNESS * 0.5f,
                    centerY - CROSSHAIR_LENGTH * 0.5f,
                    0f
            );
        }
    }

    public boolean isFirstPersonMode() {
        return firstPersonMode;
    }

    /**
     * Libera la mira y devuelve el cursor a su estado visible.
     */
    public void destroy() {

        if (destroyed) {
            return;
        }

        inputManager.setCursorVisible(true);

        crosshairNode.removeFromParent();

        firstPersonMode = false;
        destroyed = true;
    }
}
