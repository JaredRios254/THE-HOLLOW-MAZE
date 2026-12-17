
## Alcance de la Parte 2: eventos sonoros

Esta parte incorpora el registro y la distribución de sonidos individuales. El evento es independiente del valor acumulado del medidor: producir un evento no aumenta automáticamente el medidor y aumentar el medidor no crea automáticamente un evento.

### Datos de cada evento

`NoiseEvent` conserva:

- Identificador secuencial único dentro de la instancia del distribuidor.
- Tipo de sonido (`NoiseEventType`).
- Intensidad entre 0 y 100.
- Radio de detección, expresado en unidades del mundo y mayor que cero.
- Posición de origen en coordenadas X, Y y Z.
- Duración en segundos; cero representa un sonido instantáneo y un valor positivo representa un sonido prolongado.

La posición se copia al crear el evento y al consultarlo para evitar modificaciones externas accidentales.

### Tipos iniciales

`FOOTSTEP`, `DOOR`, `DRAWER`, `DROP`, `IMPACT`, `THROW`, `MECHANISM`, `OBJECT_USE`, `ACCIDENT` y `OTHER`.

Son categorías de clasificación, no comportamientos de IA. Se podrán ampliar cuando se definan sonidos específicos del juego.

### Distribución

`NoiseEventDispatcher`:

- Crea los identificadores secuenciales.
- Conserva los eventos pendientes.
- Notifica a los suscriptores registrados.
- Permite consultar una copia de la cola o consumirla completa con `drainPendingEvents()`.
- Permite registrar y retirar suscriptores.
- Puede limpiar la cola y reiniciar los identificadores con `reset()` sin retirar suscriptores.

Los suscriptores reciben el evento, pero el distribuidor no calcula distancias ni decide qué puede escuchar una entidad. Tampoco implementa persecución, investigación, visión ni percepción. Esas decisiones pertenecen a la futura etapa de inteligencia artificial.

### Valores no fijados todavía

No se establecen radios universales por tipo de sonido. Cada emisor deberá proporcionar intensidad, radio, posición y duración al publicar el evento. Los valores concretos se definirán al diseñar e integrar las acciones y superficies que producen cada sonido. Esto evita inventar distancias de audición antes de contar con el diseño de escenarios y entidades.

### API principal

- `publish(type, intensity, detectionRadius, origin, durationSeconds)`: crea, registra y distribuye un evento.
- `addListener(listener)` / `removeListener(listener)`: administra suscriptores.
- `getPendingEvents()`: consulta una copia inmutable de los eventos pendientes.
- `drainPendingEvents()`: entrega y elimina los eventos pendientes.
- `reset()`: limpia la cola y reinicia los identificadores.

La Parte 2 no conecta todavía los eventos con `NoiseSystem`, `PlayerMovementControl`, objetos interactuables, HUD ni entidades. La integración se realizará en sus etapas correspondientes.

## Perfiles de ruido de interacciones

Las implementaciones de `Interactable` pueden declarar un `InteractionNoiseProfile`
por acción. La ausencia de perfil significa silencio. El perfil puede modificar
el medidor mediante una categoría `NoiseAction` y, opcionalmente, publicar un
`NoiseEvent` con datos espaciales configurados por el objeto. Los eventos usan
la posición mundial del objeto como origen. La integración solo se ejecuta
cuando la interacción devuelve un resultado exitoso.


## Parte 4.3 — Distribuidor compartido

El `NoiseEventDispatcher` es propiedad de `GameContext`. Los sistemas activos deben obtenerlo mediante `getNoiseEventDispatcher()` para compartir una única secuencia de eventos. `GameContext.destroy()` llama a `clear()`, que elimina suscriptores y eventos pendientes y reinicia los identificadores. La limpieza de una escena no destruye este servicio compartido.

## Eventos de pasos (Parte 4.3)

El desplazamiento publica eventos `FOOTSTEP` por distancia recorrida, con configuración separada para caminar y correr. Estos eventos se distribuyen mediante el `NoiseEventDispatcher` compartido y no alteran el medidor acumulado. Consulta `INTEGRACION-EVENTOS-SONOROS-DESPLAZAMIENTO.md` para los parámetros iniciales y las pruebas.

## Detección espacial básica (Parte 4.4)

`NoiseEventDetection` comprueba si una posición está dentro del radio declarado
por un evento y permite filtrar colecciones de eventos alcanzables desde esa
posición. Utiliza distancia euclidiana 3D e incluye el límite exacto del radio.
Es una utilidad geométrica independiente de las entidades; no implementa
oclusiones, atenuación, capacidades auditivas ni reacciones de IA. Consulta
`DETECCION-ESPACIAL-EVENTOS-SONOROS.md`.

## Registro y vigencia temporal de eventos

`NoiseEventRegistry` mantiene eventos activos durante la duración individual definida por cada evento, elimina los expirados y permite consultar cuáles alcanzan una posición mediante `NoiseEventDetection`. Puede recibir eventos como suscriptor de `NoiseEventDispatcher`. No incorpora oclusión, atenuación, reproducción ni IA.


## Integración del registro de eventos (Parte 4.6)

`GameContext` administra una única instancia de `NoiseEventRegistry` junto con
`NoiseEventDispatcher`. El registro se suscribe una sola vez al distribuidor,
por lo que cada evento publicado queda disponible automáticamente mientras
su duración sea positiva.

`DevelopmentSceneState.update(tpf)` avanza el registro al inicio de cada ciclo,
antes de actualizar movimiento e interacciones. Así, los eventos nuevos no
consumen accidentalmente el tiempo del ciclo en el que fueron creados. El
contexto libera el registro y su suscripción durante `destroy()`.

La integración no implementa todavía percepción de entidades, oclusión,
prioridades, reproducción de audio ni decisiones de IA.


## Componente de percepción auditiva

`HearingComponent` proporciona una interfaz reutilizable para que
una entidad consulte los eventos de ruido que puede percibir.

### Responsabilidades

- Consultar el registro compartido de eventos activos.
- Obtener dinámicamente la posición actual de la entidad.
- Aplicar su `HearingProfile`.
- Filtrar eventos mediante `NoisePerception`.
- Devolver únicamente los eventos perceptibles.

### Dependencias

- `NoiseEventRegistry`
- `HearingProfile`
- `NoisePerception`
- `Supplier<Vector3f>`

### Límites

El componente únicamente determina qué eventos puede percibir
una entidad. No implementa investigación, persecución, movimiento,
reacciones, visión, oclusión ni reproducción de audio.

La posición se consulta cada vez que se solicita una detección,
por lo que el componente no necesita conocer la clase concreta
que representa a la entidad.


## Selección de objetivos acústicos

`NoiseTargetSelector` permite seleccionar y conservar un objetivo
de investigación a partir de los eventos perceptibles.

### Reglas

- Selecciona el evento audible más cercano.
- La distancia tiene prioridad sobre la intensidad.
- Un evento nuevo sustituye al objetivo actual únicamente
  cuando está más cerca.
- El objetivo conserva su posición aunque el evento expire.
- La entidad puede cancelar explícitamente su objetivo.
- Los empates conservan el objetivo actual.

La selección utiliza `HearingComponent`, por lo que respeta
el perfil auditivo de la entidad.

La selección de objetivos no implementa movimiento,
navegación ni persecución.
