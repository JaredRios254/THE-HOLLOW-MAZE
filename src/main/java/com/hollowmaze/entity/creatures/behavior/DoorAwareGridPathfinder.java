
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Busca rutas considerando el costo de atravesar puertas cerradas.
 *
 * Las colisiones de las puertas candidatas se consideran transitables
 * durante la planificación, pero cruzar su volumen añade un costo.
 *
 * Las paredes estructurales y los obstáculos restantes continúan
 * siendo bloqueos absolutos.
 *
 * Esta clase no modifica el mundo de colisiones ni abre puertas.
 */
final class DoorAwareGridPathfinder {

    private static final float STRAIGHT_COST = 1f;

    private static final float DIAGONAL_COST =
            (float) Math.sqrt(2f);

    private static final float DOOR_TRAVERSAL_COST = 8f;

    private static final float SEGMENT_MAX_STEP = 0.025f;

    private static final int[][] DIRECTIONS = {
            { 0, -1 },
            { 1,  0 },
            { 0,  1 },
            {-1,  0 },
            { 1, -1 },
            { 1,  1 },
            {-1,  1 },
            {-1, -1 }
    };

    private final GameMap map;

    private final CollisionWorld traversableWorld;

    private final List<DoorCollision> doors;

    DoorAwareGridPathfinder(
            GameMap map,
            CollisionWorld traversableWorld,
            Collection<CollisionBox> doorBoxes
    ) {
        this.map = Objects.requireNonNull(
                map,
                "GameMap cannot be null."
        );

        this.traversableWorld = Objects.requireNonNull(
                traversableWorld,
                "CollisionWorld cannot be null."
        );

        Objects.requireNonNull(
                doorBoxes,
                "La colección de puertas no puede ser null."
        );

        List<DoorCollision> registeredDoors = new ArrayList<>();

        Set<String> registeredIds = new HashSet<>();

        for (CollisionBox box : doorBoxes) {

            Objects.requireNonNull(
                    box,
                    "La colisión de una puerta no puede ser null."
            );

            if (box.id() == null || box.id().isBlank()) {
                throw new IllegalArgumentException(
                        "El identificador de puerta es obligatorio."
                );
            }

            if (!registeredIds.add(box.id())) {
                throw new IllegalArgumentException(
                        "Identificador de puerta duplicado: " + box.id()
                );
            }

            CollisionWorld doorWorld = new CollisionWorld();
            doorWorld.register(box);

            registeredDoors.add(
                    new DoorCollision(box.id(), doorWorld)
            );
        }

        registeredDoors.sort(
                Comparator.comparing(DoorCollision::id)
        );

        this.doors = List.copyOf(registeredDoors);
    }

    /**
     * Busca una ruta ponderada y devuelve la primera puerta
     * que bloquea físicamente el recorrido seleccionado.
     */
    Optional<String> findFirstBlockingDoor(
            Vector3f startPosition,
            Vector3f targetPosition,
            float collisionRadius
    ) {
        validatePosition(startPosition, "startPosition");
        validatePosition(targetPosition, "targetPosition");

        if (!Float.isFinite(collisionRadius)
                || collisionRadius <= 0f) {
            throw new IllegalArgumentException(
                    "El radio de colisión debe ser positivo y finito."
            );
        }

        int startX = (int) Math.floor(startPosition.x);
        int startZ = (int) Math.floor(startPosition.z);

        int targetX = (int) Math.floor(targetPosition.x);
        int targetZ = (int) Math.floor(targetPosition.z);

        if (!isInsideMap(startX, startZ)
                || !isInsideMap(targetX, targetZ)) {
            return Optional.empty();
        }

        if (!GridOccupancy.canOccupy(
                map,
                traversableWorld,
                startPosition.x,
                startPosition.z,
                collisionRadius
        )) {
            return Optional.empty();
        }

        Optional<List<Cell>> path = findWeightedPath(
                startPosition,
                startX,
                startZ,
                targetX,
                targetZ,
                collisionRadius
        );

        if (path.isEmpty()) {
            return Optional.empty();
        }

        return findFirstDoorOnPath(
                startPosition,
                path.get(),
                collisionRadius
        );
    }

    private Optional<List<Cell>> findWeightedPath(
            Vector3f startPosition,
            int startX,
            int startZ,
            int targetX,
            int targetZ,
            float collisionRadius
    ) {
        Cell destination = findNearestTraversableCell(
                targetX,
                targetZ,
                collisionRadius
        );

        if (destination == null) {
            return Optional.empty();
        }

        boolean startCellTraversable = isTraversable(
                startX,
                startZ,
                collisionRadius
        );

        if (startCellTraversable
                && startX == destination.x()
                && startZ == destination.z()) {
            return Optional.of(List.of());
        }

        List<Cell> initialCells = findReachableInitialCells(
                startPosition,
                startX,
                startZ,
                collisionRadius,
                startCellTraversable
        );

        if (initialCells.isEmpty()) {
            return Optional.empty();
        }

        return search(
                initialCells,
                destination.x(),
                destination.z(),
                startPosition,
                collisionRadius
        );
    }

    /**
     * Determina desde qué centros de celda puede comenzar A*.
     *
     * Se conserva el comportamiento de GridPathfinder, utilizando
     * el mundo temporal que excluye las puertas candidatas.
     */
    private List<Cell> findReachableInitialCells(
            Vector3f startPosition,
            int startX,
            int startZ,
            float collisionRadius,
            boolean startCellTraversable
    ) {
        List<Cell> initialCells = new ArrayList<>();

        if (startCellTraversable
                && hasClearSegment(
                        startPosition,
                        cellCenter(startX, startZ),
                        collisionRadius
                )) {
            initialCells.add(new Cell(startX, startZ));
            return initialCells;
        }

        for (int[] direction : DIRECTIONS) {

            int nextX = startX + direction[0];
            int nextZ = startZ + direction[1];

            if (!isTraversable(
                    nextX,
                    nextZ,
                    collisionRadius
            )) {
                continue;
            }

            boolean diagonal =
                    direction[0] != 0 && direction[1] != 0;

            if (diagonal
                    && (!isTraversable(
                            startX + direction[0],
                            startZ,
                            collisionRadius
                    ) || !isTraversable(
                            startX,
                            startZ + direction[1],
                            collisionRadius
                    ))) {
                continue;
            }

            Vector3f candidate = cellCenter(nextX, nextZ);

            if (hasClearSegment(
                    startPosition,
                    candidate,
                    collisionRadius
            )) {
                initialCells.add(new Cell(nextX, nextZ));
            }
        }

        return initialCells;
    }

    /**
     * Comprueba la conexión inicial contra paredes y obstáculos
     * no relacionados con las puertas candidatas.
     */
    private boolean hasClearSegment(
            Vector3f start,
            Vector3f end,
            float collisionRadius
    ) {
        float dx = end.x - start.x;
        float dz = end.z - start.z;

        float distance = (float) Math.sqrt(
                dx * dx + dz * dz
        );

        int steps = Math.max(
                1,
                (int) Math.ceil(distance / SEGMENT_MAX_STEP)
        );

        for (int i = 0; i <= steps; i++) {

            float interpolation = (float) i / steps;

            float x = start.x + dx * interpolation;
            float z = start.z + dz * interpolation;

            if (!GridOccupancy.canOccupy(
                    map,
                    traversableWorld,
                    x,
                    z,
                    collisionRadius
            )) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ejecuta A* ponderado.
     *
     * El costo de una puerta se calcula cuando el segmento entre
     * dos centros de celda cruza su volumen. No depende de que el
     * centro de alguna celda quede dentro de la colisión.
     */
    private Optional<List<Cell>> search(
            List<Cell> initialCells,
            int targetX,
            int targetZ,
            Vector3f startPosition,
            float collisionRadius
    ) {
        int width = map.getWidth();
        int height = map.getHeight();

        float[][] scores = new float[height][width];

        for (float[] row : scores) {
            Arrays.fill(row, Float.POSITIVE_INFINITY);
        }

        boolean[][] closed = new boolean[height][width];

        Cell[][] previous = new Cell[height][width];

        PriorityQueue<SearchNode> open = new PriorityQueue<>(
                Comparator
                        .comparingDouble(SearchNode::estimatedTotalCost)
                        .thenComparingDouble(SearchNode::costFromStart)
                        .thenComparingInt(SearchNode::z)
                        .thenComparingInt(SearchNode::x)
        );

        for (Cell initial : initialCells) {

            Vector3f center = cellCenter(
                    initial.x(),
                    initial.z()
            );

            float dx = center.x - startPosition.x;
            float dz = center.z - startPosition.z;

            float initialCost = (float) Math.sqrt(
                    dx * dx + dz * dz
            );

            Set<String> initialDoors = collectDoorsOnSegment(
                    startPosition,
                    center,
                    collisionRadius
            );

            initialCost += initialDoors.size()
                    * DOOR_TRAVERSAL_COST;

            if (initialCost >= scores[initial.z()][initial.x()]) {
                continue;
            }

            scores[initial.z()][initial.x()] = initialCost;

            float estimatedTotalCost = initialCost
                    + heuristic(
                            initial.x(),
                            initial.z(),
                            targetX,
                            targetZ
                    );

            open.add(new SearchNode(
                    initial.x(),
                    initial.z(),
                    estimatedTotalCost,
                    initialCost
            ));
        }

        while (!open.isEmpty()) {

            SearchNode current = open.poll();

            int x = current.x();
            int z = current.z();

            if (closed[z][x]) {
                continue;
            }

            if (current.costFromStart() > scores[z][x]) {
                continue;
            }

            if (x == targetX && z == targetZ) {
                return Optional.of(
                        reconstructPath(
                                previous,
                                targetX,
                                targetZ
                        )
                );
            }

            closed[z][x] = true;

            Vector3f currentCenter = cellCenter(x, z);

            Set<String> doorsAtCurrentPosition =
                    collectDoorsAtPosition(
                            currentCenter.x,
                            currentCenter.z,
                            collisionRadius
                    );

            for (int[] direction : DIRECTIONS) {

                int nextX = x + direction[0];
                int nextZ = z + direction[1];

                if (!isTraversable(
                        nextX,
                        nextZ,
                        collisionRadius
                ) || closed[nextZ][nextX]) {
                    continue;
                }

                boolean diagonal =
                        direction[0] != 0 && direction[1] != 0;

                if (diagonal
                        && (!isTraversable(
                                x + direction[0],
                                z,
                                collisionRadius
                        ) || !isTraversable(
                                x,
                                z + direction[1],
                                collisionRadius
                        ))) {
                    continue;
                }

                Vector3f nextCenter = cellCenter(
                        nextX,
                        nextZ
                );

                float movementCost = diagonal
                        ? DIAGONAL_COST
                        : STRAIGHT_COST;

                Set<String> doorsCrossed = collectDoorsOnSegment(
                        currentCenter,
                        nextCenter,
                        collisionRadius
                );

                float doorCost = calculateDoorEntryCost(
                        doorsAtCurrentPosition,
                        doorsCrossed
                );

                float tentativeScore =
                        scores[z][x]
                                + movementCost
                                + doorCost;

                if (tentativeScore >= scores[nextZ][nextX]) {
                    continue;
                }

                scores[nextZ][nextX] = tentativeScore;

                previous[nextZ][nextX] = new Cell(x, z);

                float estimatedTotalCost = tentativeScore
                        + heuristic(
                                nextX,
                                nextZ,
                                targetX,
                                targetZ
                        );

                open.add(new SearchNode(
                        nextX,
                        nextZ,
                        estimatedTotalCost,
                        tentativeScore
                ));
            }
        }

        return Optional.empty();
    }

    /**
     * Cuenta las puertas cruzadas por el segmento, excepto aquellas
     * cuyo volumen ya contiene la posición inicial del segmento.
     *
     * Esto evita volver a cobrar por cada paso mientras la entidad
     * permanece dentro del volumen de una misma puerta.
     */
    private float calculateDoorEntryCost(
            Set<String> doorsAtStart,
            Set<String> doorsCrossed
    ) {
        int newlyEnteredDoors = 0;

        for (String doorId : doorsCrossed) {
            if (!doorsAtStart.contains(doorId)) {
                newlyEnteredDoors++;
            }
        }

        return newlyEnteredDoors * DOOR_TRAVERSAL_COST;
    }

    /**
     * Obtiene las puertas cuyo volumen intersecta una posición circular.
     */
    private Set<String> collectDoorsAtPosition(
            float x,
            float z,
            float collisionRadius
    ) {
        Set<String> encountered = new HashSet<>();

        for (DoorCollision door : doors) {

            if (!door.collisionWorld().canOccupy(
                    x,
                    z,
                    collisionRadius
            )) {
                encountered.add(door.id());
            }
        }

        return encountered;
    }

    /**
     * Obtiene las puertas cuyo volumen intersecta físicamente
     * el segmento muestreado.
     */
    private Set<String> collectDoorsOnSegment(
            Vector3f start,
            Vector3f end,
            float collisionRadius
    ) {
        Set<String> encountered = new HashSet<>();

        float dx = end.x - start.x;
        float dz = end.z - start.z;

        float distance = (float) Math.sqrt(
                dx * dx + dz * dz
        );

        int steps = Math.max(
                1,
                (int) Math.ceil(distance / SEGMENT_MAX_STEP)
        );

        for (int i = 0; i <= steps; i++) {

            float interpolation = (float) i / steps;

            float x = start.x + dx * interpolation;
            float z = start.z + dz * interpolation;

            for (DoorCollision door : doors) {

                if (!door.collisionWorld().canOccupy(
                        x,
                        z,
                        collisionRadius
                )) {
                    encountered.add(door.id());
                }
            }
        }

        return encountered;
    }

    /**
     * Busca la celda transitable más cercana al destino.
     *
     * Las puertas candidatas no bloquean esta búsqueda, pero los
     * obstáculos normales sí.
     */
    private Cell findNearestTraversableCell(
            int targetX,
            int targetZ,
            float collisionRadius
    ) {
        boolean[][] visited = new boolean[
                map.getHeight()
        ][
                map.getWidth()
        ];

        ArrayDeque<Cell> queue = new ArrayDeque<>();

        Cell target = new Cell(targetX, targetZ);

        queue.add(target);
        visited[targetZ][targetX] = true;

        while (!queue.isEmpty()) {

            Cell current = queue.removeFirst();

            if (isTraversable(
                    current.x(),
                    current.z(),
                    collisionRadius
            )) {
                return current;
            }

            for (int[] direction : DIRECTIONS) {

                int nextX = current.x() + direction[0];
                int nextZ = current.z() + direction[1];

                if (!isInsideMap(nextX, nextZ)
                        || visited[nextZ][nextX]) {
                    continue;
                }

                visited[nextZ][nextX] = true;

                queue.addLast(new Cell(nextX, nextZ));
            }
        }

        return null;
    }

    private List<Cell> reconstructPath(
            Cell[][] previous,
            int targetX,
            int targetZ
    ) {
        List<Cell> reversed = new ArrayList<>();

        int x = targetX;
        int z = targetZ;

        while (true) {

            reversed.add(new Cell(x, z));

            Cell parent = previous[z][x];

            if (parent == null) {
                break;
            }

            x = parent.x();
            z = parent.z();
        }

        List<Cell> path = new ArrayList<>(reversed.size());

        for (int i = reversed.size() - 1; i >= 0; i--) {
            path.add(reversed.get(i));
        }

        return path;
    }

    /**
     * Revisa los segmentos en orden de recorrido y devuelve la primera
     * puerta que realmente intersecta el movimiento.
     *
     * El muestreo exterior garantiza que se priorice la puerta más
     * cercana en el sentido del desplazamiento, no el orden de IDs.
     */
    private Optional<String> findFirstDoorOnPath(
            Vector3f startPosition,
            List<Cell> path,
            float collisionRadius
    ) {
        Vector3f previous = startPosition.clone();

        for (Cell cell : path) {

            Vector3f next = cellCenter(
                    cell.x(),
                    cell.z()
            );

            float dx = next.x - previous.x;
            float dz = next.z - previous.z;

            float distance = (float) Math.sqrt(
                    dx * dx + dz * dz
            );

            int steps = Math.max(
                    1,
                    (int) Math.ceil(distance / SEGMENT_MAX_STEP)
            );

            for (int i = 0; i <= steps; i++) {

                float interpolation = (float) i / steps;

                float x = previous.x + dx * interpolation;
                float z = previous.z + dz * interpolation;

                for (DoorCollision door : doors) {

                    if (!door.collisionWorld().canOccupy(
                            x,
                            z,
                            collisionRadius
                    )) {
                        return Optional.of(door.id());
                    }
                }
            }

            previous = next;
        }

        return Optional.empty();
    }

    private Vector3f cellCenter(int x, int z) {
        return new Vector3f(
                x + 0.5f,
                0f,
                z + 0.5f
        );
    }

    private boolean isTraversable(
            int x,
            int z,
            float collisionRadius
    ) {
        if (!isInsideMap(x, z)) {
            return false;
        }

        if (!map.isWalkable(
                x + 0.5d,
                z + 0.5d
        )) {
            return false;
        }

        return traversableWorld.canOccupy(
                x + 0.5f,
                z + 0.5f,
                collisionRadius
        );
    }

    private boolean isInsideMap(int x, int z) {
        return x >= 0
                && z >= 0
                && x < map.getWidth()
                && z < map.getHeight();
    }

    private float heuristic(
            int x,
            int z,
            int targetX,
            int targetZ
    ) {
        int dx = Math.abs(targetX - x);
        int dz = Math.abs(targetZ - z);

        int diagonalSteps = Math.min(dx, dz);
        int straightSteps = Math.max(dx, dz) - diagonalSteps;

        return diagonalSteps * DIAGONAL_COST
                + straightSteps * STRAIGHT_COST;
    }

    private void validatePosition(
            Vector3f position,
            String name
    ) {
        Objects.requireNonNull(
                position,
                name + " cannot be null."
        );

        if (!Float.isFinite(position.x)
                || !Float.isFinite(position.y)
                || !Float.isFinite(position.z)) {
            throw new IllegalArgumentException(
                    name + " must contain finite coordinates."
            );
        }
    }

    private record Cell(int x, int z) {
    }

    private record SearchNode(
            int x,
            int z,
            float estimatedTotalCost,
            float costFromStart
    ) {
    }

    private record DoorCollision(
            String id,
            CollisionWorld collisionWorld
    ) {
    }
}
