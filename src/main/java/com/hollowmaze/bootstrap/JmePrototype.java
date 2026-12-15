
package com.hollowmaze.bootstrap;

import com.jme3.app.SimpleApplication;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;

public final class JmePrototype extends SimpleApplication {

    public static void main(String[] args) {
        JmePrototype application = new JmePrototype();

        AppSettings settings = new AppSettings(true);
        settings.setTitle("THE HOLLOW MAZE - Prototipo jMonkeyEngine");
        settings.setResolution(1280, 720);
        settings.setVSync(true);

        application.setSettings(settings);
        application.setShowSettings(false);
        application.start();
    }

    @Override
    public void simpleInitApp() {
        viewPort.setBackgroundColor(
                new ColorRGBA(0.025f, 0.025f, 0.035f, 1f)
        );

        cam.setLocation(new Vector3f(0f, 2.5f, 8f));
        cam.lookAt(Vector3f.ZERO, Vector3f.UNIT_Y);

        flyCam.setMoveSpeed(5f);

        createTestCube();
        createTestFloor();

        setDisplayFps(true);
        setDisplayStatView(true);
    }

    private void createTestCube() {
        Box mesh = new Box(1f, 1f, 1f);
        Geometry cube = new Geometry("ValidationCube", mesh);

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        material.setColor(
                "Color",
                new ColorRGBA(0.25f, 0.55f, 0.75f, 1f)
        );

        cube.setMaterial(material);
        rootNode.attachChild(cube);
    }

    private void createTestFloor() {
        Box mesh = new Box(8f, 0.1f, 8f);
        Geometry floor = new Geometry("ValidationFloor", mesh);

        floor.setLocalTranslation(0f, -1.2f, 0f);

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        material.setColor(
                "Color",
                new ColorRGBA(0.16f, 0.16f, 0.19f, 1f)
        );

        floor.setMaterial(material);
        rootNode.attachChild(floor);
    }
}
