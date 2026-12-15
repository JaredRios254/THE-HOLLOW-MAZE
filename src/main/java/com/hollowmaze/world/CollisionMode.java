package com.hollowmaze.world;

/**
 * Define si un volumen del mundo bloquea el desplazamiento del jugador.
 *
 * La colisión es independiente de la interacción: un objeto puede ser
 * sólido e interactuable, o atravesable e interactuable.
 */
public enum CollisionMode {
    SOLID,
    PASS_THROUGH
}
