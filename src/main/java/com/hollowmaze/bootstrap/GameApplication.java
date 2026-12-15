
package com.hollowmaze.bootstrap;

import com.hollowmaze.core.GameLoop;
import com.hollowmaze.entity.Player;
import com.hollowmaze.entity.PlayerController;
import com.hollowmaze.input.InputHandler;
import com.hollowmaze.settings.GameConfig;
import com.hollowmaze.ui.GameWindow;
import com.hollowmaze.world.GameMap;

import javax.swing.SwingUtilities;

public final class GameApplication {

    private GameWindow window;
    private GameLoop gameLoop;

    public static void launch() {
        SwingUtilities.invokeLater(() -> new GameApplication().initialize());
    }

    private void initialize() {

        GameConfig config = GameConfig.defaultConfig();

        GameMap map = new GameMap(
                "###########",
                "#.........#",
                "#..##.....#",
                "#.........#",
                "#.....#...#",
                "#.....#...#",
                "#.........#",
                "#.........#",
                "###########");

        Player player = new Player(1.5, 1.5, 0);

        InputHandler inputHandler = new InputHandler();

        PlayerController playerController = new PlayerController(player, map, inputHandler);

        window = new GameWindow(config, this::shutdown);

        inputHandler.bindTo(
                window.getGamePanel(),
                this::shutdown);

        gameLoop = new GameLoop(
                window.getGamePanel(),
                config.targetFps(),
                playerController);

        // Mostrar la ventana del juego.
        window.setVisible(true);

        // Iniciar el bucle principal.
        gameLoop.start();
    }

    private void shutdown() {

        if (gameLoop != null) {
            gameLoop.stop();
        }

        if (window != null) {
            window.dispose();
        }

        System.exit(0);
    }
}
