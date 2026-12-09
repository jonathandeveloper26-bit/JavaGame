package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import ripplepond.model.element.Frog;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Pond;
import ripplepond.model.progress.Rank;

/**
 * Tests for where {@link Scenery} puts flowers, grass, rocks and bushes on the banks.
 */
class SceneryTest {

    private static final double BANK = 0.12;

    private final Frog frog = new Frog(new Vec2(0.5, Pond.HEIGHT - BANK / 2), Rank.RANK_1);
    private final Pond pond = new Pond(Pond.WIDTH, Pond.HEIGHT, BANK, BANK, frog);

    @Test
    void aLevelAlwaysGetsTheSameScenery() {
        assertEquals(Scenery.scatter(pond, 2), Scenery.scatter(pond, 2));
    }

    @Test
    void eachLevelLooksABitDifferent() {
        assertNotEquals(Scenery.scatter(pond, 0), Scenery.scatter(pond, 1));
    }

    @Test
    void everythingIsOnABankAndNeverHidesTheFrogOrItsFamily() {
        List<Scenery.Decor> decor = Scenery.scatter(pond, 0);

        assertFalse(decor.isEmpty());
        for (Scenery.Decor d : decor) {
            boolean onFarBank = d.y() < BANK;
            boolean onStartBank = d.y() > Pond.HEIGHT - BANK;
            assertTrue(onFarBank || onStartBank, d + " is in the water");
            assertTrue(Math.hypot(d.x() - 0.5, d.y() - frog.getPosition().getY())
                    >= Scenery.CLEAR_AROUND_FROG, d + " hides the frog");
            assertFalse(onFarBank && Math.abs(d.x() - 0.5) < Scenery.CLEAR_FOR_FAMILY,
                    d + " hides the family");
        }
    }

    @Test
    void sceneryIsListedFromTheTopDownSoNearerThingsOverlapFartherOnes() {
        List<Scenery.Decor> decor = Scenery.scatter(pond, 0);

        for (int i = 1; i < decor.size(); i++) {
            assertTrue(decor.get(i - 1).y() <= decor.get(i).y());
        }
    }

    @Test
    void aRiverWithNoBanksHasNoScenery() {
        Pond noBanks = new Pond(Pond.WIDTH, Pond.HEIGHT, new Frog(new Vec2(0.5, 0.5), Rank.RANK_1));

        assertTrue(Scenery.scatter(noBanks, 0).isEmpty());
    }

    @Test
    void onlyFlowersAndGrassSway() {
        assertTrue(new Scenery.Decor("flower_pink", 0, 0, 0.03, 0).sways());
        assertTrue(new Scenery.Decor("grass", 0, 0, 0.03, 0).sways());
        assertFalse(new Scenery.Decor("rock", 0, 0, 0.03, 0).sways());
    }
}
