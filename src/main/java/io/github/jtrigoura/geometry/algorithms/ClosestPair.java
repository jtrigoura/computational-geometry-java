package io.github.jtrigoura.geometry.algorithms;

import io.github.jtrigoura.geometry.core.Vec2;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Closest pair of points by divide and conquer, in O(n log n). */
public final class ClosestPair {

    private ClosestPair() {}

    /** Returns the smallest distance between any two of the given points. */
    public static double distance(List<Vec2> points) {
        if (points.size() < 2) {
            throw new IllegalArgumentException("Need at least 2 points");
        }
        List<Vec2> work = new ArrayList<>(points);
        work.sort(Comparator.comparingDouble(Vec2::x).thenComparingDouble(Vec2::y));
        return solve(work);
    }

    /** On entry {@code pts} is sorted by x. On return it is sorted by y. */
    private static double solve(List<Vec2> pts) {
        int n = pts.size();
        if (n <= 3) {
            double best = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    best = Math.min(best, pts.get(i).distanceTo(pts.get(j)));
                }
            }
            pts.sort(Comparator.comparingDouble(Vec2::y));
            return best;
        }

        int mid = n / 2;
        double splitX = pts.get(mid).x();
        List<Vec2> left = new ArrayList<>(pts.subList(0, mid));
        List<Vec2> right = new ArrayList<>(pts.subList(mid, n));
        double best = Math.min(solve(left), solve(right));

        mergeByY(left, right, pts);

        List<Vec2> strip = new ArrayList<>();
        for (Vec2 p : pts) {
            if (Math.abs(p.x() - splitX) >= best) {
                continue;
            }
            for (int i = strip.size() - 1; i >= 0 && p.y() - strip.get(i).y() < best; i--) {
                best = Math.min(best, p.distanceTo(strip.get(i)));
            }
            strip.add(p);
        }
        return best;
    }

    private static void mergeByY(List<Vec2> left, List<Vec2> right, List<Vec2> out) {
        int i = 0, j = 0;
        for (int k = 0; k < out.size(); k++) {
            boolean takeLeft = j == right.size()
                    || (i < left.size() && left.get(i).y() <= right.get(j).y());
            out.set(k, takeLeft ? left.get(i++) : right.get(j++));
        }
    }
}
