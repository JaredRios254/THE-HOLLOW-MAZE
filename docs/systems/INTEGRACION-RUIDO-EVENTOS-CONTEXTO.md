# Etapa 1.11 — Parte 4.3: eventos sonoros en el contexto compartido

## Objetivo

Centralizar el ciclo de vida del `NoiseEventDispatcher` en `GameContext`, evitando que el distribuidor pertenezca exclusivamente a `DevelopmentSceneState`.

## Cambios

- `GameContext` crea una única instancia de `NoiseEventDispatcher` y la expone mediante `getNoiseEventDispatcher()`.
- `DevelopmentSceneState` obtiene esa instancia compartida y la entrega a `InteractionNoiseProcessor`.
- `NoiseEventDispatcher.clear()` elimina eventos pendientes y suscriptores, y reinicia los identificadores.
- `GameContext.destroy()` libera el distribuidor junto con el sistema de entrada.
- Se agregan pruebas para verificar que el contexto exponga la misma instancia y que la destruya correctamente.

## Ciclo de vida

El contexto es el propietario del distribuidor. Los estados y sistemas pueden publicar eventos o suscribirse mientras el contexto esté activo, pero no deben crear distribuidores paralelos para el mismo mundo. Al destruir el contexto, se eliminan los eventos pendientes y los listeners registrados.

`DevelopmentSceneState.cleanup()` únicamente libera su referencia local; no destruye el distribuidor porque el contexto puede seguir activo y otros estados podrían utilizarlo.

## Alcance y límites

Esta parte no genera nuevos sonidos ni modifica la acumulación del medidor. No agrega cadencia de pasos, intensidades, radios, duraciones, audio, detección ni IA. Esas decisiones se implementarán cuando se definan sus parámetros y consumidores.
