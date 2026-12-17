
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;

import java.util.Objects;

/**
 * Comprueba si una entidad circular puede ocupar una posición
 * del escenario sin intersectar paredes ni volúmenes sólidos.
 */
final class GridOccupancy {

    private static final float EPSILON = 0.000001f;

    private GridOccupancy() {
    }

    static boolean canOccupy(
            GameMap map,
            CollisionWorld collisionWorld,
            float x,
            float z,
            float radius
    ) {
        Objects.requireNonNull(map, "GameMap cannot be null");
        Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null"
        );

        if (!Float.isFinite(x)
                || !Float.isFinite(z)
                || !Float.isFinite(radius)
                || radius <= 0f) {
            return false;
        }

        if (x - radius < 0f
                || z - radius < 0f
                || x + radius > map.getWidth()
                || z + radius > map.getHeight()) {
            return false;
        }

        int minX = Math.max(
                0,
                (int) Math.floor(x - radius)
        );

        int maxX = Math.min(
                map.getWidth() - 1,
                (int) Math.floor(x + radius)
        );

        int minZ = Math.max(
                0,
                (int) Math.floor(z - radius)
        );

        int maxZ = Math.min(
                map.getHeight() - 1,
                (int) Math.floor(z + radius)
        );

        float radiusSquared = radius * radius;

        for (int tileZ = minZ; tileZ <= maxZ; tileZ++) {
            for (int tileX = minX; tileX <= maxX; tileX++) {

                if (map.getTile(tileX, tileZ) != '#') {
                    continue;
                }

                float closestX = clamp(
                        x,
                        tileX,
                        tileX + 1f
                );

                float closestZ = clamp(
                        z,
                        tileZ,
                        tileZ + 1f
                );

                float dx = x - closestX;
                float dz = z - closestZ;

                float distanceSquared = dx * dx + dz * dz;

                if (distanceSquared < radiusSquared - EPSILON) {
                    return false;
                }
            }
        }

        return collisionWorld.canOccupy(
                x,
                z,
                radius
        );
    }

    private static float clamp(
            float value,
            float minimum,
            float maximum
    ) {
        return Math.max(
                minimum,
                Math.min(value, maximum)
        );
    }
}
