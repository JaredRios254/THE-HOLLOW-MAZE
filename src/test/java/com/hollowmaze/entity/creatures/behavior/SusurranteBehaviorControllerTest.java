
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.entity.creatures.susurrante.SusurranteBehaviorConfig;
import com.hollowmaze.entity.creatures.susurrante.SusurranteMovementConfig;
import com.hollowmaze.systems.noise.HearingComponent;
import com.hollowmaze.systems.noise.HearingProfile;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventRegistry;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SusurranteBehaviorControllerTest {

    private static final GameMap OPEN_MAP = new GameMap(
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####");

    private static final SusurranteMovementConfig MOVEMENT_CONFIG = new SusurranteMovementConfig(
            1.8f,
            0.30f,
            0.10f,
            0.025f);

    private static final SusurranteBehaviorConfig BEHAVIOR_CONFIG = new SusurranteBehaviorConfig(3f);

    @Test
    void shouldMoveTowardsSoundAndBeginInvestigation() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());

        fixture.controller.update(2f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        assertEquals(
                3f,
                fixture.controller.getInvestigationRemainingSeconds(),
                0.0001f);
    }

    @Test
    void shouldFinishInvestigationAfterConfiguredDuration() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(1.8f, 0f, 1.8f));

        fixture.controller.update(0f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        fixture.controller.update(3f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.LISTENING,
                fixture.controller.getState());

        assertEquals(
                -1L,
                fixture.controller.getCurrentTargetId());
    }

    @Test
    void shouldNotInvestigateTheSameEventTwice() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(1.8f, 0f, 1.8f));

        fixture.controller.update(0f);
        fixture.controller.update(3f);

        assertTrue(
                fixture.selector.wasInvestigated(1L));

        assertTrue(
                fixture.selector.update().isEmpty());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.LISTENING,
                fixture.controller.getState());
    }

    @Test
    void shouldSwitchToCloserSoundDuringMovement() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());

        fixture.registerEvent(
                2L,
                new Vector3f(1.5f, 0f, 2.5f));

        fixture.controller.update(0f);

        assertEquals(
                2L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());
    }

    @Test
    void shouldNotSwitchToFartherSoundDuringMovement() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(2.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.registerEvent(
                2L,
                new Vector3f(4.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());
    }

    @Test
    void shouldSwitchToCloserSoundDuringInvestigation() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(1.8f, 0f, 1.8f));

        fixture.controller.update(0f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        fixture.registerEvent(
                2L,
                new Vector3f(1.6f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                2L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        assertFalse(
                fixture.selector.wasInvestigated(1L));

        assertFalse(
                fixture.selector.wasInvestigated(2L));
    }

    @Test
    void shouldNotSelectInvestigatedSoundAsNewTarget() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(1.8f, 0f, 1.8f));

        fixture.controller.update(0f);
        fixture.controller.update(3f);

        fixture.registerEvent(
                2L,
                new Vector3f(2.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                2L,
                fixture.controller.getCurrentTargetId());

        assertTrue(
                fixture.selector.wasInvestigated(1L));
    }

    @Test
    void shouldPreserveTargetWhileWaitingForRouteRetry() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "temporary-obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                0.40f);

        fixture.controller.update(1f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                0.5f,
                fixture.controller.getRetryRemainingSeconds(),
                0.0001f);

        assertEquals(
                0,
                fixture.controller.getReplanAttempts());

        fixture.controller.update(0.25f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                0,
                fixture.controller.getReplanAttempts());
    }

    @Test
    void shouldResumeMovementWhenTemporaryObstacleIsRemoved() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "temporary-obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                0.40f);

        fixture.controller.update(1f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertTrue(
                fixture.collisionWorld.remove("temporary-obstacle"));

        fixture.controller.update(0.5f);

        assertFalse(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());
    }

    @Test
    void shouldAbandonTargetAfterThreeFailedRouteReplans() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "persistent-barrier",
                CollisionMode.SOLID,
                2.5f,
                2.5f,
                0.15f,
                1.50f);

        fixture.controller.update(1f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        fixture.controller.update(0.5f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                1,
                fixture.controller.getReplanAttempts());

        fixture.controller.update(0.5f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                2,
                fixture.controller.getReplanAttempts());

        fixture.controller.update(0.5f);

        assertFalse(fixture.controller.isRecoveringRoute());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.LISTENING,
                fixture.controller.getState());

        assertEquals(
                -1L,
                fixture.controller.getCurrentTargetId());

        assertTrue(
                fixture.selector.isUnreachable(1L));

        assertFalse(
                fixture.selector.wasInvestigated(1L));
    }

    @Test
    void shouldSelectAnotherSoundAfterAbandoningUnreachableTarget() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "persistent-barrier",
                CollisionMode.SOLID,
                2.5f,
                2.5f,
                0.15f,
                1.50f);

        fixture.controller.update(1f);
        fixture.controller.update(0.5f);
        fixture.controller.update(0.5f);
        fixture.controller.update(0.5f);

        assertTrue(
                fixture.selector.isUnreachable(1L));

        fixture.registerEvent(
                2L,
                new Vector3f(1.5f, 0f, 2.5f));

        fixture.controller.update(0f);

        assertEquals(
                2L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());

        assertFalse(
                fixture.selector.wasInvestigated(1L));
    }

    @Test
    void shouldPassThroughNonBlockingCollisionVolumes() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "pass-through-volume",
                CollisionMode.PASS_THROUGH,
                2.5f,
                1.5f,
                0.30f,
                0.40f);

        fixture.controller.update(2f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                1,
                fixture.collisionWorld.size());
    }

    @Test
    void shouldRejectNegativeDeltaTime() {

        Fixture fixture = new Fixture();

        assertThrows(
                IllegalArgumentException.class,
                () -> fixture.controller.update(-0.1f));
    }

    @Test
    void shouldSwitchToCloserSoundDuringRouteRecovery() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "temporary-obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                0.40f);

        fixture.controller.update(1f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        // Nuevo sonido detrás del Susurrante, en una zona transitable.
        fixture.registerEvent(
                2L,
                new Vector3f(1.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                2L,
                fixture.controller.getCurrentTargetId());

        assertFalse(fixture.controller.isRecoveringRoute());

        assertEquals(
                0,
                fixture.controller.getReplanAttempts());

        assertEquals(
                0f,
                fixture.controller.getRetryRemainingSeconds(),
                0.0001f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.MOVING_TO_SOUND,
                fixture.controller.getState());

        float previousX = fixture.position.get().x;

        fixture.controller.update(0.25f);

        assertTrue(
                fixture.position.get().x < previousX,
                "El Susurrante debe avanzar hacia el nuevo objetivo.");
    }

    @Test
    void shouldKeepCurrentTargetDuringInvestigationWhenNewSoundIsFarther() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(1.8f, 0f, 1.8f));

        fixture.controller.update(0f);

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        // Consume un segundo de la investigación actual.
        fixture.controller.update(1f);

        assertEquals(
                2f,
                fixture.controller.getInvestigationRemainingSeconds(),
                0.0001f);

        // Este sonido está más lejos que el objetivo actual.
        fixture.registerEvent(
                2L,
                new Vector3f(2.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertEquals(
                SusurranteBehaviorController.BehaviorState.INVESTIGATING,
                fixture.controller.getState());

        assertEquals(
                2f,
                fixture.controller.getInvestigationRemainingSeconds(),
                0.0001f);

        assertFalse(
                fixture.selector.wasInvestigated(1L));

        assertFalse(
                fixture.selector.wasInvestigated(2L));
    }

    @Test
    void shouldKeepCurrentTargetDuringRecoveryWhenNewSoundIsFarther() {

        Fixture fixture = new Fixture();

        fixture.registerEvent(
                1L,
                new Vector3f(3.5f, 0f, 1.5f));

        fixture.controller.update(0f);

        fixture.collisionWorld.registerBox(
                "temporary-obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                0.40f);

        fixture.controller.update(1f);

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        fixture.registerEvent(
                2L,
                new Vector3f(1.5f, 0f, 4.5f));

        fixture.controller.update(0.1f);

        assertEquals(
                1L,
                fixture.controller.getCurrentTargetId());

        assertTrue(fixture.controller.isRecoveringRoute());

        assertEquals(
                0,
                fixture.controller.getReplanAttempts());

        assertEquals(
                0.4f,
                fixture.controller.getRetryRemainingSeconds(),
                0.0001f);
    }

    @Test
    void shouldRejectInvalidInvestigationDuration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new SusurranteBehaviorConfig(0f));

        assertThrows(
                IllegalArgumentException.class,
                () -> new SusurranteBehaviorConfig(Float.NaN));
    }

    private static final class Fixture {

        private final NoiseEventRegistry registry = new NoiseEventRegistry();

        private final AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        private final HearingComponent hearingComponent = new HearingComponent(
                registry,
                new HearingProfile(2f, 1f),
                () -> position.get().clone());

        private final NoiseTargetSelector selector = new NoiseTargetSelector(
                hearingComponent,
                () -> position.get().clone());

        private final CollisionWorld collisionWorld = new CollisionWorld();

        private final GridPathfinder pathfinder = new GridPathfinder(
                OPEN_MAP,
                collisionWorld);

        private final SusurranteMovementController movementController = new SusurranteMovementController(
                pathfinder,
                OPEN_MAP,
                collisionWorld,
                () -> position.get().clone(),
                newPosition -> position.set(newPosition.clone()),
                MOVEMENT_CONFIG);

        private final SusurranteBehaviorController controller = new SusurranteBehaviorController(
                selector,
                movementController,
                BEHAVIOR_CONFIG);

        private void registerEvent(long id, Vector3f origin) {

            registry.register(
                    new NoiseEvent(
                            id,
                            NoiseEventType.FOOTSTEP,
                            30f,
                            40f,
                            origin,
                            30f));
        }
    }
}
