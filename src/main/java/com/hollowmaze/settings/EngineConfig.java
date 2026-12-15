
package com.hollowmaze.settings;

/**
 * Configuración de ejecución del motor de THE HOLLOW MAZE.
 *
 * Contiene los parámetros necesarios para preparar
 * la ventana y el funcionamiento básico de jMonkeyEngine.
 */
public record EngineConfig(
        String title,
        int width,
        int height,
        int targetFps,
        boolean vSync,
        boolean fullscreen
) {

    public EngineConfig {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "El título no puede estar vacío."
            );
        }

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "La resolución debe ser mayor que cero."
            );
        }

        if (targetFps <= 0) {
            throw new IllegalArgumentException(
                    "Los FPS objetivo deben ser mayores que cero."
            );
        }
    }

    /**
     * Devuelve la configuración predeterminada del motor.
     */
    public static EngineConfig defaultConfig() {

        return new EngineConfig(
                "THE HOLLOW MAZE",
                1280,
                720,
                144,
                true,
                false
        );
    }
}
