# Colisiones del mundo y atmósfera base

## Principio de diseño

La colisión física y la interacción son propiedades independientes. Un objeto puede ser sólido e interactuable, sólido sin interacción, atravesable e interactuable o atravesable sin interacción.

## Clasificación inicial

| Elemento | Colisión | Interacción |
|---|---|---|
| Paredes y estructura | Sólida | Normalmente no |
| Gabinete de prueba | Sólida | Examinar |
| Puerta cerrada | Sólida | Abrir |
| Puerta abierta | Se retira o cambia su volumen sólido | Cerrar |
| Documentos, fotografías y pistas | Atravesable | Examinar |
| Objetos recogibles | Atravesable | Recoger |
| Partículas y efectos | Atravesable | Normalmente no |
| Mobiliario decorativo | Sólida si ocupa espacio jugable | Opcional |
| Entidades | Según comportamiento y diseño | Según entidad |

Esta tabla define criterios para futuros objetos; no significa que todos esos sistemas u objetos ya estén implementados.

## Implementación actual

- `GameMap` continúa resolviendo las paredes estructurales.
- `CollisionWorld` administra volúmenes rectangulares adicionales sobre el plano XZ.
- `CollisionBox` describe un volumen mediante identificador, modo, centro y semidimensiones.
- `CollisionMode.SOLID` bloquea al jugador.
- `CollisionMode.PASS_THROUGH` permite atravesar el volumen.
- `PlayerMovementControl` consulta ambos niveles: mapa estructural y `CollisionWorld`.
- La selección por raycast y el contrato `Interactable` siguen siendo independientes.

El gabinete temporal de desarrollo se registra como `SOLID` y conserva su contrato de interacción `EXAMINE`. Un documento futuro podrá registrarse como `PASS_THROUGH` y seguir siendo examinable.

Para una puerta dinámica, la implementación deberá retirar el collider al abrirla y volver a registrarlo al cerrarla. La animación visual y la lógica de estado de puerta se añadirán en su etapa correspondiente.

## Atmósfera visual provisional

La escena de desarrollo utiliza ahora:
- iluminación ambiental reducida y fría;
- luz direccional azul grisácea;
- materiales desaturados y oscuros;
- niebla ligera de distancia corta para reducir la visibilidad del fondo.

La niebla se aplica mediante `FilterPostProcessor` y `FogFilter`. Es una base de ambientación, no la dirección artística final. Se mantiene una carga gráfica moderada y no se agregan todavía sombras dinámicas costosas, texturas finales, música ni efectos de sonido provisionales.

## Validación pendiente

Ejecutar `mvn clean test` y después `mvn exec:java`. En la prueba visual:
1. caminar hacia el gabinete y comprobar que el jugador se detiene;
2. acercarse lo suficiente para que aparezca `[E] EXAMINAR`;
3. pulsar E y comprobar que la interacción sigue funcionando;
4. observar que el escenario es más oscuro y frío, pero conserva visibilidad.

La validación en ejecución real es necesaria para ajustar la intensidad de la niebla y la iluminación según la pantalla y el renderizador del equipo.
