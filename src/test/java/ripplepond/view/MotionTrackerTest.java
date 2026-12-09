package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import ripplepond.model.element.Element;
import ripplepond.model.element.ElementVisitor;
import ripplepond.model.element.Frog;
import ripplepond.model.element.LilyPad;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Level;
import ripplepond.model.level.Pond;
import ripplepond.model.progress.Rank;

/**
 * Tests for {@link MotionTracker}: things glide to where the model put them, the frog hops
 * and turns, new things drop in, and the turn clock restarts when the turn changes.
 */
class MotionTrackerTest {

    private static final double EPSILON = 1e-9;

    /** An element the test can move, since the model only moves elements during a turn. */
    private static final class Movable implements Element {

        private Vec2 position;

        Movable(double x, double y) {
            position = new Vec2(x, y);
        }

        void moveTo(double x, double y) {
            position = new Vec2(x, y);
        }

        @Override
        public Vec2 getPosition() {
            return position;
        }

        @Override
        public double getSize() {
            return 0.04;
        }

        @Override
        public double getRadius() {
            return 0.02;
        }

        @Override
        public boolean touches(Element other) {
            return false;
        }

        @Override
        public double distanceTo(Element other) {
            return position.distanceTo(other.getPosition());
        }

        @Override
        public void reactTo(Vec2 push, Level level) {
        }

        @Override
        public <R> R accept(ElementVisitor<R> visitor) {
            throw new UnsupportedOperationException("test helper, not a real kind of element");
        }
    }

    private final Frog frog = new Frog(new Vec2(0.5, 0.6), Rank.RANK_1);
    private final Pond pond = new Pond(Pond.WIDTH, Pond.HEIGHT, frog);
    private final MotionTracker tracker = new MotionTracker();

    @Test
    void longerHopsTakeLonger() {
        assertEquals(0.30, MotionTracker.hopSeconds(0), EPSILON);
        assertEquals(0.45, MotionTracker.hopSeconds(0.1), EPSILON);
    }

    @Test
    void aNewThingDropsInWithABounce() {
        assertEquals(1, MotionTracker.drop(0), EPSILON);
        assertEquals(0, MotionTracker.drop(0.5), EPSILON);
        assertEquals(0, MotionTracker.drop(Double.POSITIVE_INFINITY), EPSILON);
    }

    @Test
    void thingsAlreadyThereWhenTheLevelStartsDoNotDropIn() {
        LilyPad pad = new LilyPad(new Vec2(0.3, 0.3), 0.08);
        pond.add(pad);
        tracker.reset(pond, 0);

        assertEquals(Double.POSITIVE_INFINITY, tracker.ageOf(pad, 5));
    }

    @Test
    void aThingThatAppearsLaterIsTimedFromWhenItWasFirstSeen() {
        tracker.reset(pond, 0);
        Movable thrown = new Movable(0.2, 0.3);

        tracker.motionOf(thrown, false, 4);

        assertEquals(0.25, tracker.ageOf(thrown, 4.25), EPSILON);
    }

    @Test
    void aMovedThingGlidesToItsNewPlace() {
        Movable thing = new Movable(0.2, 0.3);
        tracker.motionOf(thing, false, 0);
        thing.moveTo(0.4, 0.3);

        Motion glide = tracker.motionOf(thing, false, 1);

        assertEquals(0.2, glide.x(1), EPSILON);
        assertEquals(0.4, glide.x(1 + MotionTracker.GLIDE_SECONDS), EPSILON);
        assertEquals(0, glide.lift(1 + MotionTracker.GLIDE_SECONDS / 2), EPSILON, "a glide stays flat");
    }

    @Test
    void theFrogHopsWhenToldToAndTurnsTowardsWhereItHops() {
        Movable frogStandIn = new Movable(0.5, 0.6);
        tracker.motionOf(frogStandIn, true, 0);
        tracker.expectHop(0.1);
        frogStandIn.moveTo(0.6, 0.6);

        Motion hop = tracker.motionOf(frogStandIn, true, 1);

        assertEquals(0.45, tracker.lastHopSeconds(), EPSILON);
        assertTrue(hop.lift(1 + MotionTracker.hopSeconds(0.1) / 2) > 0, "the frog is in the air");
        for (int frame = 0; frame < 60; frame++) {
            tracker.turnFrog(1 / 60.0);
        }
        assertEquals(90, tracker.frogAngle(), 0.01, "facing right");
    }

    @Test
    void theFrogGlidesWhenPushedRatherThanToldToHop() {
        Movable frogStandIn = new Movable(0.5, 0.6);
        tracker.motionOf(frogStandIn, true, 0);
        frogStandIn.moveTo(0.6, 0.6);

        Motion glide = tracker.motionOf(frogStandIn, true, 1);

        assertEquals(0, glide.lift(1 + MotionTracker.GLIDE_SECONDS / 2), EPSILON);
        assertEquals(0, tracker.frogAngle(), EPSILON, "a push does not turn the frog");
    }

    @Test
    void theTurnClockRestartsOnlyWhenTheTurnChanges() {
        tracker.reset(pond, 0);
        assertEquals(Double.POSITIVE_INFINITY, tracker.sinceTurnStart(2));

        tracker.noteTurn(1, 3);
        tracker.noteTurn(1, 3.1);

        assertEquals(0.2, tracker.sinceTurnStart(3.2), EPSILON);
    }

    @Test
    void thingsThatLeftThePondAreForgotten() {
        Movable eaten = new Movable(0.2, 0.3);
        tracker.motionOf(eaten, false, 0);
        eaten.moveTo(0.4, 0.3);
        tracker.motionOf(eaten, false, 1);

        tracker.forgetGone(pond);

        assertEquals(0.4, tracker.drawnAt(eaten, 1.1).getX(), EPSILON, "back to its real place");
        assertEquals(Double.POSITIVE_INFINITY, tracker.ageOf(eaten, 1.1));
    }
}
