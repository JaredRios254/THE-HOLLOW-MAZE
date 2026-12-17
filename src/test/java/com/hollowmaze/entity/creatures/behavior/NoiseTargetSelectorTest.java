
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.systems.noise.HearingComponent;
import com.hollowmaze.systems.noise.HearingProfile;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventRegistry;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.jme3.math.Vector3f;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class NoiseTargetSelectorTest {

    private NoiseEventRegistry registry;
    private AtomicReference<Vector3f> position;
    private NoiseTargetSelector selector;

    @BeforeEach
    void setUp() {
        registry = new NoiseEventRegistry();
        position = new AtomicReference<>(Vector3f.ZERO);

        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                position::get);

        selector = new NoiseTargetSelector(
                hearing,
                position::get);
    }

    @Test
    void shouldSelectNearestAudibleEvent() {
        NoiseEvent distant = event(
                1L,
                30f,
                new Vector3f(30f, 0f, 0f));

        NoiseEvent nearby = event(
                2L,
                20f,
                new Vector3f(8f, 0f, 0f));

        registry.register(distant);
        registry.register(nearby);

        assertEquals(Optional.of(nearby), selector.update());
    }

    @Test
    void shouldPrioritizeDistanceOverIntensity() {
        NoiseEvent intense = event(
                1L,
                90f,
                new Vector3f(30f, 0f, 0f));

        NoiseEvent quieter = event(
                2L,
                41f,
                new Vector3f(8f, 0f, 0f));

        registry.register(intense);
        registry.register(quieter);

        assertEquals(Optional.of(quieter), selector.update());
    }

    @Test
    void shouldInterruptInvestigationWhenCloserSoundAppears() {
        NoiseEvent firstTarget = event(
                1L,
                80f,
                new Vector3f(30f, 0f, 0f));

        registry.register(firstTarget);

        assertEquals(Optional.of(firstTarget), selector.update());

        NoiseEvent closerTarget = event(
                2L,
                41f,
                new Vector3f(8f, 0f, 0f));

        registry.register(closerTarget);

        assertEquals(Optional.of(closerTarget), selector.update());
    }

    @Test
    void shouldKeepCurrentTargetWhenNewSoundIsFartherAway() {
        NoiseEvent firstTarget = event(
                1L,
                20f,
                new Vector3f(10f, 0f, 0f));

        registry.register(firstTarget);
        selector.update();

        NoiseEvent fartherTarget = event(
                2L,
                90f,
                new Vector3f(25f, 0f, 0f));

        registry.register(fartherTarget);

        assertEquals(Optional.of(firstTarget), selector.update());
    }

    @Test
    void shouldPreserveTargetAfterOriginalEventExpires() {
        NoiseEvent target = event(
                1L,
                20f,
                new Vector3f(10f, 0f, 0f),
                0.5f);

        registry.register(target);
        selector.update();

        registry.update(0.5f);

        assertTrue(registry.getActiveEvents().isEmpty());

        assertEquals(Optional.of(target), selector.update());
    }

    @Test
    void shouldKeepTargetWhenNoNewAudibleEventsExist() {
        NoiseEvent target = event(
                1L,
                20f,
                new Vector3f(10f, 0f, 0f));

        registry.register(target);
        selector.update();

        registry.clear();

        assertEquals(Optional.of(target), selector.update());
    }

    @Test
    void shouldAllowExplicitTargetCancellation() {
        NoiseEvent target = event(
                1L,
                20f,
                new Vector3f(10f, 0f, 0f));

        registry.register(target);
        selector.update();

        selector.clearTarget();

        assertFalse(selector.hasTarget());
        assertTrue(selector.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldSelectNewTargetAfterCancellation() {
        NoiseEvent firstTarget = event(
                1L,
                20f,
                new Vector3f(10f, 0f, 0f));

        registry.register(firstTarget);
        selector.update();

        selector.clearTarget();
        registry.clear();

        NoiseEvent secondTarget = event(
                2L,
                20f,
                new Vector3f(20f, 0f, 0f));

        registry.register(secondTarget);

        assertEquals(Optional.of(secondTarget), selector.update());
    }

    @Test
    void shouldUseCurrentPositionWhenComparingTargets() {
        NoiseEvent firstTarget = event(
                1L,
                20f,
                new Vector3f(30f, 0f, 0f));

        registry.register(firstTarget);
        selector.update();

        position.set(new Vector3f(9f, 0f, 0f));

        NoiseEvent secondTarget = event(
                2L,
                20f,
                new Vector3f(8f, 0f, 0f));

        registry.register(secondTarget);

        assertEquals(Optional.of(secondTarget), selector.update());
    }

    @Test
    void shouldRejectNullDependencies() {
        HearingComponent hearing = new HearingComponent(
                registry,
                HearingProfile.neutral(),
                position::get);

        assertThrows(
                NullPointerException.class,
                () -> new NoiseTargetSelector(null, position::get));

        assertThrows(
                NullPointerException.class,
                () -> new NoiseTargetSelector(hearing, null));
    }

    @Test
    void shouldMarkEventAsInvestigated() {
        NoiseEventRegistry registry = new NoiseEventRegistry();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        HearingComponent hearing = new HearingComponent(
                registry,
                new HearingProfile(2.0f, 1.0f),
                () -> position.get().clone());

        NoiseTargetSelector selector = new NoiseTargetSelector(
                hearing,
                () -> position.get().clone());

        NoiseEvent event = new NoiseEvent(
                100L,
                NoiseEventType.FOOTSTEP,
                18f,
                40f,
                new Vector3f(1.5f, 0f, 1.5f),
                2f);

        registry.register(event);

        assertTrue(selector.update().isPresent());

        selector.markInvestigated(100L);

        assertTrue(selector.isInvestigated(100L));
        assertFalse(selector.hasTarget());
    }

    @Test
    void shouldNotSelectAnInvestigatedEventAgain() {
        NoiseEventRegistry registry = new NoiseEventRegistry();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        HearingComponent hearing = new HearingComponent(
                registry,
                new HearingProfile(2.0f, 1.0f),
                () -> position.get().clone());

        NoiseTargetSelector selector = new NoiseTargetSelector(
                hearing,
                () -> position.get().clone());

        NoiseEvent event = new NoiseEvent(
                101L,
                NoiseEventType.FOOTSTEP,
                18f,
                40f,
                new Vector3f(1.5f, 0f, 1.5f),
                2f);

        registry.register(event);

        selector.update();
        selector.markInvestigated(101L);

        assertTrue(selector.update().isEmpty());
        assertFalse(selector.hasTarget());
    }

    @Test
    void shouldRejectInvalidPosition() {
        position.set(new Vector3f(Float.NaN, 0f, 0f));

        assertThrows(
                IllegalArgumentException.class,
                selector::update);
    }

    private NoiseEvent event(
            long id,
            float intensity,
            Vector3f origin) {
        return event(id, intensity, origin, 2f);
    }

    private NoiseEvent event(
            long id,
            float intensity,
            Vector3f origin,
            float duration) {
        return new NoiseEvent(
                id,
                NoiseEventType.FOOTSTEP,
                intensity,
                40f,
                origin,
                duration);
    }
}
