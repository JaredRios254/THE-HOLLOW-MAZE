
package com.hollowmaze.world.door;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Administra puertas y sincroniza su estado con CollisionWorld.
 *
 * Una puerta solo deja de bloquear cuando alcanza OPEN.
 * Durante OPENING, CLOSING, CLOSED y LOCKED permanece sólida.
 */
public final class DoorSystem {

    private final CollisionWorld collisionWorld;
    private final Map<String, DoorEntry> doors = new LinkedHashMap<>();

    public DoorSystem(CollisionWorld collisionWorld) {
        this.collisionWorld = Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null"
        );
    }

    /**
     * Registra una puerta y su volumen físico.
     *
     * El identificador del DoorConfig debe coincidir con el de CollisionBox.
     * Si la colisión ya existe, debe ser exactamente la misma caja.
     */
    public void register(DoorController controller, CollisionBox collisionBox) {
        Objects.requireNonNull(controller, "DoorController cannot be null");
        Objects.requireNonNull(collisionBox, "CollisionBox cannot be null");

        String id = controller.getConfig().id();

        if (!id.equals(collisionBox.id())) {
            throw new IllegalArgumentException(
                    "El ID de la puerta debe coincidir con el de su colisión."
            );
        }

        if (collisionBox.mode() != CollisionMode.SOLID) {
            throw new IllegalArgumentException(
                    "La colisión de una puerta debe ser SOLID."
            );
        }

        if (doors.containsKey(id)) {
            throw new IllegalArgumentException(
                    "La puerta ya está registrada: " + id
            );
        }

        Optional<CollisionBox> existing = collisionWorld.get(id);

        if (existing.isPresent() && !existing.orElseThrow().equals(collisionBox)) {
            throw new IllegalArgumentException(
                    "Ya existe una colisión diferente con ID: " + id
            );
        }

        if (existing.isEmpty() && !controller.isOpen()) {
            collisionWorld.register(collisionBox);
        } else if (existing.isEmpty()) {
            // Una puerta registrada ya abierta no necesita bloquear.
        }

        doors.put(id, new DoorEntry(controller, collisionBox));
        synchronizeCollision(id);
    }

    /**
     * Actualiza todas las puertas y sincroniza sus colisiones.
     */
    public void update(float tpf) {
        if (!Float.isFinite(tpf) || tpf < 0f) {
            throw new IllegalArgumentException(
                    "El tiempo debe ser finito y no negativo."
            );
        }

        for (Map.Entry<String, DoorEntry> entry : doors.entrySet()) {
            entry.getValue().controller().update(tpf);
            synchronizeCollision(entry.getKey());
        }
    }

    public boolean requestOpen(String doorId) {
        DoorEntry entry = requireDoor(doorId);

        boolean accepted = entry.controller().requestOpen();
        synchronizeCollision(doorId);

        return accepted;
    }

    public boolean requestClose(String doorId) {
        DoorEntry entry = requireDoor(doorId);

        boolean accepted = entry.controller().requestClose();
        synchronizeCollision(doorId);

        return accepted;
    }

    public boolean unlock(String doorId) {
        DoorEntry entry = requireDoor(doorId);

        boolean unlocked = entry.controller().unlock();
        synchronizeCollision(doorId);

        return unlocked;
    }

    public Optional<DoorState> getState(String doorId) {
        DoorEntry entry = doors.get(doorId);

        return entry == null
                ? Optional.empty()
                : Optional.of(entry.controller().getState());
    }

    public Optional<DoorController> getController(String doorId) {
        DoorEntry entry = doors.get(doorId);

        return entry == null
                ? Optional.empty()
                : Optional.of(entry.controller());
    }

    public boolean isOpen(String doorId) {
        return getState(doorId)
                .filter(state -> state == DoorState.OPEN)
                .isPresent();
    }

    /**
     * Devuelve únicamente puertas que pueden recibir una solicitud
     * de apertura y cuya colisión sigue registrada.
     *
     * Las puertas LOCKED y OPEN quedan excluidas.
     */
    public List<String> getOpenableDoorCollisionIds() {
        List<String> result = new ArrayList<>();

        for (Map.Entry<String, DoorEntry> entry : doors.entrySet()) {
            DoorController controller = entry.getValue().controller();
            DoorState state = controller.getState();

            if (state != DoorState.LOCKED
                    && state != DoorState.OPEN
                    && collisionWorld.get(entry.getKey()).isPresent()) {
                result.add(entry.getKey());
            }
        }

        return List.copyOf(result);
    }

    public List<String> getDoorIds() {
        return List.copyOf(doors.keySet());
    }

    /**
     * Elimina del mundo únicamente las colisiones administradas
     * por este sistema.
     */
    public void clear() {
        for (Map.Entry<String, DoorEntry> entry : doors.entrySet()) {
            CollisionBox current = collisionWorld.get(entry.getKey())
                    .orElse(null);

            if (entry.getValue().collisionBox().equals(current)) {
                collisionWorld.remove(entry.getKey());
            }
        }

        doors.clear();
    }

    private void synchronizeCollision(String doorId) {
        DoorEntry entry = requireDoor(doorId);

        if (entry.controller().isOpen()) {
            collisionWorld.remove(doorId);
            return;
        }

        Optional<CollisionBox> current = collisionWorld.get(doorId);

        if (current.isEmpty()) {
            collisionWorld.register(entry.collisionBox());
            return;
        }

        if (!current.orElseThrow().equals(entry.collisionBox())) {
            throw new IllegalStateException(
                    "La colisión de la puerta fue modificada externamente: "
                            + doorId
            );
        }
    }

    private DoorEntry requireDoor(String doorId) {
        if (doorId == null || doorId.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador de puerta es obligatorio."
            );
        }

        DoorEntry entry = doors.get(doorId);

        if (entry == null) {
            throw new IllegalArgumentException(
                    "La puerta no está registrada: " + doorId
            );
        }

        return entry;
    }

    private record DoorEntry(
            DoorController controller,
            CollisionBox collisionBox
    ) {
    }
}
