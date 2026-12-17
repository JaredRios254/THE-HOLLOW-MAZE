
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DoorAwareGridPathfinderTest {

    private static final float COLLISION_RADIUS = 0.2f;

    @Test
    void shouldSelectFirstDoorInDirectionOfTravel() {
        GameMap map = new GameMap(
                ".......",
                ".......",
                "......."
        );

        CollisionWorld traversableWorld = new CollisionWorld();

        CollisionBox firstDoor = new CollisionBox(
                "z-first",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        CollisionBox secondDoor = new CollisionBox(
                "a-second",
                CollisionMode.SOLID,
                4.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorAwareGridPathfinder pathfinder =
                new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        List.of(secondDoor, firstDoor)
                );

        Optional<String> result = pathfinder.findFirstBlockingDoor(
                new Vector3f(0.5f, 0f, 1.5f),
                new Vector3f(6.5f, 0f, 1.5f),
                COLLISION_RADIUS
        );

        assertEquals(
                Optional.of("z-first"),
                result,
                "Debe elegir la puerta que encuentra primero durante el recorrido, independientemente del orden alfabético."
        );
    }

    @Test
    void shouldCountDoorsBetweenCellCentersWhenSelectingRoute() {
        GameMap map = new GameMap(
                "#########",
                "#.......#",
                "#.#####.#",
                "#.#####.#",
                "#.#####.#",
                "#.......#",
                "#########"
        );

        CollisionWorld traversableWorld = new CollisionWorld();

        /*
         * Recorrido superior: requiere cruzar dos puertas.
         */
        CollisionBox upperFirstDoor = new CollisionBox(
                "door.upper.first",
                CollisionMode.SOLID,
                3.0f,
                1.5f,
                0.05f,
                0.35f
        );

        CollisionBox upperSecondDoor = new CollisionBox(
                "door.upper.second",
                CollisionMode.SOLID,
                5.0f,
                1.5f,
                0.05f,
                0.35f
        );

        /*
         * Recorrido inferior: requiere cruzar una puerta.
         */
        CollisionBox lowerDoor = new CollisionBox(
                "door.lower.only",
                CollisionMode.SOLID,
                4.0f,
                5.5f,
                0.05f,
                0.35f
        );

        /*
         * Comprueba que los centros de las celdas adyacentes
         * no estén dentro de los volúmenes de las puertas.
         *
         * Los segmentos entre esos centros sí deben cruzarlas.
         */
        for (CollisionBox door : List.of(
                upperFirstDoor,
                upperSecondDoor,
                lowerDoor
        )) {
            assertTrue(
                    canOccupyOutsideDoor(
                            door,
                            door.centerX() - 0.5f,
                            door.centerZ()
                    ),
                    "El centro de la celda adyacente debe estar libre."
            );
        }

        DoorAwareGridPathfinder pathfinder =
                new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        List.of(
                                upperFirstDoor,
                                upperSecondDoor,
                                lowerDoor
                        )
                );

        Vector3f start = new Vector3f(
                1.5f,
                0f,
                3.5f
        );

        Vector3f target = new Vector3f(
                7.5f,
                0f,
                3.5f
        );

        Optional<String> result = pathfinder.findFirstBlockingDoor(
                start,
                target,
                COLLISION_RADIUS
        );

        assertEquals(
                Optional.of("door.lower.only"),
                result,
                "Debe elegir el recorrido inferior porque requiere abrir una sola puerta."
        );

        assertEquals(
                0,
                traversableWorld.size(),
                "La planificación no debe modificar el mundo de colisiones."
        );
    }

    @Test
    void shouldNotFindRouteThroughNonDoorObstacles() {
        GameMap map = new GameMap(
                ".......",
                ".......",
                "......."
        );

        CollisionWorld traversableWorld = new CollisionWorld();

        traversableWorld.registerBox(
                "obstacle.test",
                CollisionMode.SOLID,
                3.5f,
                1.5f,
                0.15f,
                1.5f
        );

        CollisionBox door = new CollisionBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorAwareGridPathfinder pathfinder =
                new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        List.of(door)
                );

        Optional<String> result = pathfinder.findFirstBlockingDoor(
                new Vector3f(0.5f, 0f, 1.5f),
                new Vector3f(6.5f, 0f, 1.5f),
                COLLISION_RADIUS
        );

        assertTrue(
                result.isEmpty(),
                "No debe proponer abrir una puerta cuando otro obstáculo impide llegar."
        );

        assertEquals(
                1,
                traversableWorld.size(),
                "El obstáculo original debe permanecer registrado."
        );
    }

    @Test
    void shouldReturnEmptyWhenNoDoorBlocksSelectedRoute() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld traversableWorld = new CollisionWorld();

        DoorAwareGridPathfinder pathfinder =
                new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        List.of()
                );

        Optional<String> result = pathfinder.findFirstBlockingDoor(
                new Vector3f(0.5f, 0f, 1.5f),
                new Vector3f(4.5f, 0f, 1.5f),
                COLLISION_RADIUS
        );

        assertTrue(
                result.isEmpty(),
                "No debe devolver una puerta cuando no existen puertas candidatas."
        );
    }

    @Test
    void shouldRejectDuplicateDoorIdentifiers() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld traversableWorld = new CollisionWorld();

        CollisionBox first = new CollisionBox(
                "door.duplicate",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                0.45f
        );

        CollisionBox second = new CollisionBox(
                "door.duplicate",
                CollisionMode.SOLID,
                3.5f,
                1.5f,
                0.15f,
                0.45f
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorAwareGridPathfinder(
                        map,
                        traversableWorld,
                        List.of(first, second)
                )
        );
    }

    /**
     * Comprueba si una posición circular puede ocupar el espacio
     * exterior a una puerta concreta.
     */
    private static boolean canOccupyOutsideDoor(
            CollisionBox door,
            float x,
            float z
    ) {
        CollisionWorld doorWorld = new CollisionWorld();

        doorWorld.register(door);

        return doorWorld.canOccupy(
                x,
                z,
                COLLISION_RADIUS
        );
    }
}
