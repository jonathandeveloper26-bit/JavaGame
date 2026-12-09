package ripplepond.view;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import ripplepond.model.Balance;
import ripplepond.model.element.Element;
import ripplepond.model.element.Frog;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Level;
import ripplepond.model.level.Pond;
import ripplepond.model.level.Won;
import ripplepond.model.movement.MoveMode;
import ripplepond.model.ripple.Ripple;

/**
 * Draws one frame of the river, back to front: the water and banks, the ripples, the
 * frog's reach and the chosen target, every element and the frog on their layers, the
 * splashes and sparkles, the label of the chosen move, and on top the hurt flash, the
 * low-health warning and the banner.
 * <p>
 * It only reads: the model for what is in the river, the {@link FxInputHandler} for what
 * the player is choosing, and the {@link MotionTracker} for where things are drawn while
 * they move. Each element's look comes from {@link Looks}.
 */
final class RiverRenderer {

    /** How long a ripple takes to grow to its new size after a turn. */
    private static final double RIPPLE_GROW_SECONDS = 0.70;

    private final FxInputHandler input;
    private final MotionTracker tracker;
    private final Scenery scenery;
    private final Particles particles;
    private final HurtFlash hurt;
    private final Banner banner;

    /** The animation clock for the frame being drawn. */
    private double now;

    /**
     * Makes a renderer.
     *
     * @param input     what the player is choosing
     * @param tracker   where things are drawn while they move
     * @param scenery   the water, the banks and the frog's family
     * @param particles splashes, sparkles and confetti
     * @param hurt      the shake and red flash when the frog is hurt
     * @param banner    big words over the river
     */
    RiverRenderer(FxInputHandler input, MotionTracker tracker, Scenery scenery, Particles particles,
            HurtFlash hurt, Banner banner) {
        this.input = input;
        this.tracker = tracker;
        this.scenery = scenery;
        this.particles = particles;
        this.hurt = hurt;
        this.banner = banner;
    }

    /**
     * Draws the river as it is now.
     *
     * @param g     where to draw
     * @param map   how play-area units turn into pixels
     * @param level the level being played
     * @param time  the animation clock, in seconds
     * @param hover where the mouse is over the river, or {@code null}
     */
    void draw(GraphicsContext g, PixelMapping map, Level level, double time, Vec2 hover) {
        now = time;
        Pond pond = level.getPond();
        PixelMapping.Point origin = map.toPixels(new Vec2(0, 0));
        double width = Pond.WIDTH * map.scale();
        double height = Pond.HEIGHT * map.scale();

        g.save();
        g.beginPath();
        g.rect(origin.x(), origin.y(), width, height);
        g.clip();
        hurt.shake(g, now);

        scenery.drawWater(g, origin.x(), origin.y(), width, height, now);
        scenery.drawBanks(g, map, pond, level.getState() instanceof Won, now);
        drawRipples(g, map, pond);
        drawReachAndTargets(g, map, pond, hover);
        drawElements(g, map, pond);
        ParticleRenderer.draw(g, particles, origin.x(), origin.y(), map.scale());
        drawMoveLabel(g, map, pond);

        hurt.drawOnRiver(g, origin.x(), origin.y(), width, height, now);
        drawLowHealthWarning(g, pond.getFrog(), origin, width, height);
        banner.draw(g, origin.x(), origin.y(), width, height, now);
        g.restore();
    }

    // ------------------------------------------------------------------ ripples

    private void drawRipples(GraphicsContext g, PixelMapping map, Pond pond) {
        double maxRadius = Balance.RIPPLE_GROWTH_PER_TURN * Balance.RIPPLE_LIFETIME_TURNS;
        double grow = Easing.outCubic(tracker.sinceTurnStart(now) / RIPPLE_GROW_SECONDS);
        for (Ripple ripple : pond.ripples()) {
            PixelMapping.Point c = map.toPixels(ripple.getSource());
            double radius = Easing.lerp(ripple.getPreviousRadius(), ripple.getRadius(), grow);
            if (radius <= 0) {
                continue;
            }
            double life = Easing.clamp01(ripple.getRadius() / maxRadius);
            double alpha = 0.9 * (1 - 0.65 * life);
            double r = radius * map.scale();
            g.setFill(Color.rgb(255, 255, 255, 0.06 * (1 - life)));
            g.fillOval(c.x() - r, c.y() - r, 2 * r, 2 * r);
            double[] scales = {1.0, 0.78, 0.56};
            for (int i = 0; i < scales.length; i++) {
                double rr = r * scales[i];
                g.setStroke(Color.rgb(230, 248, 255, alpha * (1 - i * 0.28)));
                g.setLineWidth(Math.max(1.5, map.scale() * (0.0045 - i * 0.0012)));
                g.strokeOval(c.x() - rr, c.y() - rr, 2 * rr, 2 * rr);
            }
        }
    }

    // ------------------------------------------------------------------ the player's choices

    private double pulse() {
        return 0.5 + 0.5 * Math.sin(now * 4);
    }

    /** The frog's reach, the line to the chosen spot, and the object about to be thrown. */
    private void drawReachAndTargets(GraphicsContext g, PixelMapping map, Pond pond, Vec2 hover) {
        Frog frog = pond.getFrog();
        Motion frogMotion = tracker.motionOf(frog, true, now);
        PixelMapping.Point from = map.toPixels(new Vec2(frogMotion.x(now), frogMotion.y(now)));
        FxInputHandler.Pending pending = input.pending();

        if (input.choosingMove()) {
            double reach = input.moveMode().maxDistance(frog) * map.scale();
            g.setFill(Color.rgb(255, 255, 255, 0.06));
            g.fillOval(from.x() - reach, from.y() - reach, 2 * reach, 2 * reach);
            g.setStroke(Color.rgb(255, 255, 255, 0.55));
            g.setLineWidth(2);
            g.setLineDashes(10, 8);
            g.setLineDashOffset(-now * 22);
            g.strokeOval(from.x() - reach, from.y() - reach, 2 * reach, 2 * reach);
            g.setLineDashes((double[]) null);
        }

        if (pending.moveTarget() != null) {
            boolean ok = moveIsPossible(pond, pending.moveTarget());
            PixelMapping.Point to = map.toPixels(pending.moveTarget());
            g.setStroke(ok ? Color.web("#fff6b0") : Color.web("#ff8a80"));
            g.setLineWidth(3);
            g.setLineDashes(8, 8);
            g.setLineDashOffset(-now * 30);
            g.strokeLine(from.x(), from.y(), to.x(), to.y());
            g.setLineDashes((double[]) null);
            double r = 9 + 3 * pulse();
            g.strokeOval(to.x() - r, to.y() - r, 2 * r, 2 * r);
        }

        // the object about to be thrown: a ghost under the mouse, then pinned to the chosen spot
        if (input.choosingThrow() && pending.throwKind() != null) {
            ThrowableKind kind = pending.throwKind();
            Vec2 spot = pending.throwTarget() != null ? pending.throwTarget() : hover;
            if (spot != null) {
                boolean free = pond.isFree(spot, kind.size());
                PixelMapping.Point p = map.toPixels(spot);
                double d = kind.size() * map.scale();
                g.setStroke(free ? Color.rgb(255, 255, 255, 0.8) : Color.rgb(255, 120, 110, 0.9));
                g.setLineWidth(2);
                g.setLineDashes(7, 7);
                g.setLineDashOffset(-now * 20);
                g.strokeOval(p.x() - d / 2 - 3, p.y() - d / 2 - 3, d + 6, d + 6);
                g.setLineDashes((double[]) null);
                Draw.sprite(g, Sprites.get(kind.name().toLowerCase()), p.x(), p.y(), d, d, 0,
                        free ? 0.45 + 0.25 * pulse() : 0.2);
            }
        }
    }

    private boolean moveIsPossible(Pond pond, Vec2 target) {
        Frog frog = pond.getFrog();
        MoveMode mode = input.moveMode();
        return mode.isLegal(frog, target, pond) && frog.canAfford(mode, target);
    }

    /**
     * The label over the chosen spot, such as "Hop 0.11  costs 2.0 energy". It is drawn
     * after the elements, so that a lily pad or an icon on the spot does not hide it.
     */
    private void drawMoveLabel(GraphicsContext g, PixelMapping map, Pond pond) {
        Vec2 target = input.pending().moveTarget();
        if (target == null) {
            return;
        }
        MoveMode mode = input.moveMode();
        boolean ok = moveIsPossible(pond, target);
        double distance = pond.getFrog().getPosition().distanceTo(target);
        String text = ok ? String.format("%s %.2f  costs %.1f energy", mode, distance,
                mode.costFor(distance)) : "Can't " + mode.toString().toLowerCase() + " there";
        PixelMapping.Point to = map.toPixels(target);
        drawTag(g, text, to.x(), to.y() - 26 - 3 * pulse(), ok);
    }

    private static void drawTag(GraphicsContext g, String text, double cx, double cy, boolean ok) {
        Font font = Font.font("Segoe UI", FontWeight.BOLD, 14);
        Text measure = new Text(text);
        measure.setFont(font);
        double w = measure.getLayoutBounds().getWidth() + 20;
        double h = 26;
        g.setFill(Color.rgb(10, 30, 44, 0.88));
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, 12, 12);
        g.setFill(ok ? Color.web("#ffffff") : Color.web("#ffb4ab"));
        g.setFont(font);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText(text, cx, cy + 5);
    }

    // ------------------------------------------------------------------ elements and the frog

    private void drawElements(GraphicsContext g, PixelMapping map, Pond pond) {
        tracker.forgetGone(pond);
        List<Element> ordered = new ArrayList<>(pond.elementsInOrder());
        // stable sort: by layer, and top to bottom inside a layer
        ordered.sort(Comparator.comparing(element -> Looks.of(element).layer()));
        boolean frogDone = false;
        for (Element element : ordered) {
            ElementLook look = Looks.of(element);
            if (!frogDone && look.layer().isAboveFrog()) {
                drawFrog(g, map, pond.getFrog());
                frogDone = true;
            }
            drawElement(g, map, element, look, pond.getFrog());
        }
        if (!frogDone) {
            drawFrog(g, map, pond.getFrog());
        }
    }

    private void drawElement(GraphicsContext g, PixelMapping map, Element element, ElementLook look,
            Frog frog) {
        Motion motion = tracker.motionOf(element, false, now);
        double mx = motion.x(now);
        double my = motion.y(now);
        PixelMapping.Point p = map.toPixels(new Vec2(mx, my));
        double d = element.getSize() * map.scale();
        double drop = MotionTracker.drop(tracker.ageOf(element, now));
        Vec2 frogAt = tracker.drawnAt(frog, now);
        ElementLook.Moment moment = new ElementLook.Moment(now,
                (System.identityHashCode(element) % 628) / 100.0, d, drop,
                Draw.headingDegrees(mx, my, frogAt.getX(), frogAt.getY()));

        look.drawUnder(g, p.x(), p.y(), moment);
        Pose pose = look.pose(moment);
        double x = p.x() + pose.dx();
        double y = p.y() + pose.dy();
        Image image = Sprites.get(look.sprite());
        if (image == null) {
            g.setFill(look.isDangerous() ? Color.web("#d64541") : Color.web("#b07a4a"));
            g.fillOval(x - d / 2, y - d / 2, d, d);
            return;
        }
        double shown = d * look.scale();
        double height = shown * image.getHeight() / image.getWidth();
        double scaleIn = 1 + drop * 0.5; // a new object drops in from a little bigger
        Draw.sprite(g, image, x, y, shown * pose.stretch() * scaleIn, height * scaleIn,
                pose.rotation(), 1);
    }

    private void drawFrog(GraphicsContext g, PixelMapping map, Frog frog) {
        ElementLook look = Looks.of(frog);
        Motion motion = tracker.motionOf(frog, true, now);
        PixelMapping.Point p = map.toPixels(new Vec2(motion.x(now), motion.y(now)));
        double lift = motion.lift(now) * map.scale();
        double size = frog.getSize() * map.scale() * look.scale();
        boolean airborne = motion.lift(now) > 0.0005;
        double breathe = airborne ? 1 : 1 + 0.025 * Math.sin(now * 2.4);
        double squash = motion.squash(now) * breathe;

        // the shadow stays on the ground and shrinks while the frog is in the air
        double shrink = Math.max(0.45, 1 - lift / (size * 2));
        Draw.shadow(g, p.x(), p.y() + size * 0.22, size * 0.75 * shrink, size * 0.34 * shrink, 0.30);
        Draw.sprite(g, Sprites.get(look.sprite()), p.x(), p.y() - lift - size * 0.04, size / squash,
                size * squash, tracker.frogAngle(), 1);
        hurt.drawOnFrog(g, p.x(), p.y() - lift, size, now);
    }

    // ------------------------------------------------------------------ warnings

    /** A red glow that beats around the river's edges while the frog's health is low. */
    private void drawLowHealthWarning(GraphicsContext g, Frog frog, PixelMapping.Point origin,
            double width, double height) {
        if (frog.getHealth() <= frog.getRank().maxHealth() * 0.3 && frog.isAlive()) {
            double beat = 0.5 + 0.5 * Math.sin(now * 5);
            g.setStroke(Color.rgb(255, 60, 60, 0.18 + 0.20 * beat));
            g.setLineWidth(10);
            g.strokeRect(origin.x() + 5, origin.y() + 5, width - 10, height - 10);
        }
    }
}
