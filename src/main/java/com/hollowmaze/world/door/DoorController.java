
package com.hollowmaze.world.door;

import java.util.Objects;

/**
 * Controla el ciclo lógico de una puerta.
 *
 * No administra geometría, animación ni colisiones.
 * Esas responsabilidades se integrarán posteriormente.
 */
public final class DoorController {

    private final DoorConfig config;

    private DoorState state;
    private float openProgress;

    public DoorController(DoorConfig config) {

        this.config = Objects.requireNonNull(
                config,
                "Door config cannot be null"
        );

        state = config.startsLocked()
                ? DoorState.LOCKED
                : DoorState.CLOSED;

        openProgress = 0f;
    }

    /**
     * Solicita abrir la puerta.
     *
     * @return true si la solicitud fue aceptada.
     */
    public boolean requestOpen() {

        if (state == DoorState.LOCKED) {
            return false;
        }

        if (state == DoorState.OPEN
                || state == DoorState.OPENING) {
            return true;
        }

        state = DoorState.OPENING;

        return true;
    }

    /**
     * Solicita cerrar la puerta.
     *
     * @return true si la solicitud fue aceptada.
     */
    public boolean requestClose() {

        if (state == DoorState.LOCKED) {
            return false;
        }

        if (state == DoorState.CLOSED
                || state == DoorState.CLOSING) {
            return true;
        }

        state = DoorState.CLOSING;

        return true;
    }

    /**
     * Desbloquea una puerta bloqueada.
     *
     * @return true si estaba bloqueada y se desbloqueó.
     */
    public boolean unlock() {

        if (state != DoorState.LOCKED) {
            return false;
        }

        state = DoorState.CLOSED;
        openProgress = 0f;

        return true;
    }

    /**
     * Bloquea una puerta únicamente cuando está cerrada.
     *
     * @return true si se bloqueó correctamente.
     */
    public boolean lock() {

        if (state != DoorState.CLOSED) {
            return false;
        }

        state = DoorState.LOCKED;

        return true;
    }

    /**
     * Actualiza el progreso de apertura o cierre.
     */
    public void update(float tpf) {

        if (!Float.isFinite(tpf) || tpf < 0f) {
            throw new IllegalArgumentException(
                    "Delta time must be finite and non-negative"
            );
        }

        if (tpf == 0f) {
            return;
        }

        switch (state) {

            case OPENING -> updateOpening(tpf);

            case CLOSING -> updateClosing(tpf);

            case CLOSED, OPEN, LOCKED -> {
                // Estados estables.
            }
        }
    }

    private void updateOpening(float tpf) {

        openProgress += tpf / config.openingDurationSeconds();

        if (openProgress >= 1f) {

            openProgress = 1f;
            state = DoorState.OPEN;
        }
    }

    private void updateClosing(float tpf) {

        openProgress -= tpf / config.closingDurationSeconds();

        if (openProgress <= 0f) {

            openProgress = 0f;
            state = DoorState.CLOSED;
        }
    }

    public DoorState getState() {
        return state;
    }

    /**
     * Progreso de apertura entre 0 y 1.
     */
    public float getOpenProgress() {
        return openProgress;
    }

    public boolean isOpen() {
        return state == DoorState.OPEN;
    }

    public boolean isClosed() {
        return state == DoorState.CLOSED
                || state == DoorState.LOCKED;
    }

    public boolean isLocked() {
        return state == DoorState.LOCKED;
    }

    public boolean isTransitioning() {
        return state == DoorState.OPENING
                || state == DoorState.CLOSING;
    }

    public boolean isPassable() {
        return state == DoorState.OPEN;
    }

    public DoorConfig getConfig() {
        return config;
    }
}
