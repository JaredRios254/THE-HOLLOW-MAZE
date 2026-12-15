
package com.hollowmaze.graphics;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

public final class GamePanel extends JPanel {

    private final GameRenderer renderer;

    private long lastFpsUpdate;
    private int renderedFrames;
    private int currentFps;

    public GamePanel(int width, int height) {
        this.renderer = new GameRenderer();

        this.lastFpsUpdate = System.nanoTime();

        setPreferredSize(new Dimension(width, height));
        setBackground(java.awt.Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D graphics2D =
                (Graphics2D) graphics.create();

        try {
            renderer.render(
                    graphics2D,
                    getWidth(),
                    getHeight(),
                    currentFps
            );

            updateFps();
        } finally {
            graphics2D.dispose();
        }
    }

    private void updateFps() {
        renderedFrames++;

        long currentTime = System.nanoTime();

        long elapsedTime = currentTime - lastFpsUpdate;

        if (elapsedTime >= 1_000_000_000L) {
            currentFps = renderedFrames;
            renderedFrames = 0;
            lastFpsUpdate = currentTime;
        }
    }
}
