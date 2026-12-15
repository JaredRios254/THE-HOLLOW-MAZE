
package com.hollowmaze.entity.player;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerCharacterTest {

    @Test
    void shouldCreateCharacterWithDefaultDimensions() {
        PlayerCharacter player =
                new PlayerCharacter(new Vector3f(1f, 0f, 2f));

        assertEquals(1.80f, player.getHeight(), 0.0001f);
        assertEquals(0.30f, player.getRadius(), 0.0001f);
        assertEquals(1.62f, player.getEyeHeight(), 0.0001f);
    }

    @Test
    void shouldCreateCharacterAtInitialPosition() {
        Vector3f initialPosition =
                new Vector3f(3f, 0f, 5f);

        PlayerCharacter player =
                new PlayerCharacter(initialPosition);

        assertEquals(initialPosition, player.getPosition());
    }

    @Test
    void shouldCreateCharacterWithCustomDimensions() {
        PlayerCharacter player = new PlayerCharacter(
                new Vector3f(0f, 0f, 0f),
                2f,
                0.4f,
                1.75f
        );

        assertEquals(2f, player.getHeight(), 0.0001f);
        assertEquals(0.4f, player.getRadius(), 0.0001f);
        assertEquals(1.75f, player.getEyeHeight(), 0.0001f);
    }

    @Test
    void shouldRejectNullInitialPosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCharacter(null)
        );
    }

    @Test
    void shouldRejectNonFinitePosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCharacter(
                        new Vector3f(Float.NaN, 0f, 0f)
                )
        );
    }

    @Test
    void shouldRejectInvalidDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCharacter(
                        Vector3f.ZERO,
                        0f,
                        0.3f,
                        1.5f
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCharacter(
                        Vector3f.ZERO,
                        1.8f,
                        -0.3f,
                        1.5f
                )
        );
    }

    @Test
    void shouldRejectEyeHeightOutsideCharacterDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCharacter(
                        Vector3f.ZERO,
                        1.8f,
                        0.3f,
                        2f
                )
        );
    }

    @Test
    void shouldUpdateCharacterPosition() {
        PlayerCharacter player =
                new PlayerCharacter(Vector3f.ZERO);

        Vector3f newPosition =
                new Vector3f(4f, 0f, 7f);

        player.setPosition(newPosition);

        assertEquals(newPosition, player.getPosition());
    }

    @Test
    void shouldReturnIndependentPositionCopies() {
        PlayerCharacter player =
                new PlayerCharacter(new Vector3f(1f, 0f, 2f));

        Vector3f position = player.getPosition();
        position.x = 100f;

        assertEquals(
                1f,
                player.getPosition().x,
                0.0001f
        );
    }

    @Test
    void shouldCalculateEyePositionCorrectly() {
        PlayerCharacter player =
                new PlayerCharacter(new Vector3f(2f, 0f, 4f));

        Vector3f eyePosition = player.getEyePosition();

        assertEquals(2f, eyePosition.x, 0.0001f);
        assertEquals(1.62f, eyePosition.y, 0.0001f);
        assertEquals(4f, eyePosition.z, 0.0001f);
    }

    @Test
    void shouldReturnItsOwnSpatialNode() {
        PlayerCharacter player =
                new PlayerCharacter(Vector3f.ZERO);

        assertNotNull(player.getNode());
        assertEquals(
                "PlayerCharacter",
                player.getNode().getName()
        );
    }

    @Test
    void shouldRejectInvalidPositionUpdates() {
        PlayerCharacter player =
                new PlayerCharacter(Vector3f.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> player.setPosition(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> player.setPosition(
                        new Vector3f(0f, Float.POSITIVE_INFINITY, 0f)
                )
        );
    }
}
