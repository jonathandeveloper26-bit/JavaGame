package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for the timing of {@link Banner}: it grows in over 0.4 s, holds until 1.5 s, and
 * fades out by 2 s.
 */
class BannerTest {

    private static final double EPSILON = 1e-9;

    @Test
    void nothingShowsBeforeTheFirstBanner() {
        assertFalse(new Banner().isShowing(0));
    }

    @Test
    void aBannerShowsForTwoSeconds() {
        Banner banner = new Banner();
        banner.show("Level 2", 10);

        assertFalse(banner.isShowing(9.9));
        assertTrue(banner.isShowing(10));
        assertTrue(banner.isShowing(12));
        assertFalse(banner.isShowing(12.1));
    }

    @Test
    void aNewBannerReplacesTheOldOneAndStartsAgain() {
        Banner banner = new Banner();
        banner.show("Level 1", 10);
        banner.show("RANK UP!", 11.5);

        assertTrue(banner.isShowing(13));
    }

    @Test
    void theWordsGrowInWithAnOvershoot() {
        assertEquals(0, Banner.pop(0), EPSILON);
        assertTrue(Banner.pop(0.3) > 1, "a little over full size before settling");
        assertEquals(1, Banner.pop(0.4), EPSILON);
        assertEquals(1, Banner.pop(1.0), EPSILON);
    }

    @Test
    void theWordsHoldThenFadeOut() {
        assertEquals(1, Banner.fade(0), EPSILON);
        assertEquals(1, Banner.fade(1.4), EPSILON);
        assertEquals(0.5, Banner.fade(1.75), EPSILON);
        assertEquals(0, Banner.fade(2.0), EPSILON);
    }
}
