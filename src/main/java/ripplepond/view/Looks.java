package ripplepond.view;

import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import ripplepond.model.element.Element;
import ripplepond.model.element.ElementVisitor;
import ripplepond.model.element.Frog;
import ripplepond.model.element.LilyPad;
import ripplepond.model.element.Reed;
import ripplepond.model.element.ThrownObject;
import ripplepond.model.element.Turtle;
import ripplepond.model.element.pickup.Breadcrumb;
import ripplepond.model.element.pickup.Fly;
import ripplepond.model.element.pickup.Minnow;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Snake;

/**
 * Gives each element its {@link ElementLook}: a visitor (the Visitor pattern) with one
 * method per kind of element. This is the one place that ties model classes to pictures,
 * so the model never knows about art, and the view never asks what class an element is.
 * <p>
 * Kinds that look alike share a look class: lily pads and thrown objects float the same
 * way, and minnows, breadcrumbs and throwable icons bob the same way.
 */
final class Looks implements ElementVisitor<ElementLook> {

    private static final Looks VISITOR = new Looks();

    private static final ElementLook FROG = new FrogLook();
    private static final ElementLook LILY_PAD = new FloatingLook("lilypad");
    private static final ElementLook REED = new ReedLook();
    private static final ElementLook FLY = new FlyLook();
    private static final ElementLook MINNOW = new PickupLook("minnow", 1.7, false);
    private static final ElementLook BREADCRUMB = new PickupLook("breadcrumb", 1.8, false);
    private static final ElementLook SNAKE = new SnakeLook();
    private static final ElementLook BIRD = new BirdLook();
    private static final ElementLook FISH = new FishLook();

    private Looks() {
    }

    /**
     * Returns how an element looks.
     *
     * @param element any element of the river
     * @return its look
     * @throws NullPointerException if {@code element} is {@code null}
     */
    static ElementLook of(Element element) {
        return Objects.requireNonNull(element, "element").accept(VISITOR);
    }

    @Override
    public ElementLook visitFrog(Frog frog) {
        return FROG;
    }

    @Override
    public ElementLook visitLilyPad(LilyPad pad) {
        return LILY_PAD;
    }

    @Override
    public ElementLook visitThrownObject(ThrownObject thrown) {
        return new FloatingLook(thrown.getKind().name().toLowerCase());
    }

    @Override
    public ElementLook visitReed(Reed reed) {
        return REED;
    }

    @Override
    public ElementLook visitTurtle(Turtle turtle) {
        return new TurtleLook(turtle.isAwake());
    }

    @Override
    public ElementLook visitFly(Fly fly) {
        return FLY;
    }

    @Override
    public ElementLook visitMinnow(Minnow minnow) {
        return MINNOW;
    }

    @Override
    public ElementLook visitBreadcrumb(Breadcrumb breadcrumb) {
        return BREADCRUMB;
    }

    @Override
    public ElementLook visitThrowableIcon(ThrowableIcon icon) {
        return new PickupLook("icon_" + icon.getKind().name().toLowerCase(), 1.4, true);
    }

    @Override
    public ElementLook visitSnake(Snake snake) {
        return SNAKE;
    }

    @Override
    public ElementLook visitBird(Bird bird) {
        return BIRD;
    }

    @Override
    public ElementLook visitFish(Fish fish) {
        return FISH;
    }

    // ---- the looks

    /**
     * The frog. It is drawn by the level view itself, with its hop and squash; this look
     * only says which picture it uses and that it sits above everything in the water.
     */
    static final class FrogLook extends ElementLook {

        FrogLook() {
            super("frog", Layer.FROG, 1.5);
        }
    }

    /** Lily pads and thrown objects: they rock gently and cast a shadow on the water. */
    static final class FloatingLook extends ElementLook {

        FloatingLook(String sprite) {
            super(sprite, Layer.SURFACE, 1);
        }

        @Override
        Pose pose(Moment m) {
            double bob = Easing.wobble(m.time(), 0.45, m.phase(), m.size() * 0.03);
            return new Pose(0, bob - m.drop() * m.size() * 0.9,
                    Easing.wobble(m.time(), 0.12, m.phase(), 3.5), 1);
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            double d = m.size();
            double shrink = 1 - m.drop() * 0.3;
            Draw.shadow(g, x + d * 0.05, y + d * 0.12, d * 0.95 * shrink, d * 0.7 * shrink,
                    0.20 * (1 - m.drop() * 0.5));
        }
    }

    /** A reed clump: it sways a little in the wind. */
    static final class ReedLook extends ElementLook {

        ReedLook() {
            super("reed", Layer.SURFACE, 1.1);
        }

        @Override
        Pose pose(Moment m) {
            return new Pose(0, 0, Easing.wobble(m.time(), 0.25, m.phase(), 2.5), 1);
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            double d = m.size();
            Draw.shadow(g, x + d * 0.05, y + d * 0.15, d * 0.9, d * 0.6, 0.18);
        }
    }

    /** A turtle: it breathes; asleep it has little "z"s, awake it swings about. */
    static final class TurtleLook extends ElementLook {

        private final boolean awake;

        TurtleLook(boolean awake) {
            super("turtle", Layer.UNDERWATER, 1.1);
            this.awake = awake;
        }

        @Override
        Pose pose(Moment m) {
            double breath = 1 + 0.025 * Math.sin(m.time() * 1.8 + m.phase());
            double swing = awake ? Easing.wobble(m.time(), 0.6, m.phase(), 6) : 0;
            return new Pose(0, 0, swing, breath);
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            if (awake) {
                return;
            }
            double d = m.size();
            g.setTextAlign(TextAlignment.CENTER);
            for (int i = 0; i < 3; i++) {
                double t = (m.time() * 0.35 + i / 3.0) % 1.0;
                double size = d * (0.22 + 0.22 * t);
                g.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(8, size)));
                g.setFill(Color.rgb(255, 255, 255, Math.sin(Math.PI * t) * 0.9));
                g.fillText("z", x + d * (0.45 + 0.35 * t), y - d * (0.25 + 0.85 * t));
            }
        }
    }

    /** Food and throwable icons: they bob and pulse inside a soft glow. */
    static class PickupLook extends ElementLook {

        private final boolean icon;

        PickupLook(String sprite, double scale, boolean icon) {
            super(sprite, Layer.PICKUPS, scale);
            this.icon = icon;
        }

        /** How far the pickup has bobbed down, in pixels. */
        static double bob(Moment m) {
            return Easing.wobble(m.time(), 0.8, m.phase(), m.size() * 0.15);
        }

        @Override
        Pose pose(Moment m) {
            return new Pose(0, bob(m), 0, 1 + 0.07 * Math.sin(m.time() * 3.2 + m.phase()));
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            double cy = y + bob(m);
            double pulse = 0.5 + 0.5 * Math.sin(m.time() * 3 + m.phase());
            double r = m.size() * (icon ? 1.15 : 1.05) * (0.9 + 0.2 * pulse);
            g.setFill(Color.rgb(255, 244, 170, 0.22 + 0.18 * pulse));
            g.fillOval(x - r, cy - r, 2 * r, 2 * r);
            if (icon) { // a turning dashed ring, so icons stand out from food
                g.setStroke(Color.rgb(255, 255, 255, 0.55 + 0.3 * pulse));
                g.setLineWidth(2);
                g.setLineDashes(6, 6);
                g.setLineDashOffset(-m.time() * 12);
                g.strokeOval(x - r, cy - r, 2 * r, 2 * r);
                g.setLineDashes((double[]) null);
            }
        }
    }

    /** A fly: a pickup that also buzzes around its spot, beating its wings fast. */
    static final class FlyLook extends PickupLook {

        FlyLook() {
            super("fly", 1.9, false);
        }

        @Override
        Pose pose(Moment m) {
            double d = m.size();
            return new Pose(Math.sin(m.time() * 7 + m.phase()) * d * 0.25,
                    bob(m) + Math.cos(m.time() * 9 + m.phase()) * d * 0.25, 0,
                    0.8 + 0.2 * Math.abs(Math.sin(m.time() * 38 + m.phase())));
        }
    }

    /** A snake: it wriggles on the surface. */
    static final class SnakeLook extends ElementLook {

        SnakeLook() {
            super("snake", Layer.SURFACE, 1.25);
        }

        @Override
        boolean isDangerous() {
            return true;
        }

        @Override
        Pose pose(Moment m) {
            return new Pose(0, 0, Easing.wobble(m.time(), 0.8, m.phase(), 9), 1);
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            double d = m.size();
            Draw.shadow(g, x + d * 0.04, y + d * 0.2, d * 0.9, d * 0.5, 0.2);
        }
    }

    /** A bird: it faces the frog, flaps and hovers, and its shadow falls on the water. */
    static final class BirdLook extends ElementLook {

        BirdLook() {
            super("bird", Layer.AIR, 1.4);
        }

        @Override
        boolean isDangerous() {
            return true;
        }

        @Override
        Pose pose(Moment m) {
            double flap = 0.85 + 0.15 * Math.abs(Math.sin(m.time() * 9 + m.phase()));
            return new Pose(0, Easing.wobble(m.time(), 0.7, m.phase(), m.size() * 0.08),
                    m.heading(), flap);
        }

        @Override
        void drawUnder(GraphicsContext g, double x, double y, Moment m) {
            double d = m.size();
            Draw.shadow(g, x + d * 0.5, y + d * 0.9, d * 0.8 * pose(m).stretch(), d * 0.4, 0.18);
        }
    }

    /** A fish: it faces the frog and swishes its tail. */
    static final class FishLook extends ElementLook {

        FishLook() {
            super("fish", Layer.UNDERWATER, 1.35);
        }

        @Override
        boolean isDangerous() {
            return true;
        }

        @Override
        Pose pose(Moment m) {
            return new Pose(0, 0, m.heading() + Easing.wobble(m.time(), 2.2, m.phase(), 5), 1);
        }
    }
}
