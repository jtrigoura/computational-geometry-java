package io.github.jtrigoura.geometry.core;

/** An immutable 2D point or vector. */
public record Vec2(double x, double y) {

    public Vec2 plus(Vec2 o) {
        return new Vec2(x + o.x, y + o.y);
    }

    public Vec2 minus(Vec2 o) {
        return new Vec2(x - o.x, y - o.y);
    }

    public double distanceTo(Vec2 o) {
        return Math.hypot(x - o.x, y - o.y);
    }

    /** Rotates this point around {@code pivot} by {@code degrees}. */
    public Vec2 rotatedAround(Vec2 pivot, double degrees) {
        double r = Math.toRadians(degrees);
        double dx = x - pivot.x;
        double dy = y - pivot.y;
        return new Vec2(
                pivot.x + dx * Math.cos(r) - dy * Math.sin(r),
                pivot.y + dx * Math.sin(r) + dy * Math.cos(r));
    }
}
