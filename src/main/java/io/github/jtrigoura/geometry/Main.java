package io.github.jtrigoura.geometry;

import io.github.jtrigoura.geometry.apps.CampusMap;
import io.github.jtrigoura.geometry.apps.CarAnimation;
import io.github.jtrigoura.geometry.apps.SquashGame;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Opens one of the demos: {@code squash} (the default), {@code map} or {@code car}. */
public final class Main {

    private static final Map<String, Supplier<JPanel>> DEMOS = Map.of(
            "squash", SquashGame::new,
            "map", CampusMap::new,
            "car", CarAnimation::new);

    private Main() {}

    public static void main(String[] args) {
        String name = args.length == 0 ? "squash" : args[0];
        Supplier<JPanel> demo = DEMOS.get(name);
        if (demo == null) {
            System.err.println("Unknown demo '" + name + "'. Choose squash, map or car.");
            System.exit(2);
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Computational geometry: " + name);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(demo.get());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
