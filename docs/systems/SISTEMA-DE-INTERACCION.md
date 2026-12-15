# Sistema de interacción — THE HOLLOW MAZE

## Etapa 1.9 · Parte 1: contrato de interactuables

### Objetivo

Definir un contrato común para los elementos del escenario que puedan
recibir acciones del jugador, sin mezclar su lógica con la detección física
ni con la presentación de la interfaz.

### Componentes creados

- `Interactable`: contrato que implementarán puertas, documentos, objetos,
  mecanismos y elementos examinables.
- `InteractionAction`: catálogo de intenciones de interacción. No contiene
  textos de interfaz; estos se definirán en la capa visual.
- `InteractionResult`: comunica si una acción terminó correctamente y
  permite devolver un mensaje para que otros sistemas decidan cómo mostrarlo.

### Reglas del contrato

1. Cada objeto expone un identificador estable y único dentro del escenario.
2. El nombre descriptivo no sustituye al identificador.
3. Cada objeto declara su distancia máxima de interacción en unidades del mundo.
4. Las acciones disponibles dependen del estado actual del objeto.
5. `canInteract` permite validar una acción antes de ejecutarla.
6. `interact` ejecuta la lógica propia del objeto y devuelve un resultado.
7. El contrato no depende de la interfaz gráfica ni del sistema de inventario.
8. Los textos visibles y su estilo pertenecen a la interfaz, no al enum de acciones.

### Acciones contempladas

- `EXAMINE`: examinar un elemento.
- `PICK_UP`: recoger un objeto.
- `OPEN` y `CLOSE`: abrir o cerrar elementos.
- `ACTIVATE`: activar mecanismos.
- `INVESTIGATE`: investigar elementos narrativos o del escenario.
- `USE`: utilizar un objeto sobre un objetivo compatible.

### Fuera del alcance de esta parte

La detección por raycasting, la selección del objetivo, el uso de la tecla `E`,
la interfaz de interacción y la integración con inventario/documentos se
implementarán en las partes posteriores de la etapa.

### Pruebas

`InteractionResultTest` comprueba resultados exitosos, rechazados, mensajes
vacíos y rechazo de mensajes nulos.
