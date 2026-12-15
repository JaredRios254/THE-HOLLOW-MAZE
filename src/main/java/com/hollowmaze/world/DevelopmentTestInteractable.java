package com.hollowmaze.world;

import com.hollowmaze.systems.interaction.Interactable;
import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.interaction.InteractionResult;

import java.util.Set;

/**
 * Objeto temporal de desarrollo para comprobar la interacción completa
 * dentro de la escena 3D. No representa un objeto definitivo de la historia.
 */
public final class DevelopmentTestInteractable implements Interactable {

    private static final String INTERACTION_ID = "development.test-cabinet";
    private static final String DISPLAY_NAME = "Gabinete de prueba";
    private static final float INTERACTION_DISTANCE = 2.5f;
    private static final Set<InteractionAction> AVAILABLE_ACTIONS =
            Set.of(InteractionAction.EXAMINE);

    private int examinationCount;

    @Override
    public String getInteractionId() {
        return INTERACTION_ID;
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    @Override
    public float getInteractionDistance() {
        return INTERACTION_DISTANCE;
    }

    @Override
    public Set<InteractionAction> getAvailableActions() {
        return AVAILABLE_ACTIONS;
    }

    @Override
    public InteractionAction getPrimaryAction() {
        return InteractionAction.EXAMINE;
    }

    @Override
    public boolean canInteract(InteractionAction action) {
        return action == InteractionAction.EXAMINE;
    }

    @Override
    public InteractionResult interact(InteractionAction action) {
        if (!canInteract(action)) {
            return InteractionResult.rejected(
                    "El gabinete no admite esa acción."
            );
        }

        examinationCount++;
        return InteractionResult.success(
                "Has examinado el gabinete de prueba. Interacciones: "
                        + examinationCount
        );
    }

    public int getExaminationCount() {
        return examinationCount;
    }
}
