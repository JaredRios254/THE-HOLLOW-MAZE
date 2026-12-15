# Integración del ruido con las interacciones

## Objetivo

Permitir que cada objeto declare explícitamente el ruido de cada acción que
realiza Adriel. El sistema de interacción no supone que todas las acciones
producen ruido.

## Comportamiento

- Una interacción rechazada nunca modifica el medidor ni publica eventos.
- Una interacción exitosa consulta el perfil de ruido declarado para la acción.
- Si no existe perfil, la interacción permanece silenciosa.
- El perfil puede aumentar únicamente el medidor, o aumentar el medidor y
  publicar un evento espacial.
- El origen del evento es la posición mundial del objeto interactuado.
- La intensidad, el radio y la duración del evento son datos explícitos del
  perfil del objeto. No existen valores globales inventados.

## API

`Interactable.getNoiseProfile(InteractionAction)` devuelve `Optional.empty()`
por defecto. Las implementaciones que produzcan ruido pueden devolver un
`InteractionNoiseProfile` con:

- `NoiseAction`: categoría y rango aprobado del medidor.
- `amount`: cantidad concreta dentro del rango de esa categoría.
- `NoiseEventProfile` opcional: tipo, intensidad, radio y duración del sonido.

`InteractionNoiseProcessor` procesa el perfil únicamente después de que la
acción haya terminado correctamente. `InteractionController` conserva su
constructor anterior para pruebas y usos que no requieren integración, y
acepta el procesador como dependencia opcional.

## Estado de la escena de desarrollo

El gabinete temporal continúa declarando únicamente `EXAMINE` y no tiene un
perfil de ruido. Examinarlo no aumenta el medidor ni publica eventos. Esto es
intencional: los perfiles se asignarán cuando existan objetos y acciones con
comportamiento sonoro definido.

## Límites

Esta integración no implementa IA, detección de entidades, reproducción de
sonido, superficies, agacharse, ni radios/duraciones universales. Los eventos
quedan disponibles en `NoiseEventDispatcher` para los sistemas futuros.
