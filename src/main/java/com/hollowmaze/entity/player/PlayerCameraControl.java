package com.hollowmaze.entity.player;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

/**
 * Controla la cámara en primera persona del personaje.
 *
 * Mantiene una perspectiva rectilínea estable y orienta la mirada
 * mediante una dirección y un vector vertical del mundo. Esto evita
 * acumular rotaciones Euler y evita que aparezca inclinación lateral.
 */
public final class PlayerCameraControl {

    private static final float MAX_PITCH = FastMath.DEG_TO_RAD * 85f;
    private static final float NEAR_CLIP_DISTANCE = 0.05f;

    /** Campo horizontal equivalente al área central de visión humana. */
    private static final float HORIZONTAL_FOV_DEGREES = 60f;

    private final Camera camera;
    private final PlayerCharacter player;

    private float yaw;
    private float pitch;
    private int configuredWidth;
    private int configuredHeight;

    public PlayerCameraControl(Camera camera, PlayerCharacter player) {
        if (camera == null) {
            throw new IllegalArgumentException("La cámara no puede ser null.");
        }
        if (player == null) {
            throw new IllegalArgumentException("El personaje no puede ser null.");
        }

        this.camera = camera;
        this.player = player;
        this.yaw = 0f;
        this.pitch = 0f;
        this.configuredWidth = -1;
        this.configuredHeight = -1;

        configurePerspective();
        update();
    }

    /** Configura un FOV horizontal moderado y conserva los planos near/far. */
    private void configurePerspective() {
        int width = camera.getWidth();
        int height = camera.getHeight();
        if (width <= 0 || height <= 0
                || (width == configuredWidth && height == configuredHeight)) {
            return;
        }

        float aspect = (float) width / (float) height;
        float verticalFov = (float) Math.toDegrees(
                2.0 * Math.atan(
                        Math.tan(Math.toRadians(HORIZONTAL_FOV_DEGREES * 0.5))
                                / aspect
                )
        );

        camera.setFrustumPerspective(
                verticalFov,
                aspect,
                NEAR_CLIP_DISTANCE,
                camera.getFrustumFar()
        );

        configuredWidth = width;
        configuredHeight = height;
    }

    /**
     * Aplica desplazamientos angulares. Yaw positivo mira hacia la derecha;
     * pitch positivo mira hacia abajo.
     */
    public void rotate(float yawDelta, float pitchDelta) {
        if (!Float.isFinite(yawDelta) || !Float.isFinite(pitchDelta)) {
            throw new IllegalArgumentException(
                    "Los desplazamientos angulares deben ser finitos."
            );
        }

        yaw = normalizeAngle(yaw + yawDelta);
        pitch = FastMath.clamp(pitch + pitchDelta, -MAX_PITCH, MAX_PITCH);
        update();
    }

    /** Sincroniza la cámara con los ojos del personaje y orienta su mirada. */
    public void update() {
        configurePerspective();
        camera.setLocation(player.getEyePosition());

        float cosPitch = FastMath.cos(pitch);
        Vector3f direction = new Vector3f(
                FastMath.sin(yaw) * cosPitch,
                -FastMath.sin(pitch),
                FastMath.cos(yaw) * cosPitch
        ).normalizeLocal();

        // El eje Y del mundo permanece vertical: no se introduce roll.
        camera.lookAtDirection(direction, Vector3f.UNIT_Y);
    }

    public void resetOrientation() {
        yaw = 0f;
        pitch = 0f;
        update();
    }

    private float normalizeAngle(float angle) {
        float normalized = angle % FastMath.TWO_PI;
        return normalized < 0f ? normalized + FastMath.TWO_PI : normalized;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public Camera getCamera() {
        return camera;
    }

    public PlayerCharacter getPlayer() {
        return player;
    }

    public float getNearClipDistance() {
        return NEAR_CLIP_DISTANCE;
    }

    public float getHorizontalFovDegrees() {
        return HORIZONTAL_FOV_DEGREES;
    }
}
