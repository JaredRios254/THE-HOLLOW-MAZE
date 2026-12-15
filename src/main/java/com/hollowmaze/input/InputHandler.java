
package com.hollowmaze.input;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.EnumSet;

public final class InputHandler {

    private final EnumSet<GameAction> pressedActions =
        EnumSet.noneOf(GameAction.class);

    private static final int INPUT_SCOPE =
        JComponent.WHEN_IN_FOCUSED_WINDOW;

    public void bindTo(JComponent component, Runnable exitAction) {

        if (component == null || exitAction == null) {
            throw new IllegalArgumentException(
                "El componente y la acción de salida son obligatorios"
            );
        }

        bind(component, KeyEvent.VK_W, GameAction.MOVE_FORWARD);
        bind(component, KeyEvent.VK_S, GameAction.MOVE_BACKWARD);
        bind(component, KeyEvent.VK_A, GameAction.STRAFE_LEFT);
        bind(component, KeyEvent.VK_D, GameAction.STRAFE_RIGHT);

        bind(component, KeyEvent.VK_LEFT, GameAction.TURN_LEFT);
        bind(component, KeyEvent.VK_RIGHT, GameAction.TURN_RIGHT);

        component.getInputMap(INPUT_SCOPE).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false),
            "game.exit"
        );

        component.getActionMap().put(
            "game.exit",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    releaseAll();
                    exitAction.run();
                }
            }
        );

        component.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                releaseAll();
            }
        });
    }

    private void bind(
        JComponent component,
        int keyCode,
        GameAction action
    ) {

        String pressedName = action.name() + ".pressed";
        String releasedName = action.name() + ".released";

        component.getInputMap(INPUT_SCOPE).put(
            KeyStroke.getKeyStroke(keyCode, 0, false),
            pressedName
        );

        component.getInputMap(INPUT_SCOPE).put(
            KeyStroke.getKeyStroke(keyCode, 0, true),
            releasedName
        );

        component.getActionMap().put(
            pressedName,
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    press(action);
                }
            }
        );

        component.getActionMap().put(
            releasedName,
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    release(action);
                }
            }
        );
    }

    public void press(GameAction action) {
        if (action != null) {
            pressedActions.add(action);
        }
    }

    public void release(GameAction action) {
        if (action != null) {
            pressedActions.remove(action);
        }
    }

    public boolean isPressed(GameAction action) {
        return pressedActions.contains(action);
    }

    public void releaseAll() {
        pressedActions.clear();
    }
}
