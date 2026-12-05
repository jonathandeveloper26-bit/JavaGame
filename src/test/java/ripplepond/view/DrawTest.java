package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DrawTest {

    private static final double DELTA = 1e-9;

    @Test
    void headingPointsUpRightDownAndLeft() {
        assertEquals(0, Draw.headingDegrees(0.5, 0.5, 0.5, 0.2), DELTA);
        assertEquals(90, Draw.headingDegrees(0.5, 0.5, 0.8, 0.5), DELTA);
        assertEquals(180, Math.abs(Draw.headingDegrees(0.5, 0.5, 0.5, 0.8)), DELTA);
        assertEquals(-90, Draw.headingDegrees(0.5, 0.5, 0.2, 0.5), DELTA);
    }

    @Test
    void turnTowardsTakesTheShortWayRound() {
        // from 350 to 10 degrees is a turn of 20 degrees forward, not 340 back
        assertEquals(360, Draw.turnTowards(350, 10, 0.5), DELTA);
        assertEquals(10, Draw.turnTowards(0, 10, 1), DELTA);
        assertEquals(0, Draw.turnTowards(0, 10, 0), DELTA);
    }

    @Test
    void turnTowardsClampsTheFraction() {
        assertEquals(10, Draw.turnTowards(0, 10, 5), DELTA);
        assertEquals(0, Draw.turnTowards(0, 10, -5), DELTA);
    }
}
