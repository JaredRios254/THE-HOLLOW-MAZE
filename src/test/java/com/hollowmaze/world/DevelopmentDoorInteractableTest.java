
package com.hollowmaze.world;

import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.interaction.InteractionNoiseProfile;
import com.hollowmaze.systems.interaction.InteractionResult;
import com.hollowmaze.systems.noise.NoiseAction;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.world.door.DoorConfig;
import com.hollowmaze.world.door.DoorController;
import com.hollowmaze.world.door.DoorState;
import com.hollowmaze.world.door.DoorSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DevelopmentDoorInteractableTest {

    private static final String DOOR_ID =
            "development.susurrante.door";

    private CollisionWorld collisionWorld;
    private DoorSystem doorSystem;
    private DevelopmentDoorInteractable interactable;

    @BeforeEach
    void setUp() {

        collisionWorld = new CollisionWorld();
        doorSystem = new DoorSystem(collisionWorld);

        registerDoor(false);

        interactable = new DevelopmentDoorInteractable(
                doorSystem,
                DOOR_ID
        );
    }

    @Test
    void shouldExposeStableInteractionIdentity() {

        assertEquals(
                DOOR_ID,
                interactable.getInteractionId()
        );

        assertEquals(
                "Puerta",
                interactable.getDisplayName()
        );

        assertEquals(
                2.5f,
                interactable.getInteractionDistance()
        );
    }

    @Test
    void shouldOfferOpenOnlyWhenDoorIsClosed() {

        assertEquals(
                Set.of(InteractionAction.OPEN),
                interactable.getAvailableActions()
        );

        assertEquals(
                InteractionAction.OPEN,
                interactable.getPrimaryAction()
        );

        assertTrue(
                interactable.canInteract(InteractionAction.OPEN)
        );

        assertFalse(
                interactable.canInteract(InteractionAction.CLOSE)
        );
    }

    @Test
    void shouldNotOpenDoorWithoutExplicitInteraction() {

        assertEquals(
                Optional.of(DoorState.CLOSED),
                doorSystem.getState(DOOR_ID)
        );

        assertEquals(
                Set.of(InteractionAction.OPEN),
                interactable.getAvailableActions()
        );

        assertEquals(
                Optional.of(DoorState.CLOSED),
                doorSystem.getState(DOOR_ID),
                "Consultar las acciones no debe abrir la puerta."
        );

        assertTrue(
                collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe permanecer mientras no exista interacción."
        );
    }

    @Test
    void shouldOpenDoorAfterExplicitInteraction() {

        InteractionResult result = interactable.interact(
                InteractionAction.OPEN
        );

        assertTrue(result.successful());

        assertEquals(
                Optional.of(DoorState.OPENING),
                doorSystem.getState(DOOR_ID)
        );

        assertTrue(
                collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe permanecer durante la apertura."
        );
    }

    @Test
    void shouldRemoveCollisionOnlyAfterOpeningCompletes() {

        InteractionResult result = interactable.interact(
                InteractionAction.OPEN
        );

        assertTrue(result.successful());

        doorSystem.update(1.2f);

        assertEquals(
                Optional.of(DoorState.OPEN),
                doorSystem.getState(DOOR_ID)
        );

        assertTrue(
                collisionWorld.get(DOOR_ID).isEmpty(),
                "La puerta deja de bloquear el paso al quedar abierta."
        );

        assertEquals(
                Set.of(InteractionAction.CLOSE),
                interactable.getAvailableActions(),
                "Una puerta abierta debe ofrecer CERRAR."
        );
    }

    @Test
    void shouldNotAllowRepeatedInteractionWhileOpening() {

        InteractionResult firstResult = interactable.interact(
                InteractionAction.OPEN
        );

        assertTrue(firstResult.successful());

        assertFalse(
                interactable.canInteract(InteractionAction.OPEN)
        );

        assertTrue(
                interactable.getAvailableActions().isEmpty()
        );

        InteractionResult secondResult = interactable.interact(
                InteractionAction.OPEN
        );

        assertFalse(
                secondResult.successful()
        );
    }

    @Test
    void shouldOfferCloseOnlyWhenDoorIsOpen() {

        openDoor();

        assertEquals(
                Set.of(InteractionAction.CLOSE),
                interactable.getAvailableActions()
        );

        assertEquals(
                InteractionAction.CLOSE,
                interactable.getPrimaryAction()
        );

        assertTrue(
                interactable.canInteract(InteractionAction.CLOSE)
        );

        assertFalse(
                interactable.canInteract(InteractionAction.OPEN)
        );
    }

    @Test
    void shouldBeginClosingAfterExplicitInteraction() {

        openDoor();

        InteractionResult result = interactable.interact(
                InteractionAction.CLOSE
        );

        assertTrue(
                result.successful(),
                "La interacción de cierre debe aceptarse."
        );

        assertEquals(
                Optional.of(DoorState.CLOSING),
                doorSystem.getState(DOOR_ID)
        );

        assertTrue(
                collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe restaurarse al comenzar el cierre."
        );

        assertFalse(
                collisionWorld.canOccupy(
                        4.5f,
                        5.5f,
                        0.2f
                ),
                "La puerta debe volver a bloquear el paso."
        );
    }

    @Test
    void shouldNotAllowRepeatedInteractionWhileClosing() {

        openDoor();

        assertTrue(
                interactable.interact(
                        InteractionAction.CLOSE
                ).successful()
        );

        assertTrue(
                interactable.getAvailableActions().isEmpty(),
                "No debe ofrecer acciones durante CLOSING."
        );

        assertNull(
                interactable.getPrimaryAction()
        );

        assertFalse(
                interactable.canInteract(InteractionAction.CLOSE)
        );

        InteractionResult repeatedResult = interactable.interact(
                InteractionAction.CLOSE
        );

        assertFalse(
                repeatedResult.successful()
        );
    }

    @Test
    void shouldReturnToClosedStateAfterClosingCompletes() {

        openDoor();

        InteractionResult closeResult = interactable.interact(
                InteractionAction.CLOSE
        );

        assertTrue(closeResult.successful());

        doorSystem.update(1f);

        assertEquals(
                Optional.of(DoorState.CLOSED),
                doorSystem.getState(DOOR_ID)
        );

        assertTrue(
                collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe permanecer después del cierre."
        );

        assertEquals(
                Set.of(InteractionAction.OPEN),
                interactable.getAvailableActions(),
                "La puerta cerrada debe ofrecer nuevamente ABRIR."
        );
    }

    @Test
    void shouldAllowOpeningAgainAfterClosingCompletes() {

        openDoor();

        assertTrue(
                interactable.interact(
                        InteractionAction.CLOSE
                ).successful()
        );

        doorSystem.update(1f);

        assertEquals(
                Optional.of(DoorState.CLOSED),
                doorSystem.getState(DOOR_ID)
        );

        InteractionResult reopenResult = interactable.interact(
                InteractionAction.OPEN
        );

        assertTrue(
                reopenResult.successful()
        );

        assertEquals(
                Optional.of(DoorState.OPENING),
                doorSystem.getState(DOOR_ID)
        );
    }

    @Test
    void shouldRejectUnsupportedActions() {

        InteractionResult result = interactable.interact(
                InteractionAction.EXAMINE
        );

        assertFalse(result.successful());

        assertEquals(
                Optional.of(DoorState.CLOSED),
                doorSystem.getState(DOOR_ID)
        );
    }

    @Test
    void shouldNotAllowInteractionWithLockedDoor() {

        doorSystem.clear();

        registerDoor(true);

        assertEquals(
                Optional.of(DoorState.LOCKED),
                doorSystem.getState(DOOR_ID)
        );

        assertTrue(
                interactable.getAvailableActions().isEmpty()
        );

        assertNull(
                interactable.getPrimaryAction()
        );

        assertFalse(
                interactable.canInteract(InteractionAction.OPEN)
        );

        assertFalse(
                interactable.interact(
                        InteractionAction.OPEN
                ).successful()
        );

        assertEquals(
                Optional.of(DoorState.LOCKED),
                doorSystem.getState(DOOR_ID)
        );
    }

    @Test
    void shouldHandleUnavailableDoorWithoutOfferingActions() {

        doorSystem.clear();

        assertTrue(
                interactable.getAvailableActions().isEmpty()
        );

        assertNull(
                interactable.getPrimaryAction()
        );

        assertFalse(
                interactable.canInteract(InteractionAction.OPEN)
        );

        assertFalse(
                interactable.canInteract(InteractionAction.CLOSE)
        );
    }

    @Test
    void shouldDeclareCarefulDoorOpeningNoise() {

        InteractionNoiseProfile profile =
                interactable.getNoiseProfile(
                        InteractionAction.OPEN
                ).orElseThrow();

        assertEquals(
                NoiseAction.OPEN_DOOR_CAREFULLY,
                profile.action()
        );

        assertEquals(
                8f,
                profile.amount(),
                0.0001f
        );

        assertTrue(profile.eventProfile().isPresent());

        assertEquals(
                NoiseEventType.DOOR,
                profile.eventProfile().orElseThrow().type()
        );

        assertEquals(
                25f,
                profile.eventProfile().orElseThrow().intensity(),
                0.0001f
        );
    }

    @Test
    void shouldDeclareCarefulDoorClosingNoise() {

        InteractionNoiseProfile profile =
                interactable.getNoiseProfile(
                        InteractionAction.CLOSE
                ).orElseThrow();

        assertEquals(
                NoiseAction.CLOSE_DOOR_CAREFULLY,
                profile.action()
        );

        assertEquals(
                8f,
                profile.amount(),
                0.0001f
        );

        assertTrue(profile.eventProfile().isPresent());

        assertEquals(
                NoiseEventType.DOOR,
                profile.eventProfile().orElseThrow().type()
        );

        assertEquals(
                25f,
                profile.eventProfile().orElseThrow().intensity(),
                0.0001f
        );
    }

    @Test
    void shouldRejectNoiseProfilesForUnsupportedActions() {

        assertTrue(
                interactable.getNoiseProfile(
                        InteractionAction.EXAMINE
                ).isEmpty()
        );

        assertTrue(
                interactable.getNoiseProfile(
                        InteractionAction.PICK_UP
                ).isEmpty()
        );
    }

    @Test
    void shouldAcceptOnlyTheConfiguredCarefulClosingNoiseAmount() {

        assertTrue(
                NoiseAction.CLOSE_DOOR_CAREFULLY.accepts(8f)
        );

        assertFalse(
                NoiseAction.CLOSE_DOOR_CAREFULLY.accepts(7f)
        );

        assertFalse(
                NoiseAction.CLOSE_DOOR_CAREFULLY.accepts(9f)
        );
    }

    private void openDoor() {

        InteractionResult result = interactable.interact(
                InteractionAction.OPEN
        );

        assertTrue(
                result.successful(),
                "La puerta debe abrirse correctamente."
        );

        doorSystem.update(1.2f);

        assertEquals(
                Optional.of(DoorState.OPEN),
                doorSystem.getState(DOOR_ID)
        );
    }

    private void registerDoor(boolean locked) {

        DoorController controller = new DoorController(
                new DoorConfig(
                        DOOR_ID,
                        1.2f,
                        1f,
                        locked
                )
        );

        CollisionBox box = new CollisionBox(
                DOOR_ID,
                CollisionMode.SOLID,
                4.5f,
                5.5f,
                0.08f,
                0.42f
        );

        doorSystem.register(
                controller,
                box
        );
    }
}
