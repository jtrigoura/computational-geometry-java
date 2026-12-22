package io.github.jtrigoura.geometry.apps;

import io.github.jtrigoura.geometry.core.Vec2;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Drives a {@link Car} along a route of turns and distances read from a file. */
public final class CarAnimation extends JPanel {

    /** One instruction: turn by some degrees, then drive some distance. */
    record Move(double turn, double distance) {}

    /** A starting point and the moves that follow. */
    record Route(Vec2 start, List<Move> moves) {

        /** First line is {@code x y}. Each line after it is {@code turn distance}. */
        static Route parse(List<String> lines) {
            List<double[]> rows = new ArrayList<>();
            for (String line : lines) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    String[] c = line.trim().split("\\s+");
                    rows.add(new double[] {Double.parseDouble(c[0]), Double.parseDouble(c[1])});
                }
            }
            double[] s = rows.get(0);
            return new Route(new Vec2(s[0], s[1]),
                    rows.stream().skip(1).map(r -> new Move(r[0], r[1])).toList());
        }

        /** Every frame of the animation: the turns first, then the driving, for each move. */
        List<Car> frames(double degreesPerFrame, double pixelsPerFrame) {
            List<Car> frames = new ArrayList<>();
            Car car = new Car(start, 0);
            frames.add(car);
            for (Move m : moves) {
                Car from = car;
                int turns = (int) Math.ceil(Math.abs(m.turn()) / degreesPerFrame);
                for (int i = 1; i <= turns; i++) {
                    frames.add(from.turned(m.turn() * i / turns));
                }
                Car turned = from.turned(m.turn());
                int steps = (int) Math.ceil(Math.abs(m.distance()) / pixelsPerFrame);
                for (int i = 1; i <= steps; i++) {
                    frames.add(turned.driven(m.distance() * i / steps));
                }
                car = turned.driven(m.distance());
            }
            return frames;
        }
    }

    private final List<Car> frames = Route.parse(Resources.lines("/route.txt")).frames(3, 4);
    private int frame;

    public CarAnimation() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(0xF4F4F0));
        Windows.runWhileVisible(this, new Timer(16, e -> {
            frame = (frame + 1) % frames.size();
            repaint();
        }));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0xB8B8B0));
        for (int i = 1; i <= frame; i++) {
            Vec2 a = frames.get(i - 1).nose();
            Vec2 b = frames.get(i).nose();
            g.drawLine((int) a.x(), (int) a.y(), (int) b.x(), (int) b.y());
        }
        frames.get(frame).draw(g);
    }
}
