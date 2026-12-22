package io.github.jtrigoura.geometry.apps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.jtrigoura.geometry.core.Vec2;
import java.util.List;
import org.junit.jupiter.api.Test;

class AppsTest {

    @Test
    void ballBouncesOffWalls() {
        SquashWorld w = new SquashWorld(200, 400, new Vec2(180, 100), new Vec2(5, 0));
        for (int i = 0; i < 5; i++) {
            w.step();
        }
        assertTrue(w.velocity().x() < 0);
    }

    @Test
    void hittingThePaddleScoresOnce() {
        SquashWorld w = new SquashWorld(400, 400, new Vec2(200, 320), new Vec2(0, 4));
        for (int i = 0; i < 20; i++) {
            w.step();
        }
        assertEquals(1, w.score());
        assertTrue(w.velocity().y() < 0);
        assertFalse(w.isOver());
    }

    @Test
    void missingTheBallEndsTheGame() {
        SquashWorld w = new SquashWorld(800, 400, new Vec2(50, 300), new Vec2(0, 5));
        for (int i = 0; i < 100; i++) {
            w.step();
        }
        assertTrue(w.isOver());
        assertEquals(0, w.score());
    }

    @Test
    void paddleStaysOnTheCourt() {
        SquashWorld w = new SquashWorld(400, 400);
        for (int i = 0; i < 200; i++) {
            w.movePaddle(-1);
        }
        assertEquals(0, w.paddle().bounds().minX(), 1e-9);
    }

    @Test
    void mapFindsPlacesByPoint() {
        List<CampusMap.Place> places = CampusMap.parse(Resources.lines("/campus.csv"));
        assertEquals("Softball Field", CampusMap.find(places, new Vec2(210, 260)).orElseThrow().name());
        assertTrue(CampusMap.find(places, new Vec2(5, 5)).isEmpty());
    }

    @Test
    void sampleRouteReturnsToItsStart() {
        CarAnimation.Route route = CarAnimation.Route.parse(Resources.lines("/route.txt"));
        List<Car> frames = route.frames(3, 4);
        assertEquals(0, frames.get(frames.size() - 1).nose().distanceTo(route.start()), 1e-6);
    }
}
