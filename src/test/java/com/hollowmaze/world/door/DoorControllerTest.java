
package com.hollowmaze.world.door;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorControllerTest {

    private static final DoorConfig CONFIG =
            new DoorConfig(
                    "test-door",
                    1f,
                    1f,
                    false
            );

    @Test
    void shouldStartClosed() {

        DoorController door = new DoorController(CONFIG);

        assertEquals(DoorState.CLOSED, door.getState());
        assertEquals(0f, door.getOpenProgress());
        assertFalse(door.isPassable());
    }

    @Test
    void shouldStartLockedWhenConfigured() {

        DoorController door = new DoorController(
                new DoorConfig("locked-door", 1f, 1f, true)
        );

        assertEquals(DoorState.LOCKED, door.getState());
        assertFalse(door.requestOpen());
        assertFalse(door.isPassable());
    }

    @Test
    void shouldOpenAfterConfiguredDuration() {

        DoorController door = new DoorController(CONFIG);

        assertTrue(door.requestOpen());

        door.update(0.5f);

        assertEquals(DoorState.OPENING, door.getState());
        assertEquals(0.5f, door.getOpenProgress(), 0.0001f);
        assertFalse(door.isPassable());

        door.update(0.5f);

        assertEquals(DoorState.OPEN, door.getState());
        assertEquals(1f, door.getOpenProgress());
        assertTrue(door.isPassable());
    }

    @Test
    void shouldCloseAfterConfiguredDuration() {

        DoorController door = new DoorController(CONFIG);

        door.requestOpen();
        door.update(1f);

        door.requestClose();
        door.update(0.5f);

        assertEquals(DoorState.CLOSING, door.getState());
        assertEquals(0.5f, door.getOpenProgress(), 0.0001f);
        assertFalse(door.isPassable());

        door.update(0.5f);

        assertEquals(DoorState.CLOSED, door.getState());
        assertEquals(0f, door.getOpenProgress());
    }

    @Test
    void shouldAllowOpeningDuringClosing() {

        DoorController door = new DoorController(CONFIG);

        door.requestOpen();
        door.update(1f);

        door.requestClose();
        door.update(0.4f);

        assertEquals(0.6f, door.getOpenProgress(), 0.0001f);

        door.requestOpen();
        door.update(0.2f);

        assertEquals(DoorState.OPENING, door.getState());
        assertEquals(0.8f, door.getOpenProgress(), 0.0001f);
    }

    @Test
    void shouldAllowClosingDuringOpening() {

        DoorController door = new DoorController(CONFIG);

        door.requestOpen();
        door.update(0.4f);

        door.requestClose();
        door.update(0.2f);

        assertEquals(DoorState.CLOSING, door.getState());
        assertEquals(0.2f, door.getOpenProgress(), 0.0001f);
    }

    @Test
    void shouldNotOpenLockedDoor() {

        DoorController door = new DoorController(
                new DoorConfig("locked-door", 1f, 1f, true)
        );

        assertFalse(door.requestOpen());
        assertEquals(DoorState.LOCKED, door.getState());
    }

    @Test
    void shouldUnlockAndOpenDoor() {

        DoorController door = new DoorController(
                new DoorConfig("locked-door", 1f, 1f, true)
        );

        assertTrue(door.unlock());
        assertEquals(DoorState.CLOSED, door.getState());

        assertTrue(door.requestOpen());
    }

    @Test
    void shouldOnlyLockClosedDoor() {

        DoorController door = new DoorController(CONFIG);

        assertTrue(door.lock());
        assertEquals(DoorState.LOCKED, door.getState());

        assertFalse(door.requestOpen());
    }

    @Test
    void shouldNotLockOpenDoor() {

        DoorController door = new DoorController(CONFIG);

        door.requestOpen();
        door.update(1f);

        assertFalse(door.lock());
        assertEquals(DoorState.OPEN, door.getState());
    }

    @Test
    void shouldClampProgressWhenDeltaTimeExceedsDuration() {

        DoorController door = new DoorController(CONFIG);

        door.requestOpen();
        door.update(5f);

        assertEquals(DoorState.OPEN, door.getState());
        assertEquals(1f, door.getOpenProgress());
    }

    @Test
    void shouldNotChangeStableState() {

        DoorController door = new DoorController(CONFIG);

        door.update(5f);

        assertEquals(DoorState.CLOSED, door.getState());
        assertEquals(0f, door.getOpenProgress());
    }

    @Test
    void shouldRejectNegativeDeltaTime() {

        DoorController door = new DoorController(CONFIG);

        assertThrows(
                IllegalArgumentException.class,
                () -> door.update(-0.1f)
        );
    }

    @Test
    void shouldRejectNonFiniteDeltaTime() {

        DoorController door = new DoorController(CONFIG);

        assertThrows(
                IllegalArgumentException.class,
                () -> door.update(Float.NaN)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> door.update(Float.POSITIVE_INFINITY)
        );
    }

    @Test
    void shouldRejectInvalidConfiguration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorConfig("door", 0f, 1f, false)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorConfig("door", 1f, -1f, false)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorConfig("door", Float.NaN, 1f, false)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorConfig(" ", 1f, 1f, false)
        );
    }
}
