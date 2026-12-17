
package com.hollowmaze.entity.creatures.susurrante.model;

import com.jme3.asset.AssetManager;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

/**
 * Construye la representación psicológica de El Susurrante.
 *
 * Esta representación conserva la identidad anatómica de la
 * criatura, pero presenta una postura plegada, comprimida
 * y asimétrica.
 *
 * Es una representación visual independiente del modelo físico.
 * No contiene comportamiento ni inteligencia propios.
 */
public final class PsychologicalModelBuilder {

    private PsychologicalModelBuilder() {
    }

    /**
     * Genera el modelo psicológico.
     *
     * Se utiliza una nueva instancia de la geometría física
     * como base y se aplican transformaciones independientes.
     */
    public static Node create(AssetManager assetManager) {

        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager cannot be null."
            );
        }

        Node root = PhysicalModelBuilder.create(assetManager);
        root.setName("Susurrante_PsychologicalModel");

        compressSilhouette(root);
        foldTorso(root);
        distortHeadAndNeck(root);
        foldArms(root);
        distortLegs(root);

        return root;
    }

    /**
     * Comprime ligeramente la silueta general.
     */
    private static void compressSilhouette(Node root) {

        root.setLocalScale(
                0.92f,
                0.96f,
                0.90f
        );
    }

    /**
     * Pliega el torso en direcciones diferentes.
     */
    private static void foldTorso(Node root) {

        rotate(
                root,
                "Physical_Thorax",
                0.62f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Thorax",
                new Vector3f(0.035f, -0.12f, 0.13f)
        );

        rotate(
                root,
                "Physical_Abdomen",
                -0.82f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Abdomen",
                new Vector3f(0.12f, 0.035f, 0.16f)
        );

        rotate(
                root,
                "Physical_Pelvis",
                0.42f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Pelvis",
                new Vector3f(-0.075f, 0.055f, 0.10f)
        );
    }

    /**
     * Desplaza y pliega la cabeza y el cuello.
     */
    private static void distortHeadAndNeck(Node root) {

        rotate(
                root,
                "Physical_Neck",
                -0.65f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Neck",
                new Vector3f(0.13f, -0.13f, 0.12f)
        );

        rotate(
                root,
                "Physical_Head",
                -1.05f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Head",
                new Vector3f(0.16f, -0.22f, 0.20f)
        );

        rotate(
                root,
                "Physical_Left_AuditoryFold",
                0.65f,
                Vector3f.UNIT_Z
        );

        rotate(
                root,
                "Physical_Right_AuditoryFold",
                -0.85f,
                Vector3f.UNIT_Z
        );

        move(
                root,
                "Physical_Left_AuditoryFold",
                new Vector3f(0.12f, -0.12f, 0.20f)
        );

        move(
                root,
                "Physical_Right_AuditoryFold",
                new Vector3f(0.12f, -0.12f, 0.20f)
        );
    }

    /**
     * Cruza y comprime las extremidades superiores.
     */
    private static void foldArms(Node root) {

        for (int side : new int[]{-1, 1}) {

            float inward = -side;

            Vector3f shoulderOffset = new Vector3f(
                    inward * 0.12f,
                    -0.12f,
                    0.13f
            );

            Vector3f upperArmOffset = new Vector3f(
                    inward * 0.20f,
                    -0.10f,
                    0.24f
            );

            Vector3f elbowOffset = new Vector3f(
                    inward * 0.23f,
                    -0.02f,
                    0.27f
            );

            Vector3f forearmOffset = new Vector3f(
                    inward * 0.27f,
                    0.12f,
                    0.30f
            );

            Vector3f handOffset = new Vector3f(
                    inward * 0.28f,
                    0.17f,
                    0.33f
            );

            move(
                    root,
                    "Physical_Shoulder_" + side,
                    shoulderOffset
            );

            move(
                    root,
                    "Physical_UpperArm_" + side,
                    upperArmOffset
            );

            move(
                    root,
                    "Physical_Elbow_" + side,
                    elbowOffset
            );

            move(
                    root,
                    "Physical_Forearm_" + side,
                    forearmOffset
            );

            move(
                    root,
                    "Physical_Hand_" + side,
                    handOffset
            );

            rotate(
                    root,
                    "Physical_UpperArm_" + side,
                    inward * 0.38f,
                    Vector3f.UNIT_Z
            );

            rotate(
                    root,
                    "Physical_Forearm_" + side,
                    inward * 0.70f,
                    Vector3f.UNIT_Z
            );

            rotate(
                    root,
                    "Physical_Hand_" + side,
                    inward * 0.45f,
                    Vector3f.UNIT_Z
            );

            for (int finger = 0; finger < 4; finger++) {

                move(
                        root,
                        "Physical_Finger_" + side + "_" + finger,
                        handOffset.add(
                                inward * 0.025f,
                                -0.02f,
                                0.04f
                        )
                );
            }

            move(
                    root,
                    "Physical_Thumb_" + side,
                    handOffset.add(
                            inward * 0.03f,
                            -0.015f,
                            0.04f
                    )
            );
        }
    }

    /**
     * Modifica la postura de las piernas para producir
     * una base corporal asimétrica.
     */
    private static void distortLegs(Node root) {

        // La pierna izquierda se repliega hacia el centro.
        move(
                root,
                "Physical_Thigh_-1",
                new Vector3f(0.07f, 0.08f, 0.12f)
        );

        move(
                root,
                "Physical_Knee_-1",
                new Vector3f(0.12f, 0.12f, 0.18f)
        );

        move(
                root,
                "Physical_Calf_-1",
                new Vector3f(0.13f, 0.12f, 0.22f)
        );

        move(
                root,
                "Physical_Foot_-1",
                new Vector3f(0.12f, 0.10f, 0.24f)
        );

        // La pierna derecha se desplaza en otra dirección.
        move(
                root,
                "Physical_Thigh_1",
                new Vector3f(-0.09f, 0.035f, -0.08f)
        );

        move(
                root,
                "Physical_Knee_1",
                new Vector3f(-0.14f, 0.07f, -0.13f)
        );

        move(
                root,
                "Physical_Calf_1",
                new Vector3f(-0.17f, 0.12f, -0.16f)
        );

        move(
                root,
                "Physical_Foot_1",
                new Vector3f(-0.18f, 0.13f, -0.18f)
        );

        rotate(
                root,
                "Physical_Thigh_-1",
                0.48f,
                Vector3f.UNIT_Z
        );

        rotate(
                root,
                "Physical_Thigh_1",
                -0.38f,
                Vector3f.UNIT_Z
        );
    }

    private static void move(
            Node root,
            String geometryName,
            Vector3f offset
    ) {
        Spatial spatial = findRequired(root, geometryName);

        spatial.setLocalTranslation(
                spatial.getLocalTranslation().add(offset)
        );
    }

    private static void rotate(
            Node root,
            String geometryName,
            float angle,
            Vector3f axis
    ) {
        Spatial spatial = findRequired(root, geometryName);

        Quaternion rotation = new Quaternion().fromAngleAxis(
                angle,
                axis
        );

        spatial.setLocalRotation(rotation);
    }

    private static Spatial findRequired(
            Node root,
            String geometryName
    ) {
        Spatial spatial = root.getChild(geometryName);

        if (spatial == null) {
            throw new IllegalStateException(
                    "No se encontró la geometría requerida: "
                            + geometryName
            );
        }

        return spatial;
    }
}
