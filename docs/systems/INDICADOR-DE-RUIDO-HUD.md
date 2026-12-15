# Indicador de ruido del HUD

## Propósito

`NoiseIndicator` representa visualmente el `NoiseLevel` calculado por el sistema de ruido. Es un componente de presentación: no calcula acumulación, no emite eventos y no contiene lógica de entidades o IA.

## Representación

| Nivel | Color | Barras |
|---|---|---:|
| SILENT (0) | Gris apagado | 0 |
| LEVEL_1 (1) | Verde | 1 |
| LEVEL_2 (2) | Verde | 1 |
| LEVEL_3 (3) | Amarillo | 2 |
| LEVEL_4 (4) | Amarillo | 2 |
| LEVEL_5 (5) | Rojo | 3 |

El icono de altavoz adopta el color de la banda actual. En silencio, icono y barras permanecen apagados.

## Uso previsto

Crear el componente con el `AssetManager` de jMonkeyEngine y adjuntarlo al nodo GUI del HUD. Cuando el sistema de ruido cambie de nivel, la capa que coordina el HUD debe llamar a `setNoiseLevel(nivel)`.

```java
NoiseIndicator indicator = new NoiseIndicator(assetManager);
guiNode.attachChild(indicator);

// Cuando cambie el nivel:
indicator.setNoiseLevel(noiseSystem.getLevel());
```

El ejemplo describe el uso previsto; la conexión con el HUD existente se realizará en una etapa posterior, después de revisar su composición y posicionamiento.

## Límites de esta parte

- No se conecta todavía a `NoiseSystem`.
- No se conecta a movimiento, interacción ni objetos.
- No se publican ni consumen `NoiseEvent`.
- No se implementa IA ni detección por entidades.
- No se decide todavía la posición definitiva del indicador en pantalla.

## Pruebas

`NoiseIndicatorTest` verifica la cantidad de barras por nivel y el rechazo de valores nulos en las funciones auxiliares.
