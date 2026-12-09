package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ripplepond.model.element.Frog;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.movement.Hop;
import ripplepond.model.movement.Swim;
import ripplepond.model.movement.Walk;
import ripplepond.model.progress.Rank;

/**
 * Tests for the captions of {@link MoveCard} and the swim card's locked note in
 * {@link ControlPanel}. Walking costs 1 energy per 0.10, hopping 2 and swimming 4; a rank
 * 1 frog hops 0.10 and a rank 2 frog 0.12.
 */
class MoveCardTest {

    private static final Vec2 AT = new Vec2(0.5, 0.6);

    @Test
    void theCaptionShowsTheCostAndTheReach() {
        Frog frog = new Frog(AT, Rank.RANK_1);

        assertEquals("1 energy per 0.10  -  up to 0.10", MoveCard.caption(new Walk(), frog));
        assertEquals("2 energy per 0.10  -  up to 0.10", MoveCard.caption(new Hop(), frog));
        assertEquals("4 energy per 0.10  -  up to 0.10", MoveCard.caption(new Swim(), frog));
    }

    @Test
    void theReachGrowsWithTheFrogsRank() {
        Frog frog = new Frog(AT, Rank.RANK_2);

        assertEquals("2 energy per 0.10  -  up to 0.12", MoveCard.caption(new Hop(), frog));
    }

    @Test
    void theSwimCardSaysWhichRankUnlocksSwimming() {
        assertEquals("Unlocks at rank 3", ControlPanel.swimLockedNote());
    }
}
