
package com.hollowmaze.world.door;

import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DoorVisualControllerTest {

    private static final float EPSILON = 0.0001f;

    private static final float OPEN_ANGLE = 90f;

    @Test
    void shouldPreserveClosedRotation() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        Quaternion initialRotation = new Quaternion()
                .fromAngleAxis(
                        0.35f,
                        Vector3f.UNIT_X
                );

        pivot.setLocalRotation(initialRotation);

        DoorVisualController visual = createVisual(
                door,
                pivot
        );

        visual.synchronize();

        assertRotationEquals(
                initialRotation,
                pivot.getLocalRotation()
        );
    }

    @Test
    void shouldRotateHalfwayDuringOpening() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        DoorVisualController visual = createVisual(
                door,
                pivot
        );

        door.requestOpen();
        door.update(0.6f);

        visual.synchronize();

        Quaternion expected = rotationForAngle(45f);

        assertRotationEquals(
                expected,
                pivot.getLocalRotation()
        );
    }

    @Test
    void shouldReachConfiguredAngleWhenFullyOpen() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        DoorVisualController visual = createVisual(
                door,
                pivot
        );

        door.requestOpen();
        door.update(1.2f);

        visual.synchronize();

        assertEquals(
                DoorState.OPEN,
                door.getState()
        );

        assertEquals(
                1f,
                door.getOpenProgress(),
                EPSILON
        );

        assertRotationEquals(
                rotationForAngle(OPEN_ANGLE),
                pivot.getLocalRotation()
        );
    }

    @Test
    void shouldReverseRotationDuringClosing() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        DoorVisualController visual = createVisual(
                door,
                pivot
        );

        door.requestOpen();
        door.update(1.2f);

        door.requestClose();
        door.update(0.3f);

        visual.synchronize();

        assertEquals(
                DoorState.CLOSING,
                door.getState()
        );

        // El cierre dura un segundo.
        // Después de 0.3 segundos queda un progreso del 70%.
        assertEquals(
                0.7f,
                door.getOpenProgress(),
                EPSILON
        );

        assertRotationEquals(
                rotationForAngle(63f),
                pivot.getLocalRotation()
        );
    }

    @Test
    void shouldNotAdvanceLogicalDoorDuringSynchronization() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        DoorVisualController visual = createVisual(
                door,
                pivot
        );

        door.requestOpen();
        door.update(0.3f);

        float expectedProgress = door.getOpenProgress();

        visual.synchronize();
        visual.synchronize();
        visual.synchronize();

        assertEquals(
                expectedProgress,
                door.getOpenProgress(),
                EPSILON
        );

        assertEquals(
                DoorState.OPENING,
                door.getState()
        );
    }

    @Test
    void shouldSupportNegativeOpeningAngle() {

        DoorController door = createDoor();

        Node pivot = new Node("DoorPivot");

        DoorVisualController visual = new DoorVisualController(
                door,
                pivot,
                Vector3f.UNIT_Y,
                -90f
        );

        door.requestOpen();
        door.update(1.2f);

        visual.synchronize();

        assertRotationEquals(
                rotationForAngle(-90f),
                pivot.getLocalRotation()
        );
    }

    @Test
    void shouldRejectNullDoorController() {

        Node pivot = new Node("DoorPivot");

        assertThrows(
                NullPointerException.class,
                () -> new DoorVisualController(
                        null,
                        pivot,
                        Vector3f.UNIT_Y,
                        OPEN_ANGLE
                )
        );
    }

    @Test
    void shouldRejectNullPivot() {

        assertThrows(
                NullPointerException.class,
                () -> new DoorVisualController(
                        createDoor(),
                        null,
                        Vector3f.UNIT_Y,
                        OPEN_ANGLE
                )
        );
    }

    @Test
    void shouldRejectZeroRotationAxis() {

        Node pivot = new Node("DoorPivot");

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorVisualController(
                        createDoor(),
                        pivot,
                        Vector3f.ZERO,
                        OPEN_ANGLE
                )
        );
    }

    @Test
    void shouldRejectInvalidOpeningAngle() {

        Node pivot = new Node("DoorPivot");

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorVisualController(
                        createDoor(),
                        pivot,
                        Vector3f.UNIT_Y,
                        0f
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorVisualController(
                        createDoor(),
                        pivot,
                        Vector3f.UNIT_Y,
                        181f
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DoorVisualController(
                        createDoor(),
                        pivot,
                        Vector3f.UNIT_Y,
                        Float.NaN
                )
        );
    }

    private static DoorController createDoor() {

        return new DoorController(
                new DoorConfig(
                        "test.visual.door",
                        1.2f,
                        1f,
                        false
                )
        );
    }

    private static DoorVisualController createVisual(
            DoorController door,
            Node pivot
    ) {
        return new DoorVisualController(
                door,
                pivot,
                Vector3f.UNIT_Y,
                OPEN_ANGLE
        );
    }

    private static Quaternion rotationForAngle(float angleDegrees) {

        return new Quaternion().fromAngleAxis(
                (float) Math.toRadians(angleDegrees),
                Vector3f.UNIT_Y
        );
    }

    private static void assertRotationEquals(
            Quaternion expected,
            Quaternion actual
    ) {
        assertEquals(expected.getX(), actual.getX(), EPSILON);
        assertEquals(expected.getY(), actual.getY(), EPSILON);
        assertEquals(expected.getZ(), actual.getZ(), EPSILON);
        assertEquals(expected.getW(), actual.getW(), EPSILON);
    }
}
