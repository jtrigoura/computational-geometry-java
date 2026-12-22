package io.github.jtrigoura.geometry.apps;

import io.github.jtrigoura.geometry.core.Bounds;
import io.github.jtrigoura.geometry.core.Polygon;
import io.github.jtrigoura.geometry.core.Vec2;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JPanel;

/** A schematic campus map that names the place under the mouse pointer. */
public final class CampusMap extends JPanel {

    /** A named area on the map. */
    public record Place(String name, Polygon shape) {}

    private final List<Place> places;
    private Place hovered;

    public CampusMap() {
        this(parse(Resources.lines("/campus.csv")));
    }

    CampusMap(List<Place> places) {
        this.places = places;
        setPreferredSize(new Dimension(700, 600));
        setBackground(new Color(0xE8F1E4));
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Place next = find(places, new Vec2(e.getX(), e.getY())).orElse(null);
                if (next != hovered) {
                    hovered = next;
                    repaint();
                }
            }
        });
    }

    /** Parses {@code name,x,y,width,height} rows. The first line is a header. */
    static List<Place> parse(List<String> lines) {
        List<Place> places = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] c = line.split(",");
            places.add(new Place(c[0].trim(), Polygon.rectangle(
                    Double.parseDouble(c[1].trim()), Double.parseDouble(c[2].trim()),
                    Double.parseDouble(c[3].trim()), Double.parseDouble(c[4].trim()))));
        }
        return places;
    }

    static Optional<Place> find(List<Place> places, Vec2 p) {
        return places.stream().filter(place -> place.shape().contains(p)).findFirst();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Place place : places) {
            Color fill = place == hovered ? new Color(0xF2B134) : new Color(0x9CC3A5);
            place.shape().draw(g, fill, new Color(0x2F5D50));
            Bounds b = place.shape().bounds();
            g.drawString(place.name(), (int) b.minX() + 6, (int) b.minY() + 18);
        }
        g.setColor(Color.DARK_GRAY);
        g.drawString(hovered == null ? "Hover over a place" : "You are over: " + hovered.name(),
                12, getHeight() - 14);
    }
}
