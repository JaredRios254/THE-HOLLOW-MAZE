
package com.hollowmaze.world;

import com.hollowmaze.systems.interaction.Interactable;
import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.interaction.InteractionNoiseProfile;
import com.hollowmaze.systems.interaction.InteractionResult;
import com.hollowmaze.systems.noise.NoiseAction;
import com.hollowmaze.systems.noise.NoiseEventProfile;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.world.door.DoorState;
import com.hollowmaze.world.door.DoorSystem;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Representa una puerta interactuable del escenario de desarrollo.
 *
 * El jugador puede abrir una puerta cerrada y cerrar una puerta abierta
 * mediante la tecla de interacción.
 *
 * La apertura y el cierre se delegan a DoorSystem, que mantiene
 * sincronizadas las transiciones y las colisiones.
 *
 * Las entidades conservan su propio mecanismo autónomo de apertura.
 */
public final class DevelopmentDoorInteractable implements Interactable {

    private static final String INTERACTION_ID =
            "development.susurrante.door";

    private static final String DISPLAY_NAME =
            "Puerta";

    private static final float INTERACTION_DISTANCE = 2.5f;

    private static final Set<InteractionAction> OPEN_ACTIONS =
            Set.of(InteractionAction.OPEN);

    private static final Set<InteractionAction> CLOSE_ACTIONS =
            Set.of(InteractionAction.CLOSE);

    private static final InteractionNoiseProfile OPEN_NOISE_PROFILE =
            new InteractionNoiseProfile(
                    NoiseAction.OPEN_DOOR_CAREFULLY,
                    8f,
                    Optional.of(
                            new NoiseEventProfile(
                                    NoiseEventType.DOOR,
                                    25f,
                                    8f,
                                    0.4f
                            )
                    )
            );

    private static final InteractionNoiseProfile CLOSE_NOISE_PROFILE =
            new InteractionNoiseProfile(
                    NoiseAction.CLOSE_DOOR_CAREFULLY,
                    8f,
                    Optional.of(
                            new NoiseEventProfile(
                                    NoiseEventType.DOOR,
                                    25f,
                                    8f,
                                    0.4f
                            )
                    )
            );

    private final DoorSystem doorSystem;
    private final String doorId;

    public DevelopmentDoorInteractable(
            DoorSystem doorSystem,
            String doorId
    ) {
        this.doorSystem = Objects.requireNonNull(
                doorSystem,
                "DoorSystem no puede ser null."
        );

        if (doorId == null || doorId.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador de la puerta es obligatorio."
            );
        }

        this.doorId = doorId;
    }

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

    /**
     * CLOSED ofrece OPEN.
     * OPEN ofrece CLOSE.
     * Los demás estados, incluida una puerta inexistente,
     * no ofrecen acciones.
     */
    @Override
    public Set<InteractionAction> getAvailableActions() {

        DoorState state = getDoorState();

        if (state == null) {
            return Set.of();
        }

        return switch (state) {
            case CLOSED -> OPEN_ACTIONS;
            case OPEN -> CLOSE_ACTIONS;
            default -> Set.of();
        };
    }

    @Override
    public InteractionAction getPrimaryAction() {

        DoorState state = getDoorState();

        if (state == null) {
            return null;
        }

        return switch (state) {
            case CLOSED -> InteractionAction.OPEN;
            case OPEN -> InteractionAction.CLOSE;
            default -> null;
        };
    }

    @Override
    public Optional<InteractionNoiseProfile> getNoiseProfile(
            InteractionAction action
    ) {
        if (action == null) {
            return Optional.empty();
        }

        return switch (action) {
            case OPEN -> Optional.of(OPEN_NOISE_PROFILE);
            case CLOSE -> Optional.of(CLOSE_NOISE_PROFILE);
            default -> Optional.empty();
        };
    }

    @Override
    public boolean canInteract(InteractionAction action) {

        if (action == null) {
            return false;
        }

        DoorState state = getDoorState();

        if (state == null) {
            return false;
        }

        return switch (action) {
            case OPEN -> state == DoorState.CLOSED;
            case CLOSE -> state == DoorState.OPEN;
            default -> false;
        };
    }

    /**
     * Ejecuta exclusivamente la acción válida para el estado actual.
     *
     * La colisión se mantiene durante OPENING y se restaura
     * al comenzar CLOSING, según el comportamiento de DoorSystem.
     */
    @Override
    public InteractionResult interact(InteractionAction action) {

        if (!canInteract(action)) {
            return InteractionResult.rejected(
                    "La puerta no admite esa acción en su estado actual."
            );
        }

        boolean accepted = switch (action) {
            case OPEN -> doorSystem.requestOpen(doorId);
            case CLOSE -> doorSystem.requestClose(doorId);
            default -> false;
        };

        if (!accepted) {
            return InteractionResult.rejected(
                    "No se pudo ejecutar la acción sobre la puerta."
            );
        }

        return switch (action) {
            case OPEN -> InteractionResult.success(
                    "Has comenzado a abrir la puerta."
            );
            case CLOSE -> InteractionResult.success(
                    "Has comenzado a cerrar la puerta."
            );
            default -> InteractionResult.rejected(
                    "Acción no admitida."
            );
        };
    }

    private DoorState getDoorState() {
        return doorSystem.getState(doorId).orElse(null);
    }

    public String getDoorId() {
        return doorId;
    }
}
