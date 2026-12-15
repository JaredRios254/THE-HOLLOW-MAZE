
package com.hollowmaze.core;

import com.hollowmaze.entity.PlayerController;
import com.hollowmaze.graphics.GamePanel;

import javax.swing.Timer;
import java.util.Objects;

public final class GameLoop {

    private final GamePanel gamePanel;
    private final PlayerController playerController;
    private final Timer timer;

    private long lastUpdateTime;

    public GameLoop(
        GamePanel gamePanel,
        int targetFps,
        PlayerController playerController
    ) {

        this.gamePanel = Objects.requireNonNull(gamePanel);
        this.playerController = Objects.requireNonNull(playerController);

        if (targetFps <= 0) {
            throw new IllegalArgumentException(
                "Los FPS deben ser mayores que cero"
            );
        }

        int delay = Math.max(1, 1000 / targetFps);

        timer = new Timer(delay, event -> tick());
        timer.setCoalesce(true);
    }

    public void start() {
        if (!timer.isRunning()) {
            lastUpdateTime = System.nanoTime();
            timer.start();
        }
    }

    public void stop() {
        timer.stop();
    }

    private void tick() {

        long currentTime = System.nanoTime();

        double deltaTime =
            (currentTime - lastUpdateTime) / 1_000_000_000.0;

        lastUpdateTime = currentTime;

        update(deltaTime);

        gamePanel.repaint();
    }

    private void update(double deltaTime) {
        playerController.update(deltaTime);
    }
}
