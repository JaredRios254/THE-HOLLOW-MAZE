package com.hollowmaze.world;

/**
 * Volumen rectangular de colisión sobre el plano XZ.
 *
 * Las dimensiones representan las semiextensiones desde el centro.
 */
public record CollisionBox(
        String id,
        CollisionMode mode,
        float centerX,
        float centerZ,
        float halfWidth,
        float halfDepth
) {
    public CollisionBox {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador de colisión es obligatorio.");
        }
        if (mode == null) {
            throw new IllegalArgumentException("El modo de colisión es obligatorio.");
        }
        if (!Float.isFinite(centerX) || !Float.isFinite(centerZ)
                || !Float.isFinite(halfWidth) || !Float.isFinite(halfDepth)
                || halfWidth <= 0f || halfDepth <= 0f) {
            throw new IllegalArgumentException("Las dimensiones y la posición deben ser válidas.");
        }
    }

    /**
     * Comprueba el solapamiento entre el círculo del jugador y este rectángulo.
     */
    public boolean overlapsCircle(float x, float z, float radius) {
        if (mode == CollisionMode.PASS_THROUGH) {
            return false;
        }
        float nearestX = Math.max(centerX - halfWidth,
                Math.min(x, centerX + halfWidth));
        float nearestZ = Math.max(centerZ - halfDepth,
                Math.min(z, centerZ + halfDepth));
        float dx = x - nearestX;
        float dz = z - nearestZ;
        return dx * dx + dz * dz < radius * radius;
    }
}
