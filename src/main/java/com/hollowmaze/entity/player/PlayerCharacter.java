
package com.hollowmaze.entity.player;

import com.jme3.math.Vector3f;
import com.jme3.scene.Node;

/**
 * Representa al personaje principal dentro del mundo 3D.
 *
 * Mantiene su nodo espacial y sus dimensiones básicas.
 * No controla el movimiento ni la cámara.
 */
public final class PlayerCharacter {

    private static final float DEFAULT_HEIGHT = 1.80f;
    private static final float DEFAULT_RADIUS = 0.30f;
    private static final float DEFAULT_EYE_HEIGHT = 1.62f;

    private final Node node;

    private final float height;
    private final float radius;
    private final float eyeHeight;

    /**
     * Crea al personaje con las dimensiones predeterminadas.
     *
     * @param initialPosition posición inicial en el mundo 3D
     */
    public PlayerCharacter(Vector3f initialPosition) {
        this(
                initialPosition,
                DEFAULT_HEIGHT,
                DEFAULT_RADIUS,
                DEFAULT_EYE_HEIGHT
        );
    }

    /**
     * Crea al personaje con dimensiones configurables.
     *
     * @param initialPosition posición inicial
     * @param height altura total
     * @param radius radio horizontal
     * @param eyeHeight altura de los ojos respecto al suelo
     */
    public PlayerCharacter(
            Vector3f initialPosition,
            float height,
            float radius,
            float eyeHeight
    ) {
        validatePosition(initialPosition);
        validateDimensions(height, radius, eyeHeight);

        this.height = height;
        this.radius = radius;
        this.eyeHeight = eyeHeight;

        this.node = new Node("PlayerCharacter");
        this.node.setLocalTranslation(initialPosition.clone());
    }

    /**
     * Obtiene el nodo espacial del personaje.
     *
     * Este nodo podrá incorporarse al escenario 3D
     * y utilizarse como referencia para la cámara.
     */
    public Node getNode() {
        return node;
    }

    /**
     * Obtiene una copia de la posición actual.
     */
    public Vector3f getPosition() {
        return node.getLocalTranslation().clone();
    }

    /**
     * Establece la posición del personaje.
     *
     * @param position nueva posición
     */
    public void setPosition(Vector3f position) {
        validatePosition(position);
        node.setLocalTranslation(position.clone());
    }

    /**
     * Obtiene la posición local de los ojos del personaje.
     */
    public Vector3f getEyePosition() {
        Vector3f eyePosition = getPosition();
        eyePosition.y += eyeHeight;

        return eyePosition;
    }

    public float getHeight() {
        return height;
    }

    public float getRadius() {
        return radius;
    }

    public float getEyeHeight() {
        return eyeHeight;
    }

    private void validatePosition(Vector3f position) {
        if (position == null) {
            throw new IllegalArgumentException(
                    "La posición inicial no puede ser null."
            );
        }

        if (!Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {
            throw new IllegalArgumentException(
                    "La posición debe contener coordenadas finitas."
            );
        }
    }

    private void validateDimensions(
            float height,
            float radius,
            float eyeHeight
    ) {
        if (!Float.isFinite(height)
                || !Float.isFinite(radius)
                || !Float.isFinite(eyeHeight)) {
            throw new IllegalArgumentException(
                    "Las dimensiones del personaje deben ser finitas."
            );
        }

        if (height <= 0 || radius <= 0) {
            throw new IllegalArgumentException(
                    "La altura y el radio deben ser mayores que cero."
            );
        }

        if (eyeHeight <= 0 || eyeHeight > height) {
            throw new IllegalArgumentException(
                    "La altura de los ojos debe estar dentro de la altura del personaje."
            );
        }
    }
}
