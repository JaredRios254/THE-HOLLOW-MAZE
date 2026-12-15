package com.hollowmaze.systems.interaction;

import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InteractionSystemTest {

    private Camera camera;
    private Node collisionRoot;
    private InteractionSystem interactionSystem;

    @BeforeEach
    void setUp() {
        camera = new Camera(1280, 720);
        camera.setLocation(Vector3f.ZERO);
        camera.lookAtDirection(Vector3f.UNIT_Z, Vector3f.UNIT_Y);
        collisionRoot = new Node("CollisionRoot");
        interactionSystem = new InteractionSystem(camera, collisionRoot);
    }

    @Test
    void shouldRejectNullCamera() {
        assertThrows(
                NullPointerException.class,
                () -> new InteractionSystem(null, collisionRoot)
        );
    }

    @Test
    void shouldRejectNullCollisionRoot() {
        assertThrows(
                NullPointerException.class,
                () -> new InteractionSystem(camera, null)
        );
    }

    @Test
    void shouldRejectInvalidMaximumDistance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new InteractionSystem(camera, collisionRoot, 0f)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new InteractionSystem(camera, collisionRoot, Float.NaN)
        );
    }

    @Test
    void shouldRegisterTarget() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        TestInteractable interactable = new TestInteractable("document-01");

        interactionSystem.registerTarget(geometry, interactable);

        assertEquals(1, interactionSystem.getRegisteredTargetCount());
        assertEquals("document-01", interactionSystem.getRegisteredTargets()
                .iterator().next().getInteractionId());
    }

    @Test
    void shouldSelectInteractableInFrontOfCamera() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(
                geometry,
                new TestInteractable("document-01")
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isPresent());
        assertEquals(
                "document-01",
                interactionSystem.getCurrentTarget().orElseThrow().getInteractionId()
        );
    }

    @Test
    void shouldNotSelectObjectOutsideItsInteractionDistance() {
        Geometry geometry = addBox("Document", 0f, 0f, 3f, 0.25f);
        interactionSystem.registerTarget(
                geometry,
                new TestInteractable("document-01", 1f, EnumSet.of(InteractionAction.EXAMINE), true)
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldNotSelectObjectOutsideGlobalDetectionDistance() {
        Geometry geometry = addBox("Document", 0f, 0f, 4f, 0.25f);
        interactionSystem.registerTarget(
                geometry,
                new TestInteractable("document-01", 10f, EnumSet.of(InteractionAction.EXAMINE), true)
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldNotSelectObjectBehindWall() {
        addBox("Wall", 0f, 0f, 1f, 0.25f);
        Geometry document = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(
                document,
                new TestInteractable("document-01")
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldSelectNearestInteractableWhenSeveralAreAligned() {
        Geometry far = addBox("FarDocument", 0f, 0f, 3f, 0.25f);
        Geometry near = addBox("NearDocument", 0f, 0f, 1.5f, 0.25f);
        interactionSystem.registerTarget(far, new TestInteractable("far"));
        interactionSystem.registerTarget(near, new TestInteractable("near"));

        interactionSystem.update();

        assertEquals(
                "near",
                interactionSystem.getCurrentTarget().orElseThrow().getInteractionId()
        );
    }

    @Test
    void shouldNotSelectObjectWithoutAvailableActions() {
        Geometry geometry = addBox("Inactive", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(
                geometry,
                new TestInteractable("inactive", 2.5f, EnumSet.noneOf(InteractionAction.class), true)
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldNotSelectObjectWhenAllActionsAreRejected() {
        Geometry geometry = addBox("Locked", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(
                geometry,
                new TestInteractable("locked", 2.5f, EnumSet.of(InteractionAction.OPEN), false)
        );

        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldResolveTargetRegisteredOnParentNode() {
        Node objectNode = new Node("DocumentNode");
        Geometry geometry = new Geometry("DocumentMesh", new Box(0.25f, 0.25f, 0.25f));
        objectNode.attachChild(geometry);
        objectNode.setLocalTranslation(0f, 0f, 2f);
        collisionRoot.attachChild(objectNode);
        interactionSystem.registerTarget(objectNode, new TestInteractable("document-node"));

        interactionSystem.update();

        assertEquals(
                "document-node",
                interactionSystem.getCurrentTarget().orElseThrow().getInteractionId()
        );
    }

    @Test
    void shouldClearSelectionWhenObjectIsNoLongerInView() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(geometry, new TestInteractable("document-01"));
        interactionSystem.update();
        assertTrue(interactionSystem.getCurrentTarget().isPresent());

        camera.lookAtDirection(Vector3f.UNIT_X, Vector3f.UNIT_Y);
        interactionSystem.update();

        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldClearSelectionWhenTargetIsUnregistered() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(geometry, new TestInteractable("document-01"));
        interactionSystem.update();

        assertTrue(interactionSystem.unregisterTarget(geometry));
        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
        assertEquals(0, interactionSystem.getRegisteredTargetCount());
    }

    @Test
    void shouldRejectDuplicateSpatialRegistration() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(geometry, new TestInteractable("first"));

        assertThrows(
                IllegalArgumentException.class,
                () -> interactionSystem.registerTarget(geometry, new TestInteractable("second"))
        );
    }

    @Test
    void shouldRejectDuplicateInteractionId() {
        Geometry first = addBox("First", -1f, 0f, 2f, 0.25f);
        Geometry second = addBox("Second", 1f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(first, new TestInteractable("duplicate"));

        assertThrows(
                IllegalArgumentException.class,
                () -> interactionSystem.registerTarget(second, new TestInteractable("duplicate"))
        );
    }

    @Test
    void shouldRejectInvalidInteractableData() {
        Geometry geometry = addBox("Invalid", 0f, 0f, 2f, 0.25f);

        assertThrows(
                IllegalArgumentException.class,
                () -> interactionSystem.registerTarget(
                        geometry,
                        new TestInteractable(" ", 2.5f, EnumSet.of(InteractionAction.EXAMINE), true)
                )
        );
    }

    @Test
    void shouldClearAllTargets() {
        Geometry geometry = addBox("Document", 0f, 0f, 2f, 0.25f);
        interactionSystem.registerTarget(geometry, new TestInteractable("document-01"));
        interactionSystem.update();

        interactionSystem.clearTargets();

        assertEquals(0, interactionSystem.getRegisteredTargetCount());
        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    private Geometry addBox(
            String name,
            float x,
            float y,
            float z,
            float halfExtent
    ) {
        Geometry geometry = new Geometry(
                name,
                new Box(halfExtent, halfExtent, halfExtent)
        );
        geometry.setLocalTranslation(x, y, z);
        collisionRoot.attachChild(geometry);
        collisionRoot.updateGeometricState();
        return geometry;
    }

    private static final class TestInteractable implements Interactable {

        private final String id;
        private final float distance;
        private final Set<InteractionAction> actions;
        private final boolean allowed;

        private TestInteractable(String id) {
            this(id, 2.5f, EnumSet.of(InteractionAction.EXAMINE), true);
        }

        private TestInteractable(
                String id,
                float distance,
                Set<InteractionAction> actions,
                boolean allowed
        ) {
            this.id = id;
            this.distance = distance;
            this.actions = actions;
            this.allowed = allowed;
        }

        @Override
        public String getInteractionId() {
            return id;
        }

        @Override
        public String getDisplayName() {
            return "Objeto de prueba";
        }

        @Override
        public float getInteractionDistance() {
            return distance;
        }

        @Override
        public Set<InteractionAction> getAvailableActions() {
            return actions;
        }

        @Override
        public boolean canInteract(InteractionAction action) {
            return allowed && actions.contains(action);
        }

        @Override
        public InteractionResult interact(InteractionAction action) {
            return InteractionResult.success("Interacción de prueba.");
        }
    }
}
