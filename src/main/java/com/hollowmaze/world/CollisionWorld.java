package com.hollowmaze.world;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Registro de volúmenes físicos independientes de la geometría visual.
 *
 * Las paredes estructurales siguen resolviéndose mediante GameMap. Este
 * registro cubre mobiliario, objetos, puertas y elementos dinámicos.
 */
public final class CollisionWorld {

    private final Map<String, CollisionBox> boxes = new LinkedHashMap<>();

    public void register(CollisionBox box) {
        Objects.requireNonNull(box, "La caja de colisión no puede ser null.");
        if (boxes.putIfAbsent(box.id(), box) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un volumen de colisión con id: " + box.id()
            );
        }
    }

    public void registerBox(
            String id,
            CollisionMode mode,
            float centerX,
            float centerZ,
            float halfWidth,
            float halfDepth
    ) {
        register(new CollisionBox(
                id, mode, centerX, centerZ, halfWidth, halfDepth
        ));
    }

    public boolean remove(String id) {
        return id != null && boxes.remove(id) != null;
    }

    public Optional<CollisionBox> get(String id) {
        return Optional.ofNullable(boxes.get(id));
    }

    public boolean canOccupy(float x, float z, float radius) {
        if (!Float.isFinite(x) || !Float.isFinite(z)
                || !Float.isFinite(radius) || radius <= 0f) {
            return false;
        }
        for (CollisionBox box : boxes.values()) {
            if (box.overlapsCircle(x, z, radius)) {
                return false;
            }
        }
        return true;
    }

    public Collection<CollisionBox> getBoxes() {
        return Collections.unmodifiableCollection(boxes.values());
    }

    public int size() {
        return boxes.size();
    }

    public void clear() {
        boxes.clear();
    }
}
