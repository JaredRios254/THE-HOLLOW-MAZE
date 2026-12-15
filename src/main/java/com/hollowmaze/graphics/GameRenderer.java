
package com.hollowmaze.graphics;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class GameRenderer {

    private static final Color BACKGROUND = new Color(8, 8, 10);
    private static final Color TITLE_COLOR = new Color(190, 35, 35);
    private static final Color TEXT_COLOR = new Color(175, 175, 175);

    public void render(
            Graphics2D graphics,
            int width,
            int height,
            int fps
    ) {
        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        drawBackground(graphics, width, height);
        drawTitle(graphics, width, height);
        drawInstructions(graphics, width, height);
        drawDebugInfo(graphics, fps);
    }

    private void drawBackground(
            Graphics2D graphics,
            int width,
            int height
    ) {
        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);
    }

    private void drawTitle(
            Graphics2D graphics,
            int width,
            int height
    ) {
        graphics.setColor(TITLE_COLOR);
        graphics.setFont(new Font("Monospaced", Font.BOLD, 30));

        String title = "THE HOLLOW MAZE";

        int textWidth = graphics.getFontMetrics()
                .stringWidth(title);

        graphics.drawString(
                title,
                (width - textWidth) / 2,
                height / 2 - 15
        );
    }

    private void drawInstructions(
            Graphics2D graphics,
            int width,
            int height
    ) {
        graphics.setColor(TEXT_COLOR);
        graphics.setFont(new Font("Monospaced", Font.PLAIN, 13));

        String message = "INITIALIZING GAME SYSTEM...";

        int textWidth = graphics.getFontMetrics()
                .stringWidth(message);

        graphics.drawString(
                message,
                (width - textWidth) / 2,
                height / 2 + 25
        );
    }

    private void drawDebugInfo(
            Graphics2D graphics,
            int fps
    ) {
        graphics.setColor(Color.GREEN);
        graphics.setFont(new Font("Monospaced", Font.PLAIN, 11));

        graphics.drawString("FPS: " + fps, 10, 18);
        graphics.drawString("BUILD: 0.1.0", 10, 33);
        graphics.drawString("DEBUG MODE: ON", 10, 48);
    }
}
