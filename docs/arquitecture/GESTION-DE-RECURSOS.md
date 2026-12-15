# Gestión centralizada de recursos

**Proyecto:** THE HOLLOW MAZE  
**Etapa:** 1.6 — Gestión centralizada de recursos  
**Estado:** Implementada y validada  
**Motor:** jMonkeyEngine 3.10.0

---

## 1. Objetivo

Establecer un sistema centralizado para cargar y administrar los recursos utilizados durante la ejecución de THE HOLLOW MAZE.

El sistema evita que cada componente tenga que gestionar directamente sus propias instancias del administrador de recursos del motor.

La gestión se realiza mediante `GameAssetManager`, integrado en `GameContext`.

## 2. Arquitectura

La estructura de dependencias es:

- `HollowMazeApplication`: inicializa la aplicación y construye el contexto compartido.
- `GameContext`: conserva las referencias a los servicios principales.
- `GameAssetManager`: centraliza las operaciones de carga de recursos.
- `GameErrorHandler`: registra los errores producidos durante la carga.

## 3. Clase GameAssetManager

**Ubicación:**

`src/main/java/com/hollowmaze/resources/GameAssetManager.java`

### Responsabilidades

- Cargar modelos 3D.
- Cargar texturas.
- Cargar materiales.
- Cargar recursos de audio.
- Cargar fuentes.
- Validar las rutas recibidas.
- Registrar errores de carga.
- Propagar las excepciones para que el componente responsable pueda decidir cómo actuar.

### Métodos disponibles

| Método | Tipo de recurso |
|---|---|
| `loadModel(String path)` | Modelos 3D |
| `loadTexture(String path)` | Texturas |
| `loadMaterial(String path)` | Materiales |
| `loadAudio(String path)` | Audio |
| `loadFont(String path)` | Fuentes |

También proporciona acceso a sus dependencias mediante:

- `getAssetManager()`
- `getErrorHandler()`

## 4. Integración con GameContext

**Ubicación:**

`src/main/java/com/hollowmaze/core/GameContext.java`

`GameContext` crea una única instancia de `GameAssetManager` durante su construcción.

El administrador recibe:

- La instancia de `AssetManager` proporcionada por jMonkeyEngine.
- La instancia compartida de `GameErrorHandler`.

Los demás sistemas pueden acceder al administrador mediante:

`gameContext.getGameAssetManager()`

No deben crear instancias independientes de `GameAssetManager` cuando ya disponen del contexto compartido.

## 5. Validación de rutas

Antes de intentar cargar un recurso, el administrador comprueba que la ruta:

- No sea `null`.
- No esté vacía.
- No contenga únicamente espacios en blanco.

Si la ruta no cumple estas condiciones, se genera una `IllegalArgumentException`.

## 6. Manejo de errores

Cuando jMonkeyEngine produce una excepción durante la carga:

1. `GameAssetManager` captura la excepción de tipo `RuntimeException`.
2. Envía la información a `GameErrorHandler`.
3. Registra el tipo de recurso y la ruta solicitada.
4. Propaga nuevamente la excepción.

El administrador no sustituye la lógica de recuperación de los sistemas que utilizan los recursos.

## 7. Organización de recursos

Se mantienen dos ubicaciones con propósitos diferentes:

### Assets de desarrollo

`assets/`

Contiene los archivos originales, fuentes de trabajo y recursos organizados por categorías.

### Recursos de ejecución

`src/main/resources/`

Contiene los recursos que la aplicación necesita durante la ejecución y que jMonkeyEngine puede localizar mediante su sistema de recursos.

La organización de los archivos originales no implica que todos estén disponibles automáticamente para el motor. Los recursos deberán incorporarse a la ubicación de ejecución y utilizar rutas compatibles con el sistema de localización configurado.

## 8. Pruebas

Archivos relacionados:

- `src/test/java/com/hollowmaze/resources/GameAssetManagerTest.java`
- `src/test/java/com/hollowmaze/core/GameContextResourceTest.java`

Las pruebas verifican:

- Validación de dependencias.
- Validación de rutas.
- Delegación de las operaciones de carga.
- Propagación de errores.
- Integración con `GameContext`.
- Conservación de las mismas instancias compartidas.

La carga real de archivos deberá comprobarse adicionalmente cuando se incorporen los primeros recursos definitivos.

## 9. Reglas de desarrollo

1. Los sistemas deben utilizar el administrador compartido.
2. No deben duplicarse administradores de recursos sin una justificación arquitectónica.
3. Las rutas deben corresponder a recursos existentes.
4. Los errores de carga deben conservar su información original.
5. Los recursos originales deben mantenerse organizados en `assets/`.
6. Los recursos destinados a ejecución deben incorporarse a `src/main/resources/`.
7. No deben eliminarse recursos originales al preparar versiones optimizadas para el juego.

## 10. Estado de implementación

La gestión centralizada de recursos está implementada e integrada con el contexto compartido.

Las pruebas unitarias y de integración se han ejecutado satisfactoriamente, y la aplicación principal se ha iniciado correctamente después de la integración.

**Etapa 1.6: completada.**