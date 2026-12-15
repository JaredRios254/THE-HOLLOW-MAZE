# Correcciones de colisión y cámara

## Colisión de paredes

La detección ahora se calcula contra los segmentos expuestos del contorno de las celdas sólidas. Las caras internas entre bloques contiguos dejan de generar esquinas de colisión independientes. El jugador se representa mediante un círculo de su radio configurado y puede acercarse a la pared hasta la separación geométrica real.

## Opacidad de las superficies

El color ambiental se escala para iluminación, pero su canal alfa se fuerza nuevamente a 1. La multiplicación RGB anterior también reducía alfa a 0.35, lo que podía contribuir al aspecto translúcido. El material declara explícitamente mezcla desactivada y escritura/prueba de profundidad activadas.

## Cámara en primera persona

La orientación se calcula mediante un vector de dirección y el eje vertical del mundo, evitando acumular rotaciones Euler y evitando roll. Se configura un campo de visión horizontal de 60 grados, aproximación al campo central de visión, no una simulación literal de la visión humana. La proyección se recalcula si cambia la resolución.

La distorsión visual de cordura deberá implementarse posteriormente como un efecto independiente; no se mezcla con la cámara normal.

## Validación pendiente

Ejecutar `mvn clean test` y después `mvn exec:java`. La apariencia final de las paredes y la sensación de cámara requieren confirmación visual en el equipo del usuario.
