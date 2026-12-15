# Integración de eventos sonoros del desplazamiento — Parte 4.3

## Objetivo

Generar eventos `FOOTSTEP` independientes del medidor continuo de ruido cuando Adriel recorre una distancia suficiente. La cadencia depende de la distancia real recorrida, no de los FPS ni del número de llamadas a `update`.

## Comportamiento

- Caminar y correr tienen distancias entre pasos y perfiles sonoros configurables por separado.
- Solo se acumula distancia cuando el personaje realmente se desplaza.
- Chocar contra una pared no genera pasos.
- Al detenerse o cambiar entre caminar y correr se reinicia la distancia parcial, evitando pasos acumulados de una cadencia anterior.
- El evento se publica en el `NoiseEventDispatcher` compartido de `GameContext`.
- El origen del evento es la posición mundial del jugador en el momento de la pisada.
- El medidor continuo conserva sus tasas actuales: caminar +2/s y correr +5/s. Los eventos no modifican esos valores.
- No se reproduce audio ni se implementa percepción de entidades en esta etapa.

## Configuración inicial

`MovementSoundConfig` centraliza:

| Parámetro | Caminar | Correr |
|---|---:|---:|
| Distancia entre pasos | 1.4 unidades | 1.0 unidad |
| Intensidad | 18 | 32 |
| Radio de detección | 6 unidades | 10 unidades |
| Duración | 0.18 s | 0.22 s |

Estos valores son provisionales para la primera prueba jugable. Se deben ajustar mediante pruebas de sensación, frecuencia y alcance; no son reglas definitivas del diseño.

## Archivos

- `src/main/java/com/hollowmaze/systems/noise/MovementSoundConfig.java`
- `src/main/java/com/hollowmaze/entity/player/PlayerMovementControl.java`
- `src/main/java/com/hollowmaze/world/DevelopmentSceneState.java`
- `src/test/java/com/hollowmaze/entity/player/PlayerMovementFootstepEventTest.java`

## Pruebas

La prueba de integración verifica la cadencia por distancia, perfiles distintos al correr, ausencia de pasos cuando el movimiento está bloqueado y origen espacial del evento.
