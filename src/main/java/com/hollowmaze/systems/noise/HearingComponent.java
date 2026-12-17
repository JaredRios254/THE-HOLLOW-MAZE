
package com.hollowmaze.systems.noise;

import com.jme3.math.Vector3f;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Componente reutilizable que permite a una entidad percibir
 * los eventos de ruido activos desde su posición actual.
 *
 * La posición se obtiene mediante un Supplier para que el
 * componente siempre consulte la ubicación actual de la entidad,
 * sin depender de una clase concreta del juego.
 *
 * No controla el comportamiento de la entidad ni provoca
 * reacciones ante los sonidos detectados.
 */
public final class HearingComponent {

    private final NoiseEventRegistry registry;
    private final HearingProfile profile;
    private final NoisePerception perception;
    private final Supplier<Vector3f> positionSupplier;

    /**
     * Construye un componente de audición.
     *
     * @param registry registro compartido de eventos activos
     * @param profile perfil auditivo de la entidad
     * @param positionSupplier proveedor de la posición actual
     */
    public HearingComponent(
            NoiseEventRegistry registry,
            HearingProfile profile,
            Supplier<Vector3f> positionSupplier
    ) {
        this.registry = Objects.requireNonNull(
                registry,
                "NoiseEventRegistry cannot be null"
        );

        this.profile = Objects.requireNonNull(
                profile,
                "HearingProfile cannot be null"
        );

        this.positionSupplier = Objects.requireNonNull(
                positionSupplier,
                "Position supplier cannot be null"
        );

        this.perception = new NoisePerception(profile);
    }

    /**
     * Devuelve el perfil auditivo del componente.
     *
     * @return perfil auditivo
     */
    public HearingProfile getProfile() {
        return profile;
    }

    /**
     * Comprueba si la entidad puede percibir un evento concreto
     * desde su posición actual.
     *
     * @param event evento que se desea comprobar
     * @return true si el evento es perceptible
     */
    public boolean canHear(NoiseEvent event) {
        Vector3f position = getCurrentPosition();
        return perception.canHear(event, position);
    }

    /**
     * Obtiene todos los eventos activos que la entidad puede
     * percibir desde su posición actual.
     *
     * El resultado conserva el orden del registro y es inmutable.
     *
     * @return lista de eventos audibles
     */
    public List<NoiseEvent> findAudibleEvents() {
        Vector3f position = getCurrentPosition();

        return perception.findAudibleEvents(
                registry.getActiveEvents(),
                position
        );
    }

    /**
     * Obtiene una copia de la posición actual de la entidad.
     *
     * @return posición actual
     */
    private Vector3f getCurrentPosition() {
        Vector3f position = Objects.requireNonNull(
                positionSupplier.get(),
                "Position supplier returned null"
        );

        return position.clone();
    }
}
