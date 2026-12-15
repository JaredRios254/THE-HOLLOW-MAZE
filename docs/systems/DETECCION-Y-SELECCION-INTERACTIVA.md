# Detección y selección de objetos interactuables

## Objetivo

La Parte 2 del sistema de interacción detecta qué objeto está situado frente a la cámara y puede recibir una interacción. Esta parte no ejecuta acciones, no modifica inventarios y no presenta todavía el indicador visual definitivo.

## Componentes

### `InteractionTarget`

Vincula una instancia de `Spatial` de jMonkeyEngine con una implementación de `Interactable`. El `Spatial` puede ser una geometría individual o un nodo que contenga varias geometrías.

### `InteractionSystem`

Responsabilidades:

- Mantener el registro de objetivos interactuables.
- Lanzar un rayo desde la posición y dirección actuales de la cámara.
- Consultar las colisiones del nodo del escenario.
- Seleccionar únicamente el primer objetivo válido que no esté oculto por otra geometría.
- Respetar la distancia global de detección y la distancia particular del objeto.
- Descartar objetivos sin acciones disponibles o cuyas acciones no puedan ejecutarse.
- Limpiar la selección cuando el objetivo desaparece, queda fuera de vista o se desregistra.

## Reglas de detección

1. El rayo se origina en la cámara y apunta en su dirección frontal.
2. La distancia global predeterminada es de 2.5 unidades del mundo.
3. Cada interactuable puede establecer una distancia menor o igual a la distancia global efectiva.
4. Las colisiones se procesan desde la más cercana a la más lejana.
5. Si la primera superficie alcanzada no pertenece a un objetivo registrado, se considera un obstáculo y bloquea la selección de cualquier objeto que esté detrás.
6. Si la primera superficie corresponde a un objetivo registrado pero está fuera de su distancia particular o no tiene acciones válidas, no se selecciona otro objeto que esté detrás de él.
7. Solo puede existir un objetivo seleccionado a la vez.

## Registro

Los objetivos se registran mediante `registerTarget(Spatial, Interactable)`. El `Spatial` debe pertenecer al nodo que se utiliza como raíz de colisiones para que pueda detectarse. Los identificadores deben ser únicos y estables. No se permite registrar dos veces el mismo `Spatial` ni repetir un identificador.

Se utiliza un nodo de colisiones específico del escenario en lugar de consultar indiscriminadamente toda la raíz de la aplicación. Esto evita que elementos ajenos al mundo interactuable, como la interfaz, participen en la detección.

## Actualización

El estado de juego debe llamar a `InteractionSystem.update()` después de actualizar la posición y orientación de la cámara. El resultado actual se consulta con `getCurrentTarget()`.

## Diseño visual y experiencia

La detección no dibuja ni modifica la mira. Su resultado queda disponible para que la futura interfaz HUD muestre una indicación discreta junto al centro de la pantalla. Si no existe un objetivo válido, el HUD conservará únicamente la mira habitual. La presentación, tipografía, animación y textos de acción se implementarán en la Parte 4.

## Límites de esta parte

- No se ejecuta `Interactable.interact()`.
- No se escucha todavía la tecla `E`.
- No se crea inventario ni sistema de documentos.
- No se agrega un objeto de demostración permanente al escenario.
- No se modifica el movimiento, las colisiones físicas del jugador ni el control de cámara.

## Pruebas

`InteractionSystemTest` cubre registro, selección frontal, alcance global y particular, bloqueo por paredes, prioridad del objetivo más cercano, objetivos sin acciones válidas, nodos contenedores, pérdida de línea de visión, desregistro, identificadores duplicados y limpieza del registro.
