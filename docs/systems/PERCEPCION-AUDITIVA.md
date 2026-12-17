# Percepción auditiva — infraestructura base

## Objetivo

Esta parte prepara una capa de percepción auditiva reutilizable, separada de las entidades y de su inteligencia artificial. Permite que distintos observadores tengan capacidades auditivas configurables sin cambiar los eventos que emiten el jugador y los objetos.

## Perfil auditivo

`HearingProfile` es un record inmutable con dos parámetros:

- `rangeMultiplier`: multiplica el radio de detección declarado por cada `NoiseEvent`. Debe ser finito y mayor que cero.
- `minimumIntensity`: intensidad mínima aceptada, entre 0 y 100.

`HearingProfile.neutral()` conserva el radio original del evento y no añade un umbral de intensidad. No representa el perfil definitivo de ninguna criatura.

## Evaluación de percepción

`NoisePerception` recibe un perfil y proporciona:

- `canHear(event, listenerPosition)`: comprueba que la intensidad alcance el umbral y que la posición esté dentro del radio efectivo.
- `findAudibleEvents(events, listenerPosition)`: filtra una colección y devuelve una lista inmutable en el orden original.

La distancia se calcula en tres dimensiones. El límite exacto del radio se considera perceptible. Ambas condiciones (intensidad y distancia) deben cumplirse.

Radio efectivo:

`radio del evento × multiplicador del perfil`

No se modifica el `NoiseEvent`, su intensidad, su radio original ni el `NoiseEventRegistry`.

## Gestión de la cola de publicación

Los eventos se entregan de forma síncrona a los suscriptores de `NoiseEventDispatcher`. `GameContext` mantiene el `NoiseEventRegistry` suscrito, por lo que los eventos con duración positiva ya quedan almacenados en el registro.

`DevelopmentSceneState` descarta la cola temporal de publicación al final de cada actualización, después de que los emisores del ciclo hayan publicado sus eventos. Esto evita que `pendingEvents` crezca indefinidamente. Los sistemas que necesiten recibir eventos deben suscribirse al distribuidor; los que necesiten consultar sonidos vigentes deben consultar el registro.

Los eventos instantáneos (duración cero) siguen sin permanecer en el registro. Pueden ser recibidos por los suscriptores en el momento de publicación.

## Límites deliberados

Esta parte NO implementa:

- Entidades concretas ni perfiles auditivos definitivos.
- Oclusión por paredes, puertas u otros obstáculos.
- Atenuación por materiales, distancia o geometría más allá del multiplicador configurable.
- Acústica por habitaciones o reverberación.
- Priorización, investigación, persecución o cualquier comportamiento de IA.
- Reproducción de audio.

El radio y la intensidad siguen siendo los valores declarados por cada evento; el perfil solo determina si un observador hipotético puede percibirlo.

## Pruebas

`NoisePerceptionTest` verifica umbral de intensidad, multiplicador de alcance, combinación de ambas condiciones, límites, resultados inmutables y validaciones. `GameContextTest` verifica que descartar la cola temporal no elimine los eventos activos del registro.
