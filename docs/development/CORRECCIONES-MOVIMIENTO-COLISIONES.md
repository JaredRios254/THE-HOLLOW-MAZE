# Correcciones de movimiento, colisiones y cámara

## Velocidades

Las velocidades se expresan en una escala de configuración de 0 a 100. La conversión actual es 0.05 unidades del mundo por segundo por cada punto de la escala:

| Acción | Escala | Velocidad del mundo |
|---|---:|---:|
| Adelante (W) | 50 | 2.5 unidades/s |
| Sprint (W + Shift izquierdo) | 80 | 4.0 unidades/s |
| Reversa (S) | 30 | 1.5 unidades/s |
| Lateral (A/D) | 50 | 2.5 unidades/s |

El sprint solo se aplica al avanzar. El desplazamiento diagonal se limita a la velocidad del eje activo más rápido.

## Colisiones

- El jugador se representa horizontalmente mediante un círculo cuyo radio procede de `PlayerCharacter`.
- Cada celda bloqueada del `GameMap` se trata como una caja de una unidad alineada con los ejes.
- Se retiró el margen adicional que detenía al jugador antes del radio físico.
- El desplazamiento se subdivide en pasos de hasta 0.025 unidades para reducir el riesgo de atravesar paredes.
- Cuando una diagonal queda bloqueada, se intenta el movimiento por los ejes para permitir deslizarse junto a las paredes.

## Geometría

El material de la escena provisional desactiva el descarte de caras para que las caras interiores de las paredes sigan siendo visibles en situaciones límite. Esto es una protección de renderizado; la colisión lógica sigue siendo la responsable de impedir que el jugador entre en las paredes.

## Cámara

La orientación se compone con una rotación de yaw alrededor del eje vertical del mundo y una rotación de pitch alrededor del eje X local. Esto evita introducir roll involuntario al mirar alrededor. La sensibilidad inicial del ratón se redujo de 1.8 a 1.0.

La distorsión asociada a la cordura no se implementa todavía; el control de cámara normal debe permanecer estable.

## Validación pendiente en el equipo de desarrollo

Desde la raíz del proyecto ejecutar:

```powershell
mvn clean test
mvn exec:java
```

En la ventana del juego comprobar avance, sprint con Shift izquierdo, reversa, desplazamiento lateral, contacto frontal con paredes, deslizamiento por sus bordes y esquinas, y rotación horizontal/vertical de la cámara. Estas comprobaciones visuales deben realizarse además de las pruebas automatizadas.
