package com.hollowmaze.systems.interaction;

import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Detecta el primer objeto interactuable visible desde el centro de la cámara.
 *
 * El sistema utiliza las colisiones de jMonkeyEngine sobre un nodo del mundo.
 * Cualquier geometría no registrada que aparezca antes del objetivo se trata
 * como un obstáculo y bloquea la selección. No ejecuta acciones ni controla UI.
 */
public final class InteractionSystem {

    public static final float DEFAULT_MAX_DETECTION_DISTANCE = 2.5f;

    private final Camera camera;
    private final Node collisionRoot;
    private final float maxDetectionDistance;
    private final Map<Spatial, InteractionTarget> targetsBySpatial =
            new IdentityHashMap<>();
    private final Map<String, InteractionTarget> targetsById =
            new LinkedHashMap<>();

    private InteractionTarget currentTarget;

    public InteractionSystem(Camera camera, Node collisionRoot) {
        this(camera, collisionRoot, DEFAULT_MAX_DETECTION_DISTANCE);
    }

    public InteractionSystem(
            Camera camera,
            Node collisionRoot,
            float maxDetectionDistance
    ) {
        this.camera = Objects.requireNonNull(camera, "La cámara no puede ser null.");
        this.collisionRoot = Objects.requireNonNull(
                collisionRoot,
                "El nodo de colisiones no puede ser null."
        );

        if (!Float.isFinite(maxDetectionDistance) || maxDetectionDistance <= 0f) {
            throw new IllegalArgumentException(
                    "La distancia máxima de detección debe ser positiva y finita."
            );
        }

        this.maxDetectionDistance = maxDetectionDistance;
    }

    /** Registra la geometría o nodo que representa un objeto interactuable. */
    public void registerTarget(Spatial spatial, Interactable interactable) {
        Objects.requireNonNull(spatial, "El Spatial no puede ser null.");
        validateInteractable(interactable);

        if (targetsBySpatial.containsKey(spatial)) {
            throw new IllegalArgumentException(
                    "El Spatial ya está registrado como objetivo interactuable."
            );
        }

        String id = interactable.getInteractionId();
        if (targetsById.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Ya existe un objetivo con el identificador: " + id
            );
        }

        InteractionTarget target = new InteractionTarget(spatial, interactable);
        targetsBySpatial.put(spatial, target);
        targetsById.put(id, target);
    }

    /** Elimina un objetivo registrado y lo deselecciona si estaba activo. */
    public boolean unregisterTarget(Spatial spatial) {
        if (spatial == null) {
            return false;
        }

        InteractionTarget removed = targetsBySpatial.remove(spatial);
        if (removed == null) {
            return false;
        }

        targetsById.remove(removed.getInteractionId());
        if (currentTarget == removed) {
            currentTarget = null;
        }
        return true;
    }

    /**
     * Actualiza la selección. Debe llamarse una vez por actualización del
     * estado de juego, después de actualizar la posición y orientación de cámara.
     */
    public void update() {
        currentTarget = null;

        Vector3f direction = camera.getDirection().clone();
        if (direction.lengthSquared() == 0f) {
            return;
        }
        direction.normalizeLocal();

        Ray ray = new Ray(camera.getLocation().clone(), direction);
        ray.setLimit(maxDetectionDistance);

        CollisionResults collisions = new CollisionResults();
        collisionRoot.collideWith(ray, collisions);

        // CollisionResults está ordenado por distancia ascendente.
        // El primer impacto no registrado es una superficie que bloquea visión.
        for (CollisionResult collision : collisions) {
            InteractionTarget target = findRegisteredTarget(collision.getGeometry());
            if (target == null) {
                return;
            }

            if (collision.getDistance() > target.getInteractionDistance()) {
                return;
            }

            if (hasAvailableAction(target.getInteractable())) {
                currentTarget = target;
            }
            return;
        }
    }

    private InteractionTarget findRegisteredTarget(Spatial hitSpatial) {
        Spatial current = hitSpatial;
        while (current != null && current != collisionRoot) {
            InteractionTarget target = targetsBySpatial.get(current);
            if (target != null) {
                return target;
            }
            current = current.getParent();
        }
        return null;
    }

    private boolean hasAvailableAction(Interactable interactable) {
        Set<InteractionAction> actions = interactable.getAvailableActions();
        if (actions == null || actions.isEmpty()) {
            return false;
        }

        for (InteractionAction action : actions) {
            if (action != null && interactable.canInteract(action)) {
                return true;
            }
        }
        return false;
    }

    private void validateInteractable(Interactable interactable) {
        Objects.requireNonNull(interactable, "El objeto interactuable no puede ser null.");

        String id = interactable.getInteractionId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador del objeto no puede estar vacío."
            );
        }

        String displayName = interactable.getDisplayName();
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre visible del objeto no puede estar vacío."
            );
        }

        float distance = interactable.getInteractionDistance();
        if (!Float.isFinite(distance) || distance <= 0f) {
            throw new IllegalArgumentException(
                    "La distancia de interacción debe ser positiva y finita."
            );
        }
        Objects.requireNonNull(
                interactable.getAvailableActions(),
                "Las acciones disponibles no pueden ser null."
        );
    }

    public Optional<InteractionTarget> getCurrentTarget() {
        return Optional.ofNullable(currentTarget);
    }

    public float getMaxDetectionDistance() {
        return maxDetectionDistance;
    }

    public int getRegisteredTargetCount() {
        return targetsBySpatial.size();
    }

    public Collection<InteractionTarget> getRegisteredTargets() {
        return Collections.unmodifiableCollection(targetsBySpatial.values());
    }

    public void clearCurrentTarget() {
        currentTarget = null;
    }

    public void clearTargets() {
        targetsBySpatial.clear();
        targetsById.clear();
        currentTarget = null;
    }
}
