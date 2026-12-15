# Indicador de interacción

## Objetivo

Presentar una indicación contextual, pequeña y discreta cuando Adriel apunta
a un objeto con una acción válida. El indicador no detecta objetos ni ejecuta
acciones: consume la acción resuelta por el sistema de interacción.

## Presentación visual

- La mira central existente se conserva sin duplicarla.
- El indicador aparece ligeramente a la derecha y debajo del centro de la mira.
- La tecla `[E]` se muestra en blanco suave.
- El verbo contextual se muestra en gris claro.
- No se utiliza un panel opaco ni una caja grande.
- La aparición y desaparición se suavizan mediante una transición de opacidad.
- Al perder el objetivo, el indicador se desvanece.
- Al abandonar primera persona, el indicador desaparece.

## Textos

| Acción interna | Texto visible |
|---|---|
| `EXAMINE` | EXAMINAR |
| `PICK_UP` | RECOGER |
| `OPEN` | ABRIR |
| `CLOSE` | CERRAR |
| `ACTIVATE` | ACTIVAR |
| `INVESTIGATE` | INVESTIGAR |
| `USE` | USAR |

## Responsabilidades

- `InteractionExecutor` resuelve la acción que se ejecutaría al pulsar E.
- `InteractionPrompt` traduce esa acción a texto y la dibuja en la interfaz.
- `DevelopmentSceneState` conecta el objetivo actual con el indicador.
- `CursorModeController` conserva la responsabilidad exclusiva de la mira.

La resolución de la acción para la vista previa y para la ejecución utiliza
el mismo método interno. Así se evita mostrar un verbo distinto de la acción
que se ejecutaría realmente.

## Limitación de la escena provisional

La escena de desarrollo actual contiene suelo y paredes, pero todavía no
registra objetos interactuables. Por ello, el indicador ya queda integrado,
pero no aparecerá hasta que un objetivo válido sea registrado. La colocación
de un objeto de prueba y la verificación dentro del juego corresponden a la
siguiente parte de integración.
