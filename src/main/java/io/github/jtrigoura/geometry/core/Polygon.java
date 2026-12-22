package io.github.jtrigoura.geometry.core;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/** An immutable simple polygon. Transformations return a new polygon. */
public final class Polygon {

    private final List<Vec2> vertices;

    public Polygon(List<Vec2> vertices) {
        if (vertices.size() < 3) {
            throw new IllegalArgumentException("A polygon needs at least 3 vertices");
        }
        this.vertices = List.copyOf(vertices);
    }

    public static Polygon rectangle(double x, double y, double width, double height) {
        return new Polygon(List.of(
                new Vec2(x, y), new Vec2(x + width, y),
                new Vec2(x + width, y + height), new Vec2(x, y + height)));
    }

    public static Polygon regular(Vec2 centre, double radius, int sides) {
        List<Vec2> points = new ArrayList<>();
        for (int i = 0; i < sides; i++) {
            double a = 2 * Math.PI * i / sides;
            points.add(new Vec2(centre.x() + radius * Math.cos(a), centre.y() + radius * Math.sin(a)));
        }
        return new Polygon(points);
    }

    public List<Vec2> vertices() {
        return vertices;
    }

    public Polygon translated(Vec2 offset) {
        return map(p -> p.plus(offset));
    }

    public Polygon rotatedAround(Vec2 pivot, double degrees) {
        return map(p -> p.rotatedAround(pivot, degrees));
    }

    private Polygon map(UnaryOperator<Vec2> f) {
        return new Polygon(vertices.stream().map(f).toList());
    }

    /** Area by the shoelace formula. */
    public double area() {
        double twice = 0;
        for (int i = 0; i < vertices.size(); i++) {
            Vec2 a = vertices.get(i);
            Vec2 b = vertices.get((i + 1) % vertices.size());
            twice += a.x() * b.y() - b.x() * a.y();
        }
        return Math.abs(twice) / 2;
    }

    /** Point-in-polygon test by ray casting. Works for concave polygons. */
    public boolean contains(Vec2 p) {
        boolean inside = false;
        for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
            Vec2 a = vertices.get(i);
            Vec2 b = vertices.get(j);
            boolean crosses = (a.y() > p.y()) != (b.y() > p.y());
            if (crosses && p.x() < (b.x() - a.x()) * (p.y() - a.y()) / (b.y() - a.y()) + a.x()) {
                inside = !inside;
            }
        }
        return inside;
    }

    public Bounds bounds() {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Vec2 v : vertices) {
            minX = Math.min(minX, v.x());
            minY = Math.min(minY, v.y());
            maxX = Math.max(maxX, v.x());
            maxY = Math.max(maxY, v.y());
        }
        return new Bounds(minX, minY, maxX, maxY);
    }

    public void draw(Graphics2D g, Color fill, Color outline) {
        Path2D path = new Path2D.Double();
        path.moveTo(vertices.get(0).x(), vertices.get(0).y());
        vertices.stream().skip(1).forEach(v -> path.lineTo(v.x(), v.y()));
        path.closePath();
        g.setColor(fill);
        g.fill(path);
        g.setColor(outline);
        g.draw(path);
    }
}
