package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for the timing of {@link HurtFlash}: the river shakes for 0.35 s, starting
 * 7 pixels wide, and the red flash fades over 0.45 s.
 */
class HurtFlashTest {

    private static final double EPSILON = 1e-9;

    @Test
    void nothingShowsBeforeTheFrogIsHurt() {
        HurtFlash hurt = new HurtFlash();

        assertEquals(0, hurt.shakeStrength(0), EPSILON);
        assertEquals(0, hurt.flash(0), EPSILON);
    }

    @Test
    void theShakeStartsFullAndDiesAway() {
        HurtFlash hurt = new HurtFlash();
        hurt.hit(10);

        assertEquals(7, hurt.shakeStrength(10), EPSILON);
        assertEquals(3.5, hurt.shakeStrength(10.175), EPSILON);
        assertEquals(0, hurt.shakeStrength(10.35), EPSILON);
        assertEquals(0, hurt.shakeStrength(20), EPSILON);
    }

    @Test
    void theFlashFadesOverItsOwnTime() {
        HurtFlash hurt = new HurtFlash();
        hurt.hit(10);

        assertEquals(1, hurt.flash(10), EPSILON);
        assertEquals(0.5, hurt.flash(10.225), EPSILON);
        assertEquals(0, hurt.flash(10.45), EPSILON);
    }

    @Test
    void aNewHitStartsAgainFromFull() {
        HurtFlash hurt = new HurtFlash();
        hurt.hit(10);
        hurt.hit(10.3);

        assertEquals(1, hurt.flash(10.3), EPSILON);
    }

    @Test
    void resettingStopsEverythingAtOnce() {
        HurtFlash hurt = new HurtFlash();
        hurt.hit(10);

        hurt.reset();

        assertEquals(0, hurt.shakeStrength(10.1), EPSILON);
        assertEquals(0, hurt.flash(10.1), EPSILON);
    }
}
