
package com.hollowmaze.entity.player;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerCameraControlTest {

    private Camera camera;
    private PlayerCharacter player;
    private PlayerCameraControl cameraControl;
    private float originalFarClip;

    @BeforeEach
    void setUp() {

        camera = new Camera(1280, 720);
        originalFarClip = camera.getFrustumFar();

        player = new PlayerCharacter(
                new Vector3f(2f, 0f, 4f)
        );

        cameraControl = new PlayerCameraControl(
                camera,
                player
        );
    }

    @Test
    void shouldRejectNullCamera() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCameraControl(null, player)
        );
    }

    @Test
    void shouldRejectNullPlayer() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerCameraControl(camera, null)
        );
    }

    @Test
    void shouldInitializeCameraAtPlayerEyePosition() {

        assertEquals(
                player.getEyePosition(),
                camera.getLocation()
        );
    }

    @Test
    void shouldInitializeWithZeroRotation() {

        assertEquals(0f, cameraControl.getYaw(), 0.0001f);
        assertEquals(0f, cameraControl.getPitch(), 0.0001f);
    }

    @Test
    void shouldConfigureNearClippingPlane() {

        assertEquals(
                0.05f,
                camera.getFrustumNear(),
                0.0001f
        );

        assertEquals(
                0.05f,
                cameraControl.getNearClipDistance(),
                0.0001f
        );
    }

    @Test
    void shouldPreserveFarClippingPlane() {

        assertEquals(
                originalFarClip,
                camera.getFrustumFar(),
                0.0001f
        );
    }

    @Test
    void shouldRotateHorizontally() {

        cameraControl.rotate(
                FastMath.HALF_PI,
                0f
        );

        assertEquals(
                FastMath.HALF_PI,
                cameraControl.getYaw(),
                0.0001f
        );

        assertEquals(
                1f,
                camera.getDirection().x,
                0.0001f
        );
    }

    @Test
    void shouldRotateVertically() {

        cameraControl.rotate(
                0f,
                FastMath.QUARTER_PI
        );

        assertEquals(
                FastMath.QUARTER_PI,
                cameraControl.getPitch(),
                0.0001f
        );

        assertTrue(camera.getDirection().y < 0f);
    }

    @Test
    void shouldLimitVerticalRotation() {

        cameraControl.rotate(
                0f,
                FastMath.PI
        );

        float maximumPitch =
                FastMath.DEG_TO_RAD * 85f;

        assertEquals(
                maximumPitch,
                cameraControl.getPitch(),
                0.0001f
        );

        cameraControl.rotate(
                0f,
                -FastMath.PI * 2f
        );

        assertEquals(
                -maximumPitch,
                cameraControl.getPitch(),
                0.0001f
        );
    }

    @Test
    void shouldNormalizeHorizontalRotation() {

        cameraControl.rotate(
                -FastMath.HALF_PI,
                0f
        );

        assertTrue(cameraControl.getYaw() >= 0f);
        assertTrue(cameraControl.getYaw() < FastMath.TWO_PI);

        assertEquals(
                FastMath.TWO_PI - FastMath.HALF_PI,
                cameraControl.getYaw(),
                0.0001f
        );
    }

    @Test
    void shouldRejectNonFiniteRotation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cameraControl.rotate(Float.NaN, 0f)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> cameraControl.rotate(0f, Float.POSITIVE_INFINITY)
        );
    }

    @Test
    void shouldFollowPlayerPosition() {

        player.setPosition(
                new Vector3f(8f, 0f, 12f)
        );

        cameraControl.update();

        assertEquals(
                player.getEyePosition(),
                camera.getLocation()
        );
    }

    @Test
    void shouldResetOrientation() {

        cameraControl.rotate(
                FastMath.HALF_PI,
                FastMath.QUARTER_PI
        );

        cameraControl.resetOrientation();

        assertEquals(0f, cameraControl.getYaw(), 0.0001f);
        assertEquals(0f, cameraControl.getPitch(), 0.0001f);

        assertEquals(
                Vector3f.UNIT_Z,
                camera.getDirection()
        );
    }


    @Test
    void shouldKeepCameraAxesOrthogonalWithoutUnwantedRoll() {
        cameraControl.rotate(0.73f, 0.41f);

        Vector3f direction = camera.getDirection();
        Vector3f left = camera.getLeft();
        Vector3f up = camera.getUp();

        assertEquals(0f, direction.dot(left), 0.0001f);
        assertEquals(0f, direction.dot(up), 0.0001f);
        assertEquals(0f, left.dot(up), 0.0001f);
        assertEquals(0f, left.y, 0.0001f);
    }


    @Test
    void shouldUseSixtyDegreeHorizontalFieldOfView() {
        float aspect = (float) camera.getWidth() / camera.getHeight();
        float verticalFovRadians = 2f * (float) Math.atan(
                camera.getFrustumTop() / camera.getFrustumNear()
        );
        float horizontalFov = (float) Math.toDegrees(
                2.0 * Math.atan(Math.tan(verticalFovRadians * 0.5f) * aspect)
        );

        assertEquals(60f, cameraControl.getHorizontalFovDegrees(), 0.0001f);
        assertEquals(60f, horizontalFov, 0.01f);
    }

    @Test
    void shouldKeepWorldVerticalAxisStableWhileLookingAround() {
        cameraControl.rotate(1.1f, 0.65f);

        Vector3f up = camera.getUp();
        Vector3f direction = camera.getDirection();
        Vector3f left = camera.getLeft();

        assertEquals(0f, direction.dot(up), 0.0001f);
        assertEquals(0f, direction.dot(left), 0.0001f);
        assertEquals(0f, up.dot(left), 0.0001f);
        assertTrue(up.y > 0f, "La parte superior de la cámara debe seguir orientada hacia arriba.");
    }

    @Test
    void shouldReturnAssociatedCameraAndPlayer() {

        assertSame(camera, cameraControl.getCamera());
        assertSame(player, cameraControl.getPlayer());
    }
}
