package com.hollowmaze.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollisionWorldTest {

    @Test
    void shouldBlockCircleFromSolidBox() {
        CollisionWorld world = new CollisionWorld();
        world.registerBox("cabinet", CollisionMode.SOLID, 2f, 2f, 0.5f, 0.5f);

        assertFalse(world.canOccupy(2f, 2f, 0.3f));
        assertTrue(world.canOccupy(2f, 2.9f, 0.3f));
    }

    @Test
    void shouldAllowPassThroughBox() {
        CollisionWorld world = new CollisionWorld();
        world.registerBox("paper", CollisionMode.PASS_THROUGH, 2f, 2f, 0.5f, 0.5f);

        assertTrue(world.canOccupy(2f, 2f, 0.3f));
    }

    @Test
    void shouldRemoveRegisteredCollider() {
        CollisionWorld world = new CollisionWorld();
        world.registerBox("door", CollisionMode.SOLID, 2f, 2f, 0.5f, 0.1f);

        assertTrue(world.remove("door"));
        assertTrue(world.canOccupy(2f, 2f, 0.3f));
        assertFalse(world.remove("door"));
    }

    @Test
    void shouldRejectDuplicateIdentifiers() {
        CollisionWorld world = new CollisionWorld();
        world.registerBox("cabinet", CollisionMode.SOLID, 2f, 2f, 0.5f, 0.5f);

        assertThrows(IllegalArgumentException.class,
                () -> world.registerBox("cabinet", CollisionMode.PASS_THROUGH,
                        3f, 3f, 0.2f, 0.2f));
    }

    @Test
    void shouldRejectInvalidColliderDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new CollisionBox("invalid", CollisionMode.SOLID,
                        0f, 0f, 0f, 1f));
    }

    @Test
    void shouldClearAllColliders() {
        CollisionWorld world = new CollisionWorld();
        world.registerBox("a", CollisionMode.SOLID, 1f, 1f, 0.2f, 0.2f);
        world.registerBox("b", CollisionMode.PASS_THROUGH, 2f, 2f, 0.2f, 0.2f);

        world.clear();

        assertEquals(0, world.size());
        assertTrue(world.canOccupy(1f, 1f, 0.3f));
    }
}
