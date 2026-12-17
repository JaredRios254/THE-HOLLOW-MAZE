# Integración del registro de eventos sonoros

## Etapa 1.11 — Parte 4.6

### Responsabilidades

`GameContext` administra dos servicios relacionados, pero con funciones distintas:

- `NoiseEventDispatcher`: crea y distribuye los eventos publicados por los sistemas emisores.
- `NoiseEventRegistry`: conserva los eventos de duración positiva mientras sigan vigentes y permite consultarlos.

El contexto registra una única suscripción (`noiseEventRegistry::onEvent`) durante su construcción. Por ello, los eventos publicados mediante `getNoiseEventDispatcher()` llegan automáticamente al registro. No se deben crear registros paralelos ni añadir otra suscripción desde la escena.

### Orden de actualización

`DevelopmentSceneState.update(tpf)` llama a `gameContext.updateNoiseEvents(tpf)` al inicio del ciclo. Después actualiza movimiento e interacciones, que pueden publicar nuevos eventos.

Este orden hace que el tiempo transcurrido del ciclo actual se descuente de eventos que ya existían, no de los que se crean durante ese mismo ciclo. El registro se actualiza una sola vez por llamada de actualización de la escena.

### Destrucción

`GameContext.destroy()` retira explícitamente la suscripción, limpia los eventos activos y finalmente limpia el distribuidor. La operación conserva la idempotencia del método `destroy()`. Intentar avanzar el registro después de destruir el contexto produce `IllegalStateException`.

### Pruebas incorporadas

- El contexto expone una sola instancia compartida del registro.
- Un evento publicado llega automáticamente al registro.
- La actualización del contexto hace avanzar y expirar la duración del evento.
- La destrucción del contexto limpia los eventos activos.
- No se permite actualizar eventos después de destruir el contexto.

### Límites

Esta integración todavía no determina qué entidad escucha un evento. No implementa oclusión acústica, atenuación, prioridades, persecución, investigación ni reproducción de audio. La consulta espacial sigue siendo una utilidad independiente que los futuros sistemas de percepción podrán utilizar.
