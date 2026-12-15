# Changelog

## [0.1.0] - Etapa 1.11, Parte 3
### Added
- Componente visual `NoiseIndicator` para representar el nivel de ruido en el HUD.
- Icono de altavoz y tres barras con bandas gris, verde, amarillo y rojo.
- Pruebas unitarias para la correspondencia entre nivel y barras.
- Documentación del indicador y sus límites de integración.

### Notes
- El componente permanece desacoplado de `NoiseSystem`, eventos sonoros, jugador y entidades.
- La integración y ubicación definitiva dentro del HUD quedan para una parte posterior.

## Etapa 1.11 — Parte 4.1: integración del ruido de desplazamiento

- Se conecta `NoiseSystem` al movimiento real del jugador mediante inyección de dependencia.
- Caminar acumula 2 puntos de ruido por segundo y correr 5 puntos por segundo, usando el tiempo efectivo de actualización.
- Solo se acumula ruido cuando el personaje cambia realmente de posición; pulsar movimiento contra una colisión no genera ruido de desplazamiento.
- El medidor disminuye cuando el personaje permanece quieto y no disminuye durante un paso en el que sí se desplazó.
- `DevelopmentSceneState` comparte una única instancia de `NoiseSystem` entre movimiento y HUD.
- Se incorpora el indicador de ruido a la escena, sobre la barra de resistencia, y se oculta fuera del modo de primera persona.
- Se agregan pruebas de integración para caminar, correr y disminución en reposo.
- El agacharse, el ruido de objetos y la publicación de eventos espaciales quedan pendientes: el proyecto aún no dispone de mecánica de agacharse ni de metadatos de sonido por objeto, y no se inventan radios o duraciones.

## Etapa 1.11 — Parte 4.2: integración de ruido en interacciones

### Added
- Perfiles de ruido opcionales por acción de cada objeto interactuable.
- Procesamiento del medidor y publicación opcional de eventos espaciales tras interacciones exitosas.
- Origen de eventos calculado desde la posición mundial del objeto.
- Pruebas para interacciones silenciosas, rechazadas, con medidor y con evento.

### Design
- Los objetos permanecen silenciosos por defecto.
- No se asignan radios, intensidades ni duraciones universales sin definir cada emisor.


## Etapa 1.11 — Parte 4.3

- Centralizado `NoiseEventDispatcher` en `GameContext` como servicio compartido.
- `DevelopmentSceneState` reutiliza la instancia del contexto para los eventos de interacción.
- Añadido `NoiseEventDispatcher.clear()` para liberar eventos y suscriptores al destruir el contexto.
- Añadidas pruebas de acceso compartido y liberación del ciclo de vida.
- Sin cambios en parámetros de ruido, movimiento, stamina, audio o IA.

## [0.1.0] - Parte 4.3 — Eventos sonoros del desplazamiento

- Se incorporó `MovementSoundConfig` para configurar cadencia y perfil sonoro de pasos al caminar y correr.
- `PlayerMovementControl` acumula distancia real y publica eventos `FOOTSTEP` mediante el dispatcher compartido.
- Se evita generar pasos al estar quieto o contra una colisión; se reinicia la distancia parcial al detenerse o cambiar de cadencia.
- Se añadieron pruebas de integración y documentación específica.
- Los parámetros iniciales de intensidad, radio, duración y distancia son provisionales y quedan sujetos a pruebas jugables.
