
package com.hollowmaze.world.door;

import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;

import java.util.Objects;

/**
 * Sincroniza la rotación visual de una puerta con su progreso lógico.
 *
 * No actualiza DoorController ni administra colisiones.
 * La actualización temporal pertenece al sistema de puertas.
 *
 * El Node recibido debe representar el pivote de las bisagras.
 * La geometría de la hoja debe estar colocada como hija del pivote.
 */
public final class DoorVisualController {

    private static final float MIN_AXIS_LENGTH_SQUARED = 0.000001f;

    private final DoorController doorController;
    private final Node hingeNode;

    private final Quaternion closedRotation;
    private final Vector3f localRotationAxis;

    private final float openAngleDegrees;

    /**
     * Construye el sincronizador visual.
     *
     * La rotación inicial del pivote se considera la posición cerrada.
     *
     * @param doorController controlador lógico de la puerta
     * @param hingeNode pivote visual de las bisagras
     * @param localRotationAxis eje local de rotación
     * @param openAngleDegrees ángulo final de apertura, entre -180 y 180
     */
    public DoorVisualController(
            DoorController doorController,
            Node hingeNode,
            Vector3f localRotationAxis,
            float openAngleDegrees
    ) {
        this.doorController = Objects.requireNonNull(
                doorController,
                "DoorController cannot be null"
        );

        this.hingeNode = Objects.requireNonNull(
                hingeNode,
                "Hinge node cannot be null"
        );

        validateRotationAxis(localRotationAxis);
        validateOpenAngle(openAngleDegrees);

        this.localRotationAxis = localRotationAxis.clone()
                .normalizeLocal();

        this.openAngleDegrees = openAngleDegrees;

        this.closedRotation = hingeNode.getLocalRotation().clone();
    }

    /**
     * Sincroniza la rotación visual con el progreso lógico actual.
     *
     * Debe llamarse después de actualizar DoorSystem.
     */
    public void synchronize() {

        float progress = doorController.getOpenProgress();

        Quaternion animationRotation = new Quaternion()
                .fromAngleAxis(
                        (float) Math.toRadians(
                                openAngleDegrees * progress
                        ),
                        localRotationAxis
                );

        Quaternion visualRotation = closedRotation.clone()
                .multLocal(animationRotation);

        hingeNode.setLocalRotation(visualRotation);
    }

    private static void validateRotationAxis(Vector3f axis) {

        Objects.requireNonNull(
                axis,
                "Rotation axis cannot be null"
        );

        if (!Float.isFinite(axis.x)
                || !Float.isFinite(axis.y)
                || !Float.isFinite(axis.z)) {

            throw new IllegalArgumentException(
                    "El eje de rotación debe contener coordenadas finitas."
            );
        }

        float lengthSquared = axis.lengthSquared();

        if (!Float.isFinite(lengthSquared)
                || lengthSquared <= MIN_AXIS_LENGTH_SQUARED) {

            throw new IllegalArgumentException(
                    "El eje de rotación no puede ser cero."
            );
        }
    }

    private static void validateOpenAngle(float angleDegrees) {

        if (!Float.isFinite(angleDegrees)
                || angleDegrees == 0f
                || Math.abs(angleDegrees) > 180f) {

            throw new IllegalArgumentException(
                    "El ángulo debe ser finito, distinto de cero "
                            + "y no superar 180 grados."
            );
        }
    }
}
