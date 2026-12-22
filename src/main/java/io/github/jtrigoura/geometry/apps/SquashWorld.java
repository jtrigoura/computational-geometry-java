package io.github.jtrigoura.geometry.apps;

import io.github.jtrigoura.geometry.core.Bounds;
import io.github.jtrigoura.geometry.core.Polygon;
import io.github.jtrigoura.geometry.core.Vec2;

/** Rules and state of the squash game, with no user interface code. */
public final class SquashWorld {

    private static final double PADDLE_STEP = 8;

    private final double width;
    private final double height;
    private Polygon ball;
    private Polygon paddle;
    private Vec2 velocity;
    private int score;
    private boolean over;

    public SquashWorld(double width, double height) {
        this(width, height, new Vec2(width / 2, height / 2), new Vec2(3, -3));
    }

    SquashWorld(double width, double height, Vec2 ballCentre, Vec2 velocity) {
        this.width = width;
        this.height = height;
        this.velocity = velocity;
        this.ball = Polygon.regular(ballCentre, 14, 8);
        this.paddle = Polygon.rectangle(width / 2 - 70, height - 50, 140, 12);
    }

    /** Moves the paddle: -1 is left, 1 is right, 0 stays still. */
    public void movePaddle(int direction) {
        Bounds b = paddle.bounds();
        double dx = direction * PADDLE_STEP;
        dx = Math.max(-b.minX(), Math.min(width - b.maxX(), dx));
        paddle = paddle.translated(new Vec2(dx, 0));
    }

    /** Advances the game by one frame. */
    public void step() {
        if (over) {
            return;
        }
        ball = ball.translated(velocity);
        Bounds b = ball.bounds();

        // Set the sign instead of flipping it, so the ball cannot get stuck in a wall.
        if (b.minX() <= 0) {
            velocity = new Vec2(Math.abs(velocity.x()), velocity.y());
        } else if (b.maxX() >= width) {
            velocity = new Vec2(-Math.abs(velocity.x()), velocity.y());
        }
        if (b.minY() <= 0) {
            velocity = new Vec2(velocity.x(), Math.abs(velocity.y()));
        }
        if (velocity.y() > 0 && b.intersects(paddle.bounds())) {
            score++;
            double speedUp = score % 5 == 0 ? 1.15 : 1;
            velocity = new Vec2(velocity.x() * speedUp, -velocity.y() * speedUp);
        }
        if (b.minY() > height) {
            over = true;
        }
    }

    public Polygon ball() {
        return ball;
    }

    public Polygon paddle() {
        return paddle;
    }

    public Vec2 velocity() {
        return velocity;
    }

    public int score() {
        return score;
    }

    public boolean isOver() {
        return over;
    }
}
