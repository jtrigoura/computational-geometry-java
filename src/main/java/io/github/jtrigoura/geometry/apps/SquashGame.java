package io.github.jtrigoura.geometry.apps;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** Swing front end for {@link SquashWorld}. */
public final class SquashGame extends JPanel {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private SquashWorld world = new SquashWorld(WIDTH, HEIGHT);
    private boolean left;
    private boolean right;

    public SquashGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(0x10151F));
        bind("pressed LEFT", () -> left = true);
        bind("released LEFT", () -> left = false);
        bind("pressed RIGHT", () -> right = true);
        bind("released RIGHT", () -> right = false);
        bind("pressed SPACE", () -> {
            if (world.isOver()) {
                world = new SquashWorld(WIDTH, HEIGHT);
            }
        });
        // A Swing timer keeps updates and painting on the same thread.
        Timer timer = new Timer(12, e -> {
            world.movePaddle((right ? 1 : 0) - (left ? 1 : 0));
            world.step();
            repaint();
        });
        Windows.runWhileVisible(this, timer);
    }

    private void bind(String key, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        world.paddle().draw(g, new Color(0x4C9AFF), Color.WHITE);
        world.ball().draw(g, new Color(0xFF5C5C), Color.WHITE);
        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(Font.BOLD, 18f));
        g.drawString("Score: " + world.score(), 16, 28);
        if (world.isOver()) {
            g.drawString("Game over. Press SPACE to play again.", WIDTH / 2 - 170, HEIGHT / 2);
        }
    }
}
