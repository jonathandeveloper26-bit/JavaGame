package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EasingTest {

    private static final double DELTA = 1e-9;

    @Test
    void clampKeepsValuesBetweenZeroAndOne() {
        assertEquals(0, Easing.clamp01(-3), DELTA);
        assertEquals(0.4, Easing.clamp01(0.4), DELTA);
        assertEquals(1, Easing.clamp01(7), DELTA);
    }

    @Test
    void lerpBlendsBetweenTwoValues() {
        assertEquals(10, Easing.lerp(10, 20, 0), DELTA);
        assertEquals(15, Easing.lerp(10, 20, 0.5), DELTA);
        assertEquals(20, Easing.lerp(10, 20, 1), DELTA);
    }

    @Test
    void everyEasingStartsAtZeroAndEndsAtOne() {
        double[] starts = {Easing.outCubic(0), Easing.inOutSine(0), Easing.outBack(0), Easing.outBounce(0)};
        double[] ends = {Easing.outCubic(1), Easing.inOutSine(1), Easing.outBack(1), Easing.outBounce(1)};
        for (double start : starts) {
            assertEquals(0, start, DELTA);
        }
        for (double end : ends) {
            assertEquals(1, end, DELTA);
        }
    }

    @Test
    void easingsClampTheirInput() {
        assertEquals(0, Easing.outCubic(-5), DELTA);
        assertEquals(1, Easing.outCubic(5), DELTA);
        assertEquals(1, Easing.inOutSine(9), DELTA);
    }

    @Test
    void outCubicIsAheadOfALinearMoveHalfwayThrough() {
        assertTrue(Easing.outCubic(0.5) > 0.5);
    }

    @Test
    void outBackOvershootsTheEndBeforeSettling() {
        double peak = 0;
        for (double t = 0; t <= 1; t += 0.01) {
            peak = Math.max(peak, Easing.outBack(t));
        }
        assertTrue(peak > 1.05, "the pop-up should spring past its end value");
    }

    @Test
    void outBounceNeverLeavesZeroToOne() {
        for (double t = 0; t <= 1; t += 0.01) {
            double v = Easing.outBounce(t);
            assertTrue(v >= 0 && v <= 1 + DELTA, "bounce out of range at " + t + ": " + v);
        }
    }

    @Test
    void arcIsZeroAtTheEndsAndOneInTheMiddle() {
        assertEquals(0, Easing.arc(0), DELTA);
        assertEquals(1, Easing.arc(0.5), DELTA);
        assertEquals(0, Easing.arc(1), DELTA);
        assertEquals(Easing.arc(0.2), Easing.arc(0.8), DELTA, "a hop is the same shape both ways");
    }

    @Test
    void wobbleStaysWithinItsAmplitudeAndStartsAtThePhase() {
        for (double t = 0; t < 5; t += 0.05) {
            assertTrue(Math.abs(Easing.wobble(t, 1.3, 0.4, 3)) <= 3 + DELTA);
        }
        assertEquals(0, Easing.wobble(0, 1, 0, 5), DELTA);
        assertEquals(5, Easing.wobble(0, 1, Math.PI / 2, 5), DELTA);
    }
}
