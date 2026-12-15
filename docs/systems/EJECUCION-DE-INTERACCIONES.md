# Etapa 1.9 — Parte 3: Ejecución de interacciones

## Objetivo

Conectar la tecla `E` con el objetivo seleccionado por `InteractionSystem`, sin mezclar detección, entrada, lógica de objetos ni presentación.

## Componentes

- `InteractionSystem`: detecta y mantiene el objetivo que está frente a la cámara.
- `InteractionExecutor`: resuelve y ejecuta una acción válida del objeto.
- `InteractionController`: coordina detección y entrada; solo ejecuta en el flanco de pulsación de `E`.
- `Interactable`: conserva la lógica específica de cada objeto y puede declarar una acción principal mediante `getPrimaryAction()`.
- `DevelopmentSceneState`: integra el controlador con el ciclo de actualización del escenario.

## Resolución de acciones

1. Si el objeto declara una acción principal y esta está disponible y permitida, se ejecuta.
2. Si no declara una acción principal válida, se usa el orden predeterminado: `OPEN`, `CLOSE`, `PICK_UP`, `ACTIVATE`, `INVESTIGATE`, `EXAMINE`, `USE`.
3. Si no hay una acción ejecutable, la interacción se rechaza sin llamar a `interact`.
4. Si el objeto devuelve `null` o lanza una excepción, se registra el error y se devuelve un resultado rechazado.

Los objetos que admitan más de una acción deberían implementar `getPrimaryAction()` para que la intención sea explícita y no dependa del orden de una colección.

## Entrada y repetición

- `E` se ejecuta una sola vez al pasar de liberada a presionada.
- Mantener `E` no repite la acción.
- Soltar y volver a pulsar permite una nueva interacción.
- Fuera del modo de primera persona se limpia la selección y no se ejecutan acciones.

## Límites de esta parte

Esta parte no implementa todavía el mensaje visual, animaciones, sonido, inventario, apertura física de puertas ni lectura de documentos. Los resultados quedan disponibles para que la interfaz de la Parte 4 pueda presentarlos.

## Pruebas

- `InteractionExecutorTest`: selección de acción principal, prioridad de respaldo, acciones no disponibles, resultado nulo y excepciones.
- `InteractionControllerTest`: detección, pulsación única, tecla mantenida, nueva pulsación, modo deshabilitado y ausencia de objetivo.

Comando de validación desde la raíz del proyecto:

```bash
mvn clean test
```
