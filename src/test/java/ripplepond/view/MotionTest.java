package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MotionTest {

    private static final double DELTA = 1e-9;

    private static Motion hop() {
        return new Motion(0.2, 0.5, 0.4, 0.3, 10, 0.5, 0.06);
    }

    @Test
    void startsWhereItWasAndEndsWhereItIsGoing() {
        Motion motion = hop();
        assertEquals(0.2, motion.x(10), DELTA);
        assertEquals(0.5, motion.y(10), DELTA);
        assertEquals(0.4, motion.x(10.5), DELTA);
        assertEquals(0.3, motion.y(10.5), DELTA);
    }

    @Test
    void staysAtTheStartBeforeItBeginsAndAtTheEndAfterwards() {
        Motion motion = hop();
        assertEquals(0.2, motion.x(5), DELTA);
        assertEquals(0.4, motion.x(99), DELTA);
        assertEquals(0, motion.progress(5), DELTA);
        assertEquals(1, motion.progress(99), DELTA);
    }

    @Test
    void isDoneOnlyOnceTheDurationHasPassed() {
        Motion motion = hop();
        assertFalse(motion.isDone(10.2));
        assertTrue(motion.isDone(10.5));
        assertTrue(motion.isDone(11));
    }

    @Test
    void liftsOffTheGroundInTheMiddleAndLandsAtTheEnd() {
        Motion motion = hop();
        assertEquals(0, motion.lift(10), DELTA);
        assertEquals(0.06, motion.lift(10.25), DELTA);
        assertEquals(0, motion.lift(10.5), DELTA);
    }

    @Test
    void aGlideNeverLifts() {
        Motion glide = new Motion(0, 0, 1, 1, 0, 1, 0);
        for (double t = 0; t <= 1; t += 0.1) {
            assertEquals(0, glide.lift(t), DELTA);
            assertEquals(1, glide.squash(t), DELTA);
        }
    }

    @Test
    void crouchesBeforeJumpingStretchesInTheAirAndSquashesOnLanding() {
        Motion motion = hop();
        assertTrue(motion.squash(10.07) < 1, "crouch");
        assertTrue(motion.squash(10.25) > 1, "stretch in the air");
        assertTrue(motion.squash(10.46) < 1, "squash on landing");
        assertEquals(1, motion.squash(10.5), DELTA);
        assertEquals(1, motion.squash(20), DELTA);
    }

    @Test
    void aMotionWithNoDurationIsOverAtOnce() {
        Motion instant = new Motion(0, 0, 3, 4, 0, 0, 0);
        assertTrue(instant.isDone(0));
        assertEquals(3, instant.x(0), DELTA);
        assertEquals(4, instant.y(0), DELTA);
    }

    @Test
    void restingStaysPut() {
        Motion rest = Motion.resting(0.3, 0.2);
        assertEquals(0.3, rest.x(123), DELTA);
        assertEquals(0.2, rest.y(123), DELTA);
        assertEquals(0.3, rest.targetX(), DELTA);
        assertEquals(0.2, rest.targetY(), DELTA);
        assertTrue(rest.isDone(0));
    }

    @Test
    void glidesSlowDownTowardsTheEnd() {
        Motion glide = new Motion(0, 0, 1, 0, 0, 1, 0);
        double firstHalf = glide.x(0.5);
        assertTrue(firstHalf > 0.5, "easing out covers more than half the way in half the time");
        assertEquals(0, glide.startTime(), DELTA);
    }
}
