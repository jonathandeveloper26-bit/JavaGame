package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import ripplepond.model.element.Element;
import ripplepond.model.element.Frog;
import ripplepond.model.element.LilyPad;
import ripplepond.model.element.Reed;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.element.ThrownObject;
import ripplepond.model.element.Turtle;
import ripplepond.model.element.pickup.Breadcrumb;
import ripplepond.model.element.pickup.Fly;
import ripplepond.model.element.pickup.Minnow;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Snake;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.progress.Rank;

/**
 * Tests for {@link Looks}: each kind of element gets the right picture, layer and size,
 * and the poses (bobbing, facing the frog, flapping) are worked out right.
 */
class LooksTest {

    private static final Vec2 AT = new Vec2(0.5, 0.3);
    private static final double EPSILON = 1e-9;

    /** At time 0 with phase 0, every wobble is at its middle, so poses are easy to check. */
    private static ElementLook.Moment at(double time, double drop, double heading) {
        return new ElementLook.Moment(time, 0, 40, drop, heading);
    }

    private static void assertSprite(String expected, Element element) {
        assertEquals(expected, Looks.of(element).sprite());
        assertTrue(SpriteCatalog.find(expected).isPresent(), expected + " must be listed in the catalog");
    }

    @Test
    void everyKindOfElementHasItsOwnPicture() {
        assertSprite("frog", new Frog(AT, Rank.RANK_1));
        assertSprite("lilypad", new LilyPad(AT, 0.08));
        assertSprite("turtle", new Turtle(AT, 0.07));
        assertSprite("reed", new Reed(AT, 0.1));
        assertSprite("fly", new Fly(AT));
        assertSprite("minnow", new Minnow(AT));
        assertSprite("breadcrumb", new Breadcrumb(AT));
        assertSprite("snake", new Snake(AT, 0.08));
        assertSprite("bird", new Bird(AT, 0.06));
        assertSprite("fish", new Fish(AT, 0.06));
    }

    @Test
    void thrownObjectsAndTheirIconsFollowTheirKind() {
        for (ThrowableKind kind : ThrowableKind.values()) {
            String lower = kind.name().toLowerCase();
            assertSprite(lower, new ThrownObject(AT, kind));
            assertSprite("icon_" + lower, new ThrowableIcon(AT, kind));
        }
    }

    @Test
    void thingsAreLayeredFromUnderTheWaterUpToTheAir() {
        assertEquals(Layer.UNDERWATER, Looks.of(new Fish(AT, 0.06)).layer());
        assertEquals(Layer.UNDERWATER, Looks.of(new Turtle(AT, 0.07)).layer());
        assertEquals(Layer.SURFACE, Looks.of(new LilyPad(AT, 0.08)).layer());
        assertEquals(Layer.SURFACE, Looks.of(new Snake(AT, 0.08)).layer());
        assertEquals(Layer.PICKUPS, Looks.of(new Fly(AT)).layer());
        assertEquals(Layer.FROG, Looks.of(new Frog(AT, Rank.RANK_1)).layer());
        assertEquals(Layer.AIR, Looks.of(new Bird(AT, 0.06)).layer());

        assertTrue(Layer.AIR.isAboveFrog(), "birds fly over the frog");
        assertFalse(Layer.PICKUPS.isAboveFrog(), "the frog sits on top of food");
    }

    @Test
    void smallThingsAreDrawnBiggerSoTheyCanBeSeen() {
        assertEquals(1.9, Looks.of(new Fly(AT)).scale(), EPSILON);
        assertEquals(1.4, Looks.of(new ThrowableIcon(AT, ThrowableKind.TWIG)).scale(), EPSILON);
        assertEquals(1, Looks.of(new LilyPad(AT, 0.08)).scale(), EPSILON);
    }

    @Test
    void onlyPredatorsLookDangerous() {
        assertTrue(Looks.of(new Snake(AT, 0.08)).isDangerous());
        assertTrue(Looks.of(new Bird(AT, 0.06)).isDangerous());
        assertTrue(Looks.of(new Fish(AT, 0.06)).isDangerous());
        assertFalse(Looks.of(new Turtle(AT, 0.07)).isDangerous());
        assertFalse(Looks.of(new Fly(AT)).isDangerous());
    }

    @Test
    void aFishAndABirdFaceTheFrog() {
        assertEquals(135, Looks.of(new Fish(AT, 0.06)).pose(at(0, 0, 135)).rotation(), EPSILON);
        assertEquals(-60, Looks.of(new Bird(AT, 0.06)).pose(at(0, 0, -60)).rotation(), EPSILON);
    }

    @Test
    void aSleepingTurtleKeepsStillAndAnAwakeOneSwings() {
        double peak = 1 / (4 * 0.6); // a quarter of a swing

        assertEquals(0, Looks.of(new Turtle(AT, 0.07)).pose(at(peak, 0, 0)).rotation(), EPSILON,
                "a new turtle is asleep");
        assertEquals(6, new Looks.TurtleLook(true).pose(at(peak, 0, 0)).rotation(), EPSILON);
    }

    @Test
    void aNewFloatingObjectStartsHighAndDropsIn() {
        ElementLook pad = Looks.of(new LilyPad(AT, 0.08));

        assertEquals(-36, pad.pose(at(0, 1, 0)).dy(), EPSILON);
        assertEquals(0, pad.pose(at(0, 0, 0)).dy(), EPSILON);
    }

    @Test
    void aFlyBuzzesAboutButOtherFoodOnlyBobs() {
        double time = 0.2;

        assertNotEquals(0, Looks.of(new Fly(AT)).pose(at(time, 0, 0)).dx(), EPSILON);
        assertEquals(0, Looks.of(new Minnow(AT)).pose(at(time, 0, 0)).dx(), EPSILON);
    }

    @Test
    void looksWithNothingToRememberAreShared() {
        assertSame(Looks.of(new Snake(AT, 0.08)), Looks.of(new Snake(new Vec2(0.1, 0.1), 0.05)));
    }

    @Test
    void aNullElementIsRejected() {
        assertThrows(NullPointerException.class, () -> Looks.of(null));
    }
}
