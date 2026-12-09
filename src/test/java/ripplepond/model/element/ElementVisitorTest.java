package ripplepond.model.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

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
 * Tests for the Visitor pattern on elements: each kind of element calls back the
 * {@link ElementVisitor} method made for it, and passes itself.
 */
class ElementVisitorTest {

    private static final Vec2 AT = new Vec2(0.5, 0.5);
    private static final double SIZE = 0.05;

    /** Answers with the name of the method that was called, and remembers the element. */
    private static final class NameVisitor implements ElementVisitor<String> {

        private Element visited;

        private String record(Element element, String name) {
            visited = element;
            return name;
        }

        @Override
        public String visitFrog(Frog frog) {
            return record(frog, "frog");
        }

        @Override
        public String visitLilyPad(LilyPad pad) {
            return record(pad, "lily pad");
        }

        @Override
        public String visitThrownObject(ThrownObject thrown) {
            return record(thrown, "thrown object");
        }

        @Override
        public String visitReed(Reed reed) {
            return record(reed, "reed");
        }

        @Override
        public String visitTurtle(Turtle turtle) {
            return record(turtle, "turtle");
        }

        @Override
        public String visitFly(Fly fly) {
            return record(fly, "fly");
        }

        @Override
        public String visitMinnow(Minnow minnow) {
            return record(minnow, "minnow");
        }

        @Override
        public String visitBreadcrumb(Breadcrumb breadcrumb) {
            return record(breadcrumb, "breadcrumb");
        }

        @Override
        public String visitThrowableIcon(ThrowableIcon icon) {
            return record(icon, "throwable icon");
        }

        @Override
        public String visitSnake(Snake snake) {
            return record(snake, "snake");
        }

        @Override
        public String visitBird(Bird bird) {
            return record(bird, "bird");
        }

        @Override
        public String visitFish(Fish fish) {
            return record(fish, "fish");
        }
    }

    private static void assertVisitedAs(String expected, Element element) {
        NameVisitor visitor = new NameVisitor();

        assertEquals(expected, element.accept(visitor));
        assertSame(element, visitor.visited, "the element passes itself to the visitor");
    }

    @Test
    void theFrogAndThingsFloatingInTheRiverCallTheirOwnMethods() {
        assertVisitedAs("frog", new Frog(AT, Rank.RANK_1));
        assertVisitedAs("lily pad", new LilyPad(AT, SIZE));
        assertVisitedAs("thrown object", new ThrownObject(AT, ThrowableKind.PLANK));
        assertVisitedAs("reed", new Reed(AT, SIZE));
        assertVisitedAs("turtle", new Turtle(AT, SIZE));
    }

    @Test
    void pickupsCallTheirOwnMethods() {
        assertVisitedAs("fly", new Fly(AT));
        assertVisitedAs("minnow", new Minnow(AT));
        assertVisitedAs("breadcrumb", new Breadcrumb(AT));
        assertVisitedAs("throwable icon", new ThrowableIcon(AT, ThrowableKind.LOG));
    }

    @Test
    void predatorsCallTheirOwnMethods() {
        assertVisitedAs("snake", new Snake(AT, SIZE));
        assertVisitedAs("bird", new Bird(AT, SIZE));
        assertVisitedAs("fish", new Fish(AT, SIZE));
    }

    @Test
    void aVisitorCanReturnAnyType() {
        ElementVisitor<Boolean> isPredator = new ElementVisitor<>() {
            @Override public Boolean visitFrog(Frog frog) { return false; }
            @Override public Boolean visitLilyPad(LilyPad pad) { return false; }
            @Override public Boolean visitThrownObject(ThrownObject thrown) { return false; }
            @Override public Boolean visitReed(Reed reed) { return false; }
            @Override public Boolean visitTurtle(Turtle turtle) { return false; }
            @Override public Boolean visitFly(Fly fly) { return false; }
            @Override public Boolean visitMinnow(Minnow minnow) { return false; }
            @Override public Boolean visitBreadcrumb(Breadcrumb breadcrumb) { return false; }
            @Override public Boolean visitThrowableIcon(ThrowableIcon icon) { return false; }
            @Override public Boolean visitSnake(Snake snake) { return true; }
            @Override public Boolean visitBird(Bird bird) { return true; }
            @Override public Boolean visitFish(Fish fish) { return true; }
        };

        assertEquals(true, new Snake(AT, SIZE).accept(isPredator));
        assertEquals(false, new LilyPad(AT, SIZE).accept(isPredator));
    }
}
