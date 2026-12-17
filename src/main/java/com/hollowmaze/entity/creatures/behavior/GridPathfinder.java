
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Calcula rutas sobre la cuadrícula del escenario mediante A*.
 *
 * Considera paredes de GameMap y volúmenes sólidos de CollisionWorld.
 * No controla el movimiento de ninguna entidad.
 */
public final class GridPathfinder {

    private static final float STRAIGHT_COST = 1f;
    private static final float DIAGONAL_COST = (float) Math.sqrt(2f);
    private static final float START_CONNECTION_MAX_STEP = 0.025f;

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
    private final CollisionWorld collisionWorld;

    public GridPathfinder(GameMap map, CollisionWorld collisionWorld) {
        this.map = Objects.requireNonNull(
                map,
                "GameMap cannot be null"
        );

        this.collisionWorld = Objects.requireNonNull(
                collisionWorld,
                "CollisionWorld cannot be null"
        );
    }

    /**
     * Busca una ruta desde la posición actual hasta el destino.
     *
     * Las posiciones devueltas son centros de celdas transitables.
     * La posición inicial no se incluye cuando su celda es transitable.
     *
     * Una lista vacía significa que el origen y el destino
     * pertenecen a la misma celda transitable.
     *
     * Optional.empty significa que no existe una ruta válida.
     */
    public Optional<List<Vector3f>> findPath(
            Vector3f startPosition,
            Vector3f targetPosition,
            float collisionRadius
    ) {
        validatePosition(startPosition, "startPosition");
        validatePosition(targetPosition, "targetPosition");

        if (!Float.isFinite(collisionRadius) || collisionRadius <= 0f) {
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
                collisionWorld,
                startPosition.x,
                startPosition.z,
                collisionRadius
        )) {
            return Optional.empty();
        }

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
     * Si el centro de la celda actual está libre, conserva el
     * comportamiento habitual y utiliza únicamente esa celda.
     *
     * Si el centro está bloqueado, busca celdas vecinas transitables
     * y comprueba físicamente la conexión desde la posición real.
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

            if (!isTraversable(nextX, nextZ, collisionRadius)) {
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
     * Comprueba el trayecto entre dos posiciones mediante subpasos.
     *
     * Evita aceptar una conexión inicial que atraviese un obstáculo
     * aunque sus extremos sean transitables.
     */
    private boolean hasClearSegment(
            Vector3f start,
            Vector3f end,
            float collisionRadius
    ) {
        float dx = end.x - start.x;
        float dz = end.z - start.z;

        float distance = (float) Math.sqrt(dx * dx + dz * dz);

        int steps = Math.max(
                1,
                (int) Math.ceil(
                        distance / START_CONNECTION_MAX_STEP
                )
        );

        for (int i = 0; i <= steps; i++) {
            float interpolation = (float) i / steps;

            float x = start.x + dx * interpolation;
            float z = start.z + dz * interpolation;

            if (!GridOccupancy.canOccupy(
                    map,
                    collisionWorld,
                    x,
                    z,
                    collisionRadius
            )) {
                return false;
            }
        }

        return true;
    }

    private Optional<List<Vector3f>> search(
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
                Comparator.comparingDouble(SearchNode::estimatedTotalCost)
                        .thenComparingDouble(SearchNode::costFromStart)
        );

        for (Cell initial : initialCells) {
            float dx = initial.x() + 0.5f - startPosition.x;
            float dz = initial.z() + 0.5f - startPosition.z;

            float initialCost = (float) Math.sqrt(dx * dx + dz * dz);

            if (initialCost >= scores[initial.z()][initial.x()]) {
                continue;
            }

            scores[initial.z()][initial.x()] = initialCost;

            open.add(new SearchNode(
                    initial.x(),
                    initial.z(),
                    initialCost + heuristic(
                            initial.x(),
                            initial.z(),
                            targetX,
                            targetZ
                    ),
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
                return Optional.of(reconstructPath(
                        previous,
                        targetX,
                        targetZ
                ));
            }

            closed[z][x] = true;

            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextZ = z + direction[1];

                if (!isTraversable(nextX, nextZ, collisionRadius)
                        || closed[nextZ][nextX]) {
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

                float movementCost = diagonal
                        ? DIAGONAL_COST
                        : STRAIGHT_COST;

                float tentativeScore =
                        scores[z][x] + movementCost;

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
     * Si el destino está bloqueado, busca la celda transitable
     * más cercana mediante una exploración en anchura.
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

    private List<Vector3f> reconstructPath(
            Cell[][] previous,
            int targetX,
            int targetZ
    ) {
        List<Vector3f> reversed = new ArrayList<>();

        int x = targetX;
        int z = targetZ;

        while (true) {
            reversed.add(cellCenter(x, z));

            Cell parent = previous[z][x];

            if (parent == null) {
                break;
            }

            x = parent.x();
            z = parent.z();
        }

        List<Vector3f> path = new ArrayList<>(reversed.size());

        for (int i = reversed.size() - 1; i >= 0; i--) {
            path.add(reversed.get(i));
        }

        return path.stream()
                .map(Vector3f::clone)
                .toList();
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

        if (!map.isWalkable(x + 0.5d, z + 0.5d)) {
            return false;
        }

        return collisionWorld.canOccupy(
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

    private void validatePosition(Vector3f position, String name) {
        Objects.requireNonNull(position, name + " cannot be null");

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
}
