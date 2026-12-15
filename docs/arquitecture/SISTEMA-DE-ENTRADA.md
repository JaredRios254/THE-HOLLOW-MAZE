# Sistema de entrada — THE HOLLOW MAZE

## 1. Objetivo

El sistema de entrada centraliza la recepción y gestión de las acciones del jugador.

Su responsabilidad es traducir las entradas físicas del usuario en acciones reconocibles por los sistemas del juego, evitando que cada componente tenga que registrar directamente sus propias teclas.

Está construido sobre el sistema de entrada de jMonkeyEngine.

## 2. Arquitectura

El sistema está compuesto por tres elementos principales:

- `InputAction`: enumera las acciones disponibles.
- `InputBindings`: relaciona las acciones con sus controles físicos.
- `GameInputHandler`: registra los controles en jMonkeyEngine y mantiene su estado.

El `GameContext` crea y expone estos componentes para que los demás sistemas puedan acceder a ellos.

## 3. Acciones disponibles

| Acción | Control predeterminado |
|---|---|
| `MOVE_FORWARD` | W |
| `MOVE_BACKWARD` | S |
| `STRAFE_LEFT` | A |
| `STRAFE_RIGHT` | D |
| `INTERACT` | E |
| `PAUSE` | ESC |

Las acciones están definidas en:

`src/main/java/com/hollowmaze/input/InputAction.java`

## 4. Configuración de controles

La clase `InputBindings` almacena la relación entre cada acción y sus controles.

Archivo:

`src/main/java/com/hollowmaze/input/InputBindings.java`

Actualmente contiene las asignaciones predeterminadas. La reasignación de controles se podrá incorporar posteriormente sin modificar los sistemas que consumen las acciones.

## 5. Registro y estado de entrada

La clase `GameInputHandler` implementa `ActionListener`.

Archivo:

`src/main/java/com/hollowmaze/input/GameInputHandler.java`

Responsabilidades:

- Registrar los mappings en `InputManager`.
- Asociar cada mapping con una acción.
- Actualizar el estado de las acciones al recibir eventos.
- Consultar si una acción está presionada.
- Reiniciar los estados.
- Eliminar listeners y mappings al destruirse.

El prefijo utilizado para los mappings es:

`hollowmaze.action.`

## 6. Integración con GameContext

El contexto compartido crea una instancia de `InputBindings` y una instancia de `GameInputHandler`.

Ambos componentes se pueden consultar mediante:

- `getInputBindings()`
- `getGameInputHandler()`

Esto evita que cada sistema cree su propio registro de controles.

## 7. Liberación de recursos

`GameContext` dispone de los métodos:

- `destroy()`: libera el manejador de entrada.
- `isDestroyed()`: indica si el contexto ya fue destruido.

La operación de destrucción es idempotente: ejecutarla más de una vez no repite la limpieza.

`HollowMazeApplication.destroy()` invoca la limpieza del contexto antes de llamar a `super.destroy()`.

## 8. Pruebas

Las pruebas se encuentran en:

- `src/test/java/com/hollowmaze/input/InputBindingsTest.java`
- `src/test/java/com/hollowmaze/input/GameInputHandlerTest.java`
- `src/test/java/com/hollowmaze/core/GameContextInputTest.java`

Se comprueban:

- Acciones y controles predeterminados.
- Validación de dependencias.
- Registro de mappings.
- Estados presionado y liberado.
- Ignorar mappings desconocidos.
- Reinicio de estados.
- Eliminación de listeners y mappings.
- Destrucción repetida.
- Integración con el contexto compartido.

## 9. Estado actual y futuras ampliaciones

El sistema ya cuenta con registro centralizado y consulta del estado de las acciones.

Todavía no implementa:

- Movimiento del personaje.
- Interacción con objetos del escenario.
- Apertura del menú de pausa.
- Reasignación de controles desde opciones.
- Acciones diferenciadas de pulsación inicial y liberación.
- Controles de mando.

Estas funcionalidades se integrarán en sus respectivas etapas, sin mezclar la gestión de entradas con la lógica de cada sistema.

## 10. Validación

Última validación registrada:

- Comando: `mvn clean test`
- Pruebas ejecutadas: 102
- Fallos: 0
- Errores: 0
- Omitidas: 0
- Resultado: `BUILD SUCCESS`

También se comprobó el inicio y cierre de la aplicación mediante:

`mvn exec:java`

El contexto compartido liberó correctamente el sistema de entrada durante el cierre.