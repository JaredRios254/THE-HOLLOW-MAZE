
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class DoorRouteProbe {

    private final GameMap map;

    private final CollisionWorld collisionWorld;

    public DoorRouteProbe(
            GameMap map,
            CollisionWorld collisionWorld
    ) {
        this.map = Objects.requireNonNull(
                map,
                "GameMap cannot be null."
        );

        this.collisionWorld = Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null."
        );
    }

    /**
     * Calcula una ruta ignorando exclusivamente la colisión indicada.
     *
     * El mundo original permanece intacto.
     *
     * @throws IllegalArgumentException si el identificador no existe.
     */
    public Optional<List<Vector3f>> findPathIgnoringDoor(
            Vector3f startPosition,
            Vector3f targetPosition,
            float collisionRadius,
            String doorCollisionId
    ) {
        validateCollisionId(doorCollisionId);

        CollisionBox ignoredBox = collisionWorld.get(doorCollisionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la colisión: " + doorCollisionId
                ));

        CollisionWorld temporaryWorld = copyWorldIgnoring(
                Set.of(ignoredBox.id())
        );

        return new GridPathfinder(
                map,
                temporaryWorld
        ).findPath(
                startPosition,
                targetPosition,
                collisionRadius
        );
    }

    /**
     * Comprueba si existe una ruta al ignorar una puerta concreta.
     */
    public boolean hasPathIgnoringDoor(
            Vector3f startPosition,
            Vector3f targetPosition,
            float collisionRadius,
            String doorCollisionId
    ) {
        return findPathIgnoringDoor(
                startPosition,
                targetPosition,
                collisionRadius,
                doorCollisionId
        ).isPresent();
    }

    /**
     * Identifica la primera puerta que debe abrirse para avanzar.
     *
     * Primero comprueba si ya existe una ruta normal.
     *
     * Si no existe, crea un mundo temporal que excluye las puertas
     * candidatas, conservando todos los demás obstáculos.
     *
     * Después utiliza una planificación A* ponderada para encontrar
     * el recorrido con menor costo estimado de desplazamiento y apertura.
     *
     * Devuelve únicamente la primera puerta que bloquea ese recorrido.
     * Las siguientes se evaluarán cuando la primera esté abierta.
     *
     * El CollisionWorld original nunca se modifica.
     *
     * @return identificador de la primera puerta del recorrido,
     *         o Optional.empty si no existe una ruta útil.
     */
    public Optional<String> findBlockingDoor(
            Vector3f startPosition,
            Vector3f targetPosition,
            float collisionRadius,
            Collection<String> doorCollisionIds
    ) {
        Objects.requireNonNull(
                doorCollisionIds,
                "La colección de puertas no puede ser null."
        );

        List<String> candidates = validateCandidates(
                doorCollisionIds
        );

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        /*
         * Si ya existe una ruta normal, ninguna puerta necesita abrirse.
         */
        Optional<List<Vector3f>> normalPath =
                new GridPathfinder(
                        map,
                        collisionWorld
                ).findPath(
                        startPosition,
                        targetPosition,
                        collisionRadius
                );

        if (normalPath.isPresent()) {
            return Optional.empty();
        }

        List<CollisionBox> candidateBoxes = new ArrayList<>();

        for (String id : candidates) {

            CollisionBox box = collisionWorld.get(id)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe la colisión de puerta: " + id
                    ));

            candidateBoxes.add(box);
        }

        Set<String> ignoredIds = new HashSet<>(candidates);

        CollisionWorld traversableWorld = copyWorldIgnoring(
                ignoredIds
        );

        /*
         * Comprobación rápida:
         * si ni siquiera ignorando todas las puertas existe una ruta,
         * el bloqueo procede de otros obstáculos o de la estructura.
         */
        Optional<List<Vector3f>> potentialPath =
                new GridPathfinder(
                        map,
                        traversableWorld
                ).findPath(
                        startPosition,
                        targetPosition,
                        collisionRadius
                );

        if (potentialPath.isEmpty()) {
            return Optional.empty();
        }

        /*
         * La búsqueda ponderada selecciona el recorrido y devuelve
         * únicamente la primera puerta que lo bloquea.
         */
        DoorAwareGridPathfinder planner =
                new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        candidateBoxes
                );

        return planner.findFirstBlockingDoor(
                startPosition,
                targetPosition,
                collisionRadius
        );
    }

    /**
     * Crea un mundo temporal copiando todas las colisiones,
     * excepto las que aparecen en ignoredIds.
     */
    private CollisionWorld copyWorldIgnoring(
            Collection<String> ignoredIds
    ) {
        Set<String> ignored = new HashSet<>(ignoredIds);

        CollisionWorld temporaryWorld = new CollisionWorld();

        for (CollisionBox box : collisionWorld.getBoxes()) {

            if (!ignored.contains(box.id())) {
                temporaryWorld.register(box);
            }
        }

        return temporaryWorld;
    }

    /**
     * Valida los candidatos, descarta duplicados y ordena
     * sus identificadores para mantener un resultado determinista.
     */
    private List<String> validateCandidates(
            Collection<String> doorCollisionIds
    ) {
        Set<String> uniqueIds = new HashSet<>();

        List<String> candidates = new ArrayList<>();

        for (String id : doorCollisionIds) {

            validateCollisionId(id);

            if (!uniqueIds.add(id)) {
                continue;
            }

            if (collisionWorld.get(id).isEmpty()) {
                throw new IllegalArgumentException(
                        "No existe la colisión de puerta: " + id
                );
            }

            candidates.add(id);
        }

        candidates.sort(Comparator.naturalOrder());

        return candidates;
    }

    private static void validateCollisionId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador de colisión es obligatorio."
            );
        }
    }
}
