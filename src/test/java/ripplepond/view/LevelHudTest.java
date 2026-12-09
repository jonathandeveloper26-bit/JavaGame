package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ripplepond.model.progress.Rank;

/**
 * Tests for the text and bar fractions of {@link LevelHud}, the bar across the top of the
 * level screen. Ranks need 0, 50, 120, 200 and 290 XP.
 */
class LevelHudTest {

    private static final double EPSILON = 1e-9;

    @Test
    void levelsAreNumberedFromOneForPlayers() {
        assertEquals("LEVEL 1", LevelHud.levelTitle(0));
        assertEquals("LEVEL 5", LevelHud.levelTitle(4));
        assertEquals("of 5", LevelHud.levelSub(5));
    }

    @Test
    void healthAndTurnsShowTheAmountAndItsMaximum() {
        assertEquals("8 / 10", LevelHud.healthText(8, 10));
        assertEquals("3 / 25", LevelHud.turnText(3, 25));
    }

    @Test
    void energyIsRoundedToAWholeNumber() {
        assertEquals("16 / 20", LevelHud.energyText(16.2, 20));
        assertEquals("11 / 20", LevelHud.energyText(10.8, 20));
    }

    @Test
    void theRankTextShowsTheXpNeededForTheNextRank() {
        assertEquals("Rank 1  0 / 50 XP", LevelHud.xpText(Rank.RANK_1, 0));
        assertEquals("Rank 2  80 / 120 XP", LevelHud.xpText(Rank.RANK_2, 80));
    }

    @Test
    void theTopRankHasNoNextRank() {
        assertEquals("Rank 5  max", LevelHud.xpText(Rank.RANK_5, 400));
        assertEquals(1, LevelHud.xpFraction(Rank.RANK_5, 400), EPSILON);
    }

    @Test
    void theRankBarFillsFromThisRankToTheNext() {
        // Rank 2 runs from 50 to 120 XP: 80 XP is 30 of those 70.
        assertEquals(30.0 / 70.0, LevelHud.xpFraction(Rank.RANK_2, 80), EPSILON);
        assertEquals(0, LevelHud.xpFraction(Rank.RANK_2, 50), EPSILON);
    }

    @Test
    void barFractionsStayBetweenZeroAndOne() {
        assertEquals(0.5, LevelHud.fraction(10, 20), EPSILON);
        assertEquals(0, LevelHud.fraction(-3, 20), EPSILON);
        assertEquals(1, LevelHud.fraction(30, 20), EPSILON);
    }

    @Test
    void theTurnBarIsLateFromFourFifthsOfTheLimit() {
        assertFalse(LevelHud.isLate(19, 25));
        assertTrue(LevelHud.isLate(20, 25));
        assertTrue(LevelHud.isLate(25, 25));
    }
}
