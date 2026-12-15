
package com.hollowmaze.world;

import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

/**
 * Construye una escena tridimensional provisional.
 *
 * La geometría se genera directamente desde GameMap.
 * Cada celda del mapa ocupa una unidad en X y Z.
 *
 * Las celdas transitables representan el suelo.
 * Las celdas bloqueadas representan paredes.
 */
public final class DevelopmentScene {

    public static final float TEST_OBJECT_CENTER_X = 1.5f;
    public static final float TEST_OBJECT_CENTER_Z = 3.75f;
    public static final float TEST_OBJECT_HALF_WIDTH = 0.32f;
    public static final float TEST_OBJECT_HALF_DEPTH = 0.24f;

    private DevelopmentScene() {
    }

    /**
     * Crea el mapa provisional de desarrollo.
     *
     * @return mapa de prueba
     */
    public static GameMap createDefaultMap() {

        return new GameMap(
                "###########",
                "#.........#",
                "#.........#",
                "#...#.....#",
                "#...#.....#",
                "#...#.....#",
                "#.........#",
                "#.....##..#",
                "#.........#",
                "#.........#",
                "###########"
        );
    }

    /**
     * Construye una escena utilizando el mapa indicado.
     *
     * @param assetManager administrador de recursos
     * @param map mapa lógico del escenario
     * @return nodo raíz de la escena
     */
    public static Node create(
            AssetManager assetManager,
            GameMap map
    ) {

        if (assetManager == null || map == null) {
            throw new IllegalArgumentException(
                    "El administrador de recursos y el mapa son obligatorios."
            );
        }

        Node scene = new Node("DevelopmentScene");

        createLighting(scene);
        createFloor(scene, assetManager, map);
        createWalls(scene, assetManager, map);

        return scene;
    }

    /**
     * Conserva el método anterior para facilitar
     * la compatibilidad con otros componentes.
     */
    public static Node create(AssetManager assetManager) {

        return create(
                assetManager,
                createDefaultMap()
        );
    }

    /**
     * Crea un gabinete provisional colocado frente a la posición inicial
     * del jugador. Se utiliza únicamente para validar detección, indicador
     * contextual y ejecución con la tecla E.
     *
     * @param assetManager administrador de recursos
     * @return nodo que agrupa la geometría del objeto de prueba
     */
    public static Node createInteractionTestObject(AssetManager assetManager) {
        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "El administrador de recursos no puede ser null."
            );
        }

        Node cabinet = new Node("InteractionTestObject");
        cabinet.setLocalTranslation(TEST_OBJECT_CENTER_X, 0f, TEST_OBJECT_CENTER_Z);

        Geometry body = new Geometry(
                "InteractionTestObject_Body",
                new Box(TEST_OBJECT_HALF_WIDTH, 0.95f, TEST_OBJECT_HALF_DEPTH)
        );
        body.setLocalTranslation(0f, 0.95f, 0f);
        body.setMaterial(createMaterial(
                assetManager,
                new ColorRGBA(0.19f, 0.16f, 0.135f, 1f)
        ));
        cabinet.attachChild(body);

        Geometry frontPanel = new Geometry(
                "InteractionTestObject_FrontPanel",
                new Box(0.20f, 0.45f, 0.012f)
        );
        frontPanel.setLocalTranslation(0f, 1.20f, -0.245f);
        frontPanel.setMaterial(createMaterial(
                assetManager,
                new ColorRGBA(0.31f, 0.255f, 0.19f, 1f)
        ));
        cabinet.attachChild(frontPanel);

        return cabinet;
    }

    private static void createLighting(Node scene) {

        AmbientLight ambient = new AmbientLight();

        ambient.setColor(
                new ColorRGBA(0.16f, 0.18f, 0.22f, 1f)
        );

        scene.addLight(ambient);

        DirectionalLight directional = new DirectionalLight();

        directional.setDirection(
                new Vector3f(-1f, -2f, -1f).normalizeLocal()
        );

        directional.setColor(new ColorRGBA(0.38f, 0.42f, 0.50f, 1f));

        scene.addLight(directional);
    }

    private static void createFloor(
            Node scene,
            AssetManager assetManager,
            GameMap map
    ) {

        float halfWidth = map.getWidth() / 2f;
        float halfHeight = map.getHeight() / 2f;

        Box mesh = new Box(
                halfWidth,
                0.1f,
                halfHeight
        );

        Geometry floor = new Geometry(
                "DevelopmentFloor",
                mesh
        );

        floor.setLocalTranslation(
                halfWidth,
                -0.1f,
                halfHeight
        );

        floor.setMaterial(createMaterial(
                assetManager,
                new ColorRGBA(0.105f, 0.115f, 0.135f, 1f)
        ));

        floor.setShadowMode(RenderQueue.ShadowMode.Off);

        scene.attachChild(floor);
    }

    private static void createWalls(
            Node scene,
            AssetManager assetManager,
            GameMap map
    ) {

        Material wallMaterial = createMaterial(
                assetManager,
                new ColorRGBA(0.205f, 0.225f, 0.255f, 1f)
        );

        for (int z = 0; z < map.getHeight(); z++) {

            for (int x = 0; x < map.getWidth(); x++) {

                if (map.getTile(x, z) == '#') {

                    addWall(
                            scene,
                            "Wall_" + x + "_" + z,
                            new Vector3f(
                                    x + 0.5f,
                                    1.5f,
                                    z + 0.5f
                            ),
                            wallMaterial
                    );
                }
            }
        }
    }

    private static void addWall(
            Node scene,
            String name,
            Vector3f position,
            Material material
    ) {

        Box mesh = new Box(
                0.5f,
                1.5f,
                0.5f
        );

        Geometry wall = new Geometry(name, mesh);

        wall.setLocalTranslation(position);
        wall.setMaterial(material);

        scene.attachChild(wall);
    }

    private static Material createMaterial(
            AssetManager assetManager,
            ColorRGBA color
    ) {

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Light/Lighting.j3md"
        );

        material.setBoolean("UseMaterialColors", true);

        ColorRGBA opaqueColor = color.clone();
        opaqueColor.a = 1f;
        ColorRGBA ambientColor = opaqueColor.mult(0.35f);
        // El multiplicador de iluminación no debe reducir el canal alfa.
        ambientColor.a = 1f;

        material.setColor("Diffuse", opaqueColor);
        material.setColor("Ambient", ambientColor);
        material.setColor("Specular", new ColorRGBA(0.12f, 0.13f, 0.16f, 1f));
        material.setFloat("Shininess", 8f);

        // La geometría debe ser opaca y escribir profundidad en el búfer.
        material.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Off);
        material.getAdditionalRenderState().setDepthTest(true);
        material.getAdditionalRenderState().setDepthWrite(true);
        // Conserva visibles ambas caras si la cámara llega a cruzar una superficie.
        material.getAdditionalRenderState().setFaceCullMode(
                RenderState.FaceCullMode.Off
        );

        return material;
    }
}
