package io.github.jtrigoura.geometry.apps;

import io.github.jtrigoura.geometry.core.Polygon;
import io.github.jtrigoura.geometry.core.Vec2;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/** A top-down car made of polygons. It knows where it is and which way it faces. */
public record Car(Vec2 nose, double heading) {

    /** Turns on the spot around the nose. */
    public Car turned(double degrees) {
        return new Car(nose, heading + degrees);
    }

    /** Drives forward along the current heading. */
    public Car driven(double distance) {
        double r = Math.toRadians(heading);
        return new Car(nose.plus(new Vec2(distance * Math.cos(r), distance * Math.sin(r))), heading);
    }

    /** The car's parts, wheels first so that the body is drawn on top. */
    List<Polygon> parts() {
        double x = nose.x();
        double y = nose.y();
        return List.of(
                        Polygon.rectangle(x - 42, y - 22, 16, 6),
                        Polygon.rectangle(x - 42, y + 16, 16, 6),
                        Polygon.rectangle(x - 78, y - 22, 16, 6),
                        Polygon.rectangle(x - 78, y + 16, 16, 6),
                        Polygon.rectangle(x - 86, y - 16, 70, 32),
                        new Polygon(List.of(new Vec2(x, y), new Vec2(x - 16, y - 16), new Vec2(x - 16, y + 16))))
                .stream().map(p -> p.rotatedAround(nose, heading)).toList();
    }

    void draw(Graphics2D g) {
        List<Polygon> parts = parts();
        for (int i = 0; i < parts.size(); i++) {
            parts.get(i).draw(g, i < 4 ? Color.DARK_GRAY : new Color(0xD64545), Color.BLACK);
        }
    }
}
