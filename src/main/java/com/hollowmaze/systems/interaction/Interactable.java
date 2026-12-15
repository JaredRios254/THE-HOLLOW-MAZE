package com.hollowmaze.systems.interaction;

import java.util.Set;
import java.util.Optional;

/**
 * Contrato común para cualquier elemento del mundo con el que Adriel
 * pueda interactuar.
 *
 * Las implementaciones conservan la lógica propia del objeto. Este
 * contrato no abre puertas, recoge objetos ni modifica inventarios por
 * sí mismo: únicamente define cómo el sistema solicita esas acciones.
 */
public interface Interactable {

    /**
     * Identificador único y estable del objeto dentro del escenario.
     * No debe depender del texto que se muestra al jugador.
     */
    String getInteractionId();

    /** Nombre descriptivo del objeto para sistemas internos e interfaz. */
    String getDisplayName();

    /**
     * Distancia máxima, en unidades del mundo, a la que este objeto
     * permite interactuar. Debe ser un valor positivo y finito.
     */
    float getInteractionDistance();

    /**
     * Acciones que el objeto puede ofrecer en su estado actual.
     * La implementación debe devolver una colección no nula.
     */
    Set<InteractionAction> getAvailableActions();

    /**
     * Acción principal que debe ejecutarse al pulsar el botón de interacción.
     * Puede devolver null para permitir que InteractionExecutor elija entre
     * las acciones válidas mediante su prioridad predeterminada.
     */
    default InteractionAction getPrimaryAction() {
        return null;
    }

    /**
     * Perfil de ruido opcional para una acción concreta.
     * Por defecto, las interacciones son silenciosas: cada objeto debe declarar
     * explícitamente si una acción produce ruido.
     */
    default Optional<InteractionNoiseProfile> getNoiseProfile(InteractionAction action) {
        return Optional.empty();
    }

    /** Comprueba si una acción concreta puede ejecutarse en este momento. */
    boolean canInteract(InteractionAction action);

    /**
     * Ejecuta la acción solicitada y devuelve su resultado.
     * El argumento no debe ser null y debe pertenecer a las acciones
     * disponibles del objeto.
     */
    InteractionResult interact(InteractionAction action);
}
