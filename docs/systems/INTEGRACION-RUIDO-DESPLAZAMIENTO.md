# Integración del ruido de desplazamiento — Parte 4.1

## Alcance

Esta parte conecta el medidor de ruido con el desplazamiento efectivo del jugador y actualiza el indicador visual del HUD. No modifica las reglas de stamina, velocidades, colisiones ni controles.

## Fuentes conectadas

| Estado de movimiento | Ruido añadido |
|---|---:|
| Caminar (avance, retroceso o desplazamiento lateral) | 2 puntos/segundo |
| Correr (sprint permitido mientras avanza) | 5 puntos/segundo |
| Quieto o bloqueado por una colisión | 0 puntos/segundo |

La fuente se considera activa únicamente si la posición del jugador cambia durante la actualización. Esto evita generar ruido por mantener una tecla contra una pared.

## Acumulación y disminución

`PlayerMovementControl` recibe la instancia compartida de `NoiseSystem`. Después de calcular y resolver las colisiones, compara la posición anterior y posterior:

- Si hubo desplazamiento, añade ruido con `NoiseSource.WALKING` o `NoiseSource.RUNNING` y suspende la disminución durante ese paso.
- Si no hubo desplazamiento, llama a `NoiseSystem.update(deltaTime, false)` para permitir la disminución aprobada.

El tiempo utilizado es el mismo tiempo efectivo que usa el movimiento (limitado por el máximo de actualización existente), para mantener sincronizados desplazamiento y ruido.

## HUD

`DevelopmentSceneState` crea una única instancia de `NoiseSystem`, la comparte con el control de movimiento y actualiza `NoiseIndicator` desde su nivel actual. El indicador se coloca en la zona inferior izquierda, encima del indicador de resistencia, y se oculta cuando no está activo el modo de primera persona.

## Límites y trabajo pendiente

- No se implementa el agacharse: `InputAction` y el control de movimiento actuales no contienen esa mecánica.
- No se asigna ruido automáticamente a `EXAMINE`, `OPEN` u otras acciones genéricas. Los objetos todavía no declaran qué sonido producen ni si la acción fue cuidadosa o brusca.
- `NoiseEventDispatcher` permanece independiente. No se publican eventos de pasos por cuadro ni sonidos de objetos hasta definir emisores, cadencia, intensidad, radio y duración.
- No se implementa IA, percepción ni reacción de entidades.
