
package com.hollowmaze.settings;

public record GameConfig(
        String title,
        int width,
        int height,
        int targetFps
) {

    public GameConfig {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "El título del juego no puede estar vacío."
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

    public static GameConfig defaultConfig() {
        return new GameConfig(
                "THE HOLLOW MAZE",
                640,
                360,
                60
        );
    }
}
