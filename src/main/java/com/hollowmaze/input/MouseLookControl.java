package com.hollowmaze.input;

import com.hollowmaze.entity.player.PlayerCameraControl;
import com.jme3.input.InputManager;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.MouseAxisTrigger;

/**
 * Traduce el movimiento del ratón a rotaciones
 * de la cámara en primera persona.
 *
 * No controla el cursor ni el movimiento del personaje.
 */
public final class MouseLookControl implements AnalogListener {

    public static final String MAPPING_PREFIX =
            "hollowmaze.mouse.look.";

    public static final String LOOK_LEFT =
            MAPPING_PREFIX + "left";

    public static final String LOOK_RIGHT =
            MAPPING_PREFIX + "right";

    public static final String LOOK_UP =
            MAPPING_PREFIX + "up";

    public static final String LOOK_DOWN =
            MAPPING_PREFIX + "down";

    private static final String[] MAPPINGS = {
            LOOK_LEFT,
            LOOK_RIGHT,
            LOOK_UP,
            LOOK_DOWN
    };

    /**
     * Sensibilidad angular inicial. El valor 1.0 reduce el giro respecto
     * al ajuste anterior y evita que desplazamientos amplios del ratón
     * produzcan rotaciones excesivas.
     */
    private static final float DEFAULT_SENSITIVITY = 1.0f;

    private final InputManager inputManager;
    private final PlayerCameraControl cameraControl;

    private float sensitivity;
    private boolean enabled;
    private boolean destroyed;

    public MouseLookControl(
            InputManager inputManager,
            PlayerCameraControl cameraControl
    ) {
        if (inputManager == null) {
            throw new IllegalArgumentException(
                    "El InputManager no puede ser null."
            );
        }

        if (cameraControl == null) {
            throw new IllegalArgumentException(
                    "El controlador de cámara no puede ser null."
            );
        }

        this.inputManager = inputManager;
        this.cameraControl = cameraControl;
        this.sensitivity = DEFAULT_SENSITIVITY;

        validateMappings();
        registerMappings();

        inputManager.addListener(this, MAPPINGS);

        enabled = true;
    }

    private void validateMappings() {

        for (String mapping : MAPPINGS) {

            if (inputManager.hasMapping(mapping)) {
                throw new IllegalStateException(
                        "Ya existe la asociación de mouse: " + mapping
                );
            }
        }
    }

    private void registerMappings() {

        inputManager.addMapping(
                LOOK_LEFT,
                new MouseAxisTrigger(
                        MouseInput.AXIS_X,
                        true
                )
        );

        inputManager.addMapping(
                LOOK_RIGHT,
                new MouseAxisTrigger(
                        MouseInput.AXIS_X,
                        false
                )
        );

        inputManager.addMapping(
                LOOK_UP,
                new MouseAxisTrigger(
                        MouseInput.AXIS_Y,
                        false
                )
        );

        inputManager.addMapping(
                LOOK_DOWN,
                new MouseAxisTrigger(
                        MouseInput.AXIS_Y,
                        true
                )
        );
    }

    @Override
    public void onAnalog(
            String name,
            float value,
            float tpf
    ) {

        if (!enabled || destroyed || value <= 0f) {
            return;
        }

        if (!Float.isFinite(value)) {
            return;
        }

        float rotation = value * sensitivity;

        switch (name) {

            // En la configuración actual de la cámara, el sentido horizontal
            // del yaw debe invertirse respecto al desplazamiento físico del mouse.
            case LOOK_LEFT ->
                    cameraControl.rotate(rotation, 0f);

            case LOOK_RIGHT ->
                    cameraControl.rotate(-rotation, 0f);

            case LOOK_UP ->
                    cameraControl.rotate(0f, -rotation);

            case LOOK_DOWN ->
                    cameraControl.rotate(0f, rotation);

            default -> {
                // Ignorar asociaciones ajenas al controlador.
            }
        }
    }

    /**
     * Activa o desactiva la recepción del movimiento del mouse.
     */
    public void setEnabled(boolean enabled) {

        if (destroyed) {
            return;
        }

        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled && !destroyed;
    }

    /**
     * Modifica la sensibilidad del mouse.
     *
     * @param sensitivity sensibilidad positiva y finita
     */
    public void setSensitivity(float sensitivity) {

        if (!Float.isFinite(sensitivity) || sensitivity <= 0f) {
            throw new IllegalArgumentException(
                    "La sensibilidad debe ser positiva y finita."
            );
        }

        this.sensitivity = sensitivity;
    }

    public float getSensitivity() {
        return sensitivity;
    }

    /**
     * Libera las asociaciones y el listener.
     */
    public void destroy() {

        if (destroyed) {
            return;
        }

        enabled = false;

        inputManager.removeListener(this);

        for (String mapping : MAPPINGS) {

            if (inputManager.hasMapping(mapping)) {
                inputManager.deleteMapping(mapping);
            }
        }

        destroyed = true;
    }

    public boolean isDestroyed() {
        return destroyed;
    }
}