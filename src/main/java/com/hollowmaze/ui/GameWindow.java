
package com.hollowmaze.ui;

import com.hollowmaze.graphics.GamePanel;
import com.hollowmaze.settings.GameConfig;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class GameWindow extends JFrame {

    private final GamePanel gamePanel;

    public GameWindow(GameConfig config, Runnable closeAction) {
        super(config.title());

        this.gamePanel = new GamePanel(
                config.width(),
                config.height()
        );

        setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE
        );

        setResizable(false);
        setContentPane(gamePanel);
        pack();

        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeAction.run();
            }
        });
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }
}
