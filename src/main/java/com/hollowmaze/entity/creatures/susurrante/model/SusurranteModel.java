
package com.hollowmaze.entity.creatures.susurrante.model;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

/**
 * Administra las apariencias física y psicológica
 * de El Susurrante.
 *
 * Solamente una apariencia permanece visible
 * al mismo tiempo.
 */
public final class SusurranteModel {

    private final Node rootNode;

    private final Node physicalModel;
    private final Node psychologicalModel;

    private SusurranteAppearance currentAppearance;

    public SusurranteModel(AssetManager assetManager) {

        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "AssetManager cannot be null."
            );
        }

        rootNode = new Node("Susurrante_Model");

        physicalModel = PhysicalModelBuilder.create(
                assetManager
        );

        psychologicalModel = PsychologicalModelBuilder.create(
                assetManager
        );

        rootNode.attachChild(physicalModel);
        rootNode.attachChild(psychologicalModel);

        setAppearance(SusurranteAppearance.PHYSICAL);
    }

    public void setAppearance(SusurranteAppearance appearance) {

        if (appearance == null) {
            throw new IllegalArgumentException(
                    "Appearance cannot be null."
            );
        }

        currentAppearance = appearance;

        physicalModel.setCullHint(
                appearance == SusurranteAppearance.PHYSICAL
                        ? Spatial.CullHint.Inherit
                        : Spatial.CullHint.Always
        );

        psychologicalModel.setCullHint(
                appearance == SusurranteAppearance.PSYCHOLOGICAL
                        ? Spatial.CullHint.Inherit
                        : Spatial.CullHint.Always
        );
    }

    public void showPhysicalModel() {
        setAppearance(SusurranteAppearance.PHYSICAL);
    }

    public void showPsychologicalModel() {
        setAppearance(SusurranteAppearance.PSYCHOLOGICAL);
    }

    public Node getRootNode() {
        return rootNode;
    }

    public Node getPhysicalModel() {
        return physicalModel;
    }

    public Node getPsychologicalModel() {
        return psychologicalModel;
    }

    public SusurranteAppearance getCurrentAppearance() {
        return currentAppearance;
    }

    public boolean isPhysicalModelVisible() {
        return currentAppearance == SusurranteAppearance.PHYSICAL;
    }

    public boolean isPsychologicalModelVisible() {
        return currentAppearance == SusurranteAppearance.PSYCHOLOGICAL;
    }

    public void detach() {
        rootNode.removeFromParent();
    }
}
