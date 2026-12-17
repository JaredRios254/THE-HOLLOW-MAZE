
package com.hollowmaze.entity.creatures.susurrante.model;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;

/**
 * Materiales visuales de El Susurrante.
 *
 * Mantiene los materiales separados de la geometría
 * para facilitar futuras variaciones físicas y psicológicas.
 */
public final class SusurranteMaterials {

    private SusurranteMaterials() {
    }

    public static Material createSkin(AssetManager assetManager) {
        return createLightingMaterial(
                assetManager,
                new ColorRGBA(0.48f, 0.49f, 0.46f, 1f),
                new ColorRGBA(0.15f, 0.15f, 0.14f, 1f),
                new ColorRGBA(0.035f, 0.035f, 0.035f, 1f),
                5f
        );
    }

    public static Material createDarkSkin(AssetManager assetManager) {
        return createLightingMaterial(
                assetManager,
                new ColorRGBA(0.27f, 0.28f, 0.27f, 1f),
                new ColorRGBA(0.075f, 0.078f, 0.075f, 1f),
                new ColorRGBA(0.02f, 0.02f, 0.02f, 1f),
                3f
        );
    }

    private static Material createLightingMaterial(
            AssetManager assetManager,
            ColorRGBA diffuse,
            ColorRGBA ambient,
            ColorRGBA specular,
            float shininess
    ) {
        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager cannot be null."
            );
        }

        Material material = new Material(
                assetManager,
                "Common/MatDefs/Light/Lighting.j3md"
        );

        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", diffuse);
        material.setColor("Ambient", ambient);
        material.setColor("Specular", specular);
        material.setFloat("Shininess", shininess);

        RenderState state = material.getAdditionalRenderState();
        state.setBlendMode(RenderState.BlendMode.Off);
        state.setDepthTest(true);
        state.setDepthWrite(true);
        state.setFaceCullMode(RenderState.FaceCullMode.Off);

        return material;
    }
}
