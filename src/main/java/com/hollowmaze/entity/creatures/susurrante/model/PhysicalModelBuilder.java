
package com.hollowmaze.entity.creatures.susurrante.model;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye la primera identidad física de El Susurrante.
 *
 * La geometría se genera proceduralmente.
 * No utiliza modelos externos.
 */
public final class PhysicalModelBuilder {

    public static final float MODEL_HEIGHT = 2.05f;

    private static final int RADIAL_SEGMENTS = 20;
    private static final int ELLIPSOID_RINGS = 16;

    private PhysicalModelBuilder() {
    }

    /**
     * Construye el modelo físico completo.
     *
     * La posición del nodo raíz representa los pies
     * de la criatura sobre el suelo.
     */
    public static Node create(AssetManager assetManager) {

        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager cannot be null."
            );
        }

        Node root = new Node("Susurrante_PhysicalModel");

        var skin = SusurranteMaterials.createSkin(assetManager);
        var darkSkin = SusurranteMaterials.createDarkSkin(assetManager);

        createTorso(root, skin, darkSkin);
        createNeckAndHead(root, skin, darkSkin);
        createArms(root, skin);
        createLegs(root, skin, darkSkin);

        return root;
    }

    private static void createTorso(
            Node root,
            com.jme3.material.Material skin,
            com.jme3.material.Material darkSkin
    ) {
        addEllipsoid(
                root,
                "Physical_Thorax",
                new Vector3f(0f, 1.22f, 0f),
                new Vector3f(0.205f, 0.37f, 0.145f),
                skin
        );

        addEllipsoid(
                root,
                "Physical_Abdomen",
                new Vector3f(0f, 0.99f, 0.005f),
                new Vector3f(0.15f, 0.28f, 0.125f),
                darkSkin
        );

        addEllipsoid(
                root,
                "Physical_Pelvis",
                new Vector3f(0f, 0.77f, 0f),
                new Vector3f(0.19f, 0.19f, 0.14f),
                skin
        );

        // El torso se inclina ligeramente hacia delante.
        root.getChild("Physical_Thorax").setLocalRotation(
        new com.jme3.math.Quaternion().fromAngleAxis(
                -0.10f,
                Vector3f.UNIT_Z
        )
);
    }

    private static void createNeckAndHead(
            Node root,
            com.jme3.material.Material skin,
            com.jme3.material.Material darkSkin
    ) {
        addTube(
                root,
                "Physical_Neck",
                new Vector3f(0f, 1.43f, 0f),
                new Vector3f(0f, 1.72f, 0.025f),
                0.095f,
                0.075f,
                skin
        );

        addEllipsoid(
                root,
                "Physical_Head",
                new Vector3f(0f, 1.82f, 0.045f),
                new Vector3f(0.125f, 0.225f, 0.12f),
                skin
        );

        // Pliegues laterales discretos: no son orejas convencionales.
        addTube(
                root,
                "Physical_Left_AuditoryFold",
                new Vector3f(-0.105f, 1.76f, 0.015f),
                new Vector3f(-0.13f, 1.91f, 0.045f),
                0.035f,
                0.022f,
                darkSkin
        );

        addTube(
                root,
                "Physical_Right_AuditoryFold",
                new Vector3f(0.105f, 1.76f, 0.015f),
                new Vector3f(0.13f, 1.91f, 0.045f),
                0.035f,
                0.022f,
                darkSkin
        );
    }

    private static void createArms(
            Node root,
            com.jme3.material.Material skin
    ) {
        for (int side : new int[]{-1, 1}) {

            float s = side;

            Vector3f shoulder = new Vector3f(
                    s * 0.19f, 1.38f, 0f
            );

            Vector3f elbow = new Vector3f(
                    s * 0.30f, 0.96f, 0.035f
            );

            Vector3f wrist = new Vector3f(
                    s * 0.36f, 0.58f, 0.10f
            );

            Vector3f hand = new Vector3f(
                    s * 0.39f, 0.43f, 0.13f
            );

            addEllipsoid(
                    root,
                    "Physical_Shoulder_" + side,
                    shoulder,
                    new Vector3f(0.105f, 0.15f, 0.105f),
                    skin
            );

            addTube(
                    root,
                    "Physical_UpperArm_" + side,
                    shoulder,
                    elbow,
                    0.085f,
                    0.055f,
                    skin
            );

            addEllipsoid(
                    root,
                    "Physical_Elbow_" + side,
                    elbow,
                    new Vector3f(0.06f, 0.065f, 0.06f),
                    skin
            );

            addTube(
                    root,
                    "Physical_Forearm_" + side,
                    elbow,
                    wrist,
                    0.055f,
                    0.032f,
                    skin
            );

            addTube(
                    root,
                    "Physical_Hand_" + side,
                    wrist,
                    hand,
                    0.034f,
                    0.027f,
                    skin
            );

            createFingers(root, skin, side, hand);
        }
    }

    private static void createFingers(
            Node root,
            com.jme3.material.Material skin,
            int side,
            Vector3f hand
    ) {
        for (int finger = 0; finger < 4; finger++) {

            float spread = (finger - 1.5f) * 0.024f;

            Vector3f start = hand.add(
                    side * spread,
                    -0.015f,
                    0f
            );

            Vector3f end = start.add(
                    side * spread * 0.55f,
                    -0.105f - (finger % 2) * 0.025f,
                    0.015f
            );

            addTube(
                    root,
                    "Physical_Finger_" + side + "_" + finger,
                    start,
                    end,
                    0.014f,
                    0.008f,
                    skin
            );
        }

        Vector3f thumbStart = hand.add(
                side * 0.025f,
                -0.025f,
                0f
        );

        Vector3f thumbEnd = thumbStart.add(
                side * 0.065f,
                -0.055f,
                0.025f
        );

        addTube(
                root,
                "Physical_Thumb_" + side,
                thumbStart,
                thumbEnd,
                0.017f,
                0.009f,
                skin
        );
    }

    private static void createLegs(
            Node root,
            com.jme3.material.Material skin,
            com.jme3.material.Material darkSkin
    ) {
        for (int side : new int[]{-1, 1}) {

            float s = side;

            Vector3f hip = new Vector3f(
                    s * 0.105f, 0.76f, 0f
            );

            Vector3f knee = new Vector3f(
                    s * 0.14f, 0.40f, 0.015f
            );

            Vector3f ankle = new Vector3f(
                    s * 0.16f, 0.105f, 0.025f
            );

            Vector3f foot = new Vector3f(
                    s * 0.16f, 0.055f, 0.12f
            );

            addTube(
                    root,
                    "Physical_Thigh_" + side,
                    hip,
                    knee,
                    0.105f,
                    0.065f,
                    skin
            );

            addEllipsoid(
                    root,
                    "Physical_Knee_" + side,
                    knee,
                    new Vector3f(0.07f, 0.075f, 0.07f),
                    darkSkin
            );

            addTube(
                    root,
                    "Physical_Calf_" + side,
                    knee,
                    ankle,
                    0.065f,
                    0.035f,
                    skin
            );

            addEllipsoid(
                    root,
                    "Physical_Foot_" + side,
                    foot,
                    new Vector3f(0.065f, 0.055f, 0.13f),
                    darkSkin
            );
        }
    }

    private static void addEllipsoid(
            Node root,
            String name,
            Vector3f center,
            Vector3f radii,
            com.jme3.material.Material material
    ) {
        Mesh mesh = createEllipsoidMesh(radii);

        Geometry geometry = new Geometry(name, mesh);
        geometry.setMaterial(material);
        geometry.setLocalTranslation(center);

        root.attachChild(geometry);
    }

    private static Mesh createEllipsoidMesh(Vector3f radii) {

        List<Float> positions = new ArrayList<>();
        List<Float> normals = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int ring = 0; ring <= ELLIPSOID_RINGS; ring++) {

            float v = (float) ring / ELLIPSOID_RINGS;
            float latitude = (float) (Math.PI * v);

            for (int segment = 0; segment <= RADIAL_SEGMENTS; segment++) {

                float u = (float) segment / RADIAL_SEGMENTS;
                float longitude = (float) (Math.PI * 2.0 * u);

                float x = (float) (
                        Math.sin(latitude) * Math.cos(longitude)
                );

                float y = (float) Math.cos(latitude);

                float z = (float) (
                        Math.sin(latitude) * Math.sin(longitude)
                );

                positions.add(x * radii.x);
                positions.add(y * radii.y);
                positions.add(z * radii.z);

                Vector3f normal = new Vector3f(
                        x / radii.x,
                        y / radii.y,
                        z / radii.z
                ).normalizeLocal();

                normals.add(normal.x);
                normals.add(normal.y);
                normals.add(normal.z);
            }
        }

        int stride = RADIAL_SEGMENTS + 1;

        for (int ring = 0; ring < ELLIPSOID_RINGS; ring++) {
            for (int segment = 0; segment < RADIAL_SEGMENTS; segment++) {

                int a = ring * stride + segment;
                int b = a + stride;

                indices.add(a);
                indices.add(b);
                indices.add(a + 1);

                indices.add(a + 1);
                indices.add(b);
                indices.add(b + 1);
            }
        }

        return createMesh(positions, normals, indices);
    }

    private static void addTube(
            Node root,
            String name,
            Vector3f start,
            Vector3f end,
            float startRadius,
            float endRadius,
            com.jme3.material.Material material
    ) {
        Mesh mesh = createTubeMesh(
                start,
                end,
                startRadius,
                endRadius
        );

        Geometry geometry = new Geometry(name, mesh);
        geometry.setMaterial(material);

        root.attachChild(geometry);
    }

    private static Mesh createTubeMesh(
            Vector3f start,
            Vector3f end,
            float startRadius,
            float endRadius
    ) {
        Vector3f direction = end.subtract(start).normalizeLocal();

        Vector3f reference = Math.abs(direction.dot(Vector3f.UNIT_Y)) < 0.9f
                ? Vector3f.UNIT_Y
                : Vector3f.UNIT_X;

        Vector3f axisX = direction.cross(reference).normalizeLocal();
        Vector3f axisZ = direction.cross(axisX).normalizeLocal();

        List<Float> positions = new ArrayList<>();
        List<Float> normals = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int ring = 0; ring <= 1; ring++) {

            Vector3f center = ring == 0 ? start : end;
            float radius = ring == 0 ? startRadius : endRadius;

            for (int segment = 0; segment <= RADIAL_SEGMENTS; segment++) {

                float angle = (float) (
                        Math.PI * 2.0 * segment / RADIAL_SEGMENTS
                );

                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);

                Vector3f normal = axisX.mult(cos)
                        .addLocal(axisZ.mult(sin))
                        .normalizeLocal();

                Vector3f vertex = center.add(
                        normal.mult(radius)
                );

                positions.add(vertex.x);
                positions.add(vertex.y);
                positions.add(vertex.z);

                normals.add(normal.x);
                normals.add(normal.y);
                normals.add(normal.z);
            }
        }

        int stride = RADIAL_SEGMENTS + 1;

        for (int segment = 0; segment < RADIAL_SEGMENTS; segment++) {

            int a = segment;
            int b = segment + stride;

            indices.add(a);
            indices.add(a + 1);
            indices.add(b);

            indices.add(a + 1);
            indices.add(b + 1);
            indices.add(b);
        }

        return createMesh(positions, normals, indices);
    }

    private static Mesh createMesh(
            List<Float> positions,
            List<Float> normals,
            List<Integer> indices
    ) {
        float[] positionArray = new float[positions.size()];
        float[] normalArray = new float[normals.size()];
        int[] indexArray = new int[indices.size()];

        for (int i = 0; i < positions.size(); i++) {
            positionArray[i] = positions.get(i);
        }

        for (int i = 0; i < normals.size(); i++) {
            normalArray[i] = normals.get(i);
        }

        for (int i = 0; i < indices.size(); i++) {
            indexArray[i] = indices.get(i);
        }

        Mesh mesh = new Mesh();
        mesh.setMode(Mesh.Mode.Triangles);

        mesh.setBuffer(
                VertexBuffer.Type.Position,
                3,
                BufferUtils.createFloatBuffer(positionArray)
        );

        mesh.setBuffer(
                VertexBuffer.Type.Normal,
                3,
                BufferUtils.createFloatBuffer(normalArray)
        );

        mesh.setBuffer(
                VertexBuffer.Type.Index,
                3,
                BufferUtils.createIntBuffer(indexArray)
        );

        mesh.updateBound();
        mesh.updateCounts();

        return mesh;
    }
}
