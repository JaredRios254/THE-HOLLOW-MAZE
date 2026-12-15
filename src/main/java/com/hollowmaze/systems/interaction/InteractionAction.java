package com.hollowmaze.systems.interaction;

/**
 * Acciones que puede ofrecer un objeto interactuable.
 *
 * Estos identificadores representan la intención de la acción.
 * Los textos visibles para el jugador pertenecen a la interfaz,
 * no a este enum.
 */
public enum InteractionAction {

    EXAMINE,
    PICK_UP,
    OPEN,
    CLOSE,
    ACTIVATE,
    INVESTIGATE,
    USE
}
