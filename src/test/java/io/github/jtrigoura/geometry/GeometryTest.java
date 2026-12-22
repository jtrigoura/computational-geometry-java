package io.github.jtrigoura.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.jtrigoura.geometry.algorithms.ClosestPair;
import io.github.jtrigoura.geometry.core.Bounds;
import io.github.jtrigoura.geometry.core.Polygon;
import io.github.jtrigoura.geometry.core.Vec2;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GeometryTest {

    private static final double EPS = 1e-9;

    @Test
    void rotatesAroundAPivot() {
        Vec2 p = new Vec2(2, 1).rotatedAround(new Vec2(1, 1), 90);
        assertEquals(1, p.x(), EPS);
        assertEquals(2, p.y(), EPS);
    }

    @Test
    void rotationKeepsArea() {
        Polygon r = Polygon.rectangle(3, 4, 10, 5);
        assertEquals(50, r.area(), EPS);
        assertEquals(50, r.rotatedAround(new Vec2(0, 0), 37).area(), 1e-6);
    }

    @Test
    void containsHandlesConcaveShapes() {
        Polygon l = new Polygon(List.of(new Vec2(0, 0), new Vec2(4, 0), new Vec2(4, 1),
                new Vec2(1, 1), new Vec2(1, 4), new Vec2(0, 4)));
        assertTrue(l.contains(new Vec2(0.5, 3)));
        assertFalse(l.contains(new Vec2(3, 3)));
    }

    @Test
    void boundsWorkWithNegativeCoordinates() {
        Bounds b = Polygon.rectangle(-5, -5, 2, 2).bounds();
        assertEquals(new Bounds(-5, -5, -3, -3), b);
    }

    @Test
    void rejectsDegenerateInput() {
        assertThrows(IllegalArgumentException.class,
                () -> new Polygon(List.of(new Vec2(0, 0), new Vec2(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> ClosestPair.distance(List.of(new Vec2(0, 0))));
    }

    @Test
    void closestPairMatchesBruteForce() {
        Random random = new Random(42);
        for (int round = 0; round < 200; round++) {
            List<Vec2> pts = new ArrayList<>();
            int n = 2 + random.nextInt(60);
            // A small grid forces many shared x values, the hard case for the split.
            int range = round % 2 == 0 ? 8 : 1000;
            for (int i = 0; i < n; i++) {
                pts.add(new Vec2(random.nextInt(range), random.nextInt(1000)));
            }
            double expected = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    expected = Math.min(expected, pts.get(i).distanceTo(pts.get(j)));
                }
            }
            assertEquals(expected, ClosestPair.distance(pts), EPS);
        }
    }
}
