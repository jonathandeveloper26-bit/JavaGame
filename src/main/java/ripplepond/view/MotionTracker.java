package ripplepond.view;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import ripplepond.model.element.Element;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Pond;

/**
 * Remembers where each element is drawn while it moves, so the river is animated even
 * though the model moves things at once.
 * <p>
 * When the model puts an element at a new place, the tracker starts a {@link Motion} from
 * where the element is drawn to its new place: other elements glide, and the frog hops
 * when it has just been told to move. It also turns the frog smoothly towards where it
 * hops, notes when a new element appears (so it can drop in), and notes when each turn
 * starts (so ripples can grow).
 * <p>
 * No JavaFX in here, so it is unit tested.
 */
final class MotionTracker {

    /** How long a hop of length 0 takes; longer hops take longer. */
    static final double HOP_BASE_SECONDS = 0.30;

    /** How much longer a hop takes for each unit of distance. */
    static final double HOP_SECONDS_PER_UNIT = 1.5;

    /** How long a pushed element takes to glide to its new place. */
    static final double GLIDE_SECONDS = 0.55;

    /** How long a new element takes to drop into place. */
    static final double DROP_SECONDS = 0.5;

    /** The highest a hop rises, in play-area units. */
    private static final double MAX_HOP_HEIGHT = 0.07;

    /** How fast the frog turns towards where it hops: bigger is faster. */
    private static final double TURN_RATE = 14;

    private final Map<Element, Motion> motions = new IdentityHashMap<>();
    private final Map<Element, Double> born = new IdentityHashMap<>();
    private boolean hopPending;
    private double hopSeconds;
    private double frogAngle;
    private double frogTargetAngle;
    private int lastTurn = -1;
    private double turnStart = Double.NEGATIVE_INFINITY;

    /**
     * Returns how long a hop takes.
     *
     * @param distance how far the frog hops, in play-area units
     * @return the hop's length, in seconds
     */
    static double hopSeconds(double distance) {
        return HOP_BASE_SECONDS + distance * HOP_SECONDS_PER_UNIT;
    }

    /**
     * Returns how far a new element still has to fall into place.
     *
     * @param age seconds since the element appeared
     * @return 1 when it appears, then bouncing down to 0 at {@link #DROP_SECONDS}
     */
    static double drop(double age) {
        return age < DROP_SECONDS ? 1 - Easing.outBounce(age / DROP_SECONDS) : 0;
    }

    /**
     * Starts afresh for a new pond: everything rests where it is, and nothing drops in.
     *
     * @param pond the pond of the level just loaded
     * @param turn the level's turn
     */
    void reset(Pond pond, int turn) {
        motions.clear();
        born.clear();
        hopPending = false;
        hopSeconds = 0;
        frogAngle = 0;
        frogTargetAngle = 0;
        lastTurn = turn;
        turnStart = Double.NEGATIVE_INFINITY;
        for (Element element : pond.elementsInOrder()) {
            rest(element);
            born.put(element, Double.NEGATIVE_INFINITY);
        }
        rest(pond.getFrog());
    }

    private void rest(Element element) {
        Vec2 at = element.getPosition();
        motions.put(element, Motion.resting(at.getX(), at.getY()));
    }

    /**
     * Says that the frog's next move is a hop, so it is shown jumping rather than gliding.
     *
     * @param distance how far the frog hops, in play-area units
     */
    void expectHop(double distance) {
        hopPending = true;
        hopSeconds = hopSeconds(distance);
    }

    /**
     * Returns how long the last hop takes, so that effects can wait for the frog to land.
     *
     * @return the length of the last hop, in seconds; 0 before any hop
     */
    double lastHopSeconds() {
        return hopSeconds;
    }

    /**
     * Notes the level's turn, so that {@link #sinceTurnStart} counts from when it changed.
     *
     * @param turn the level's turn
     * @param now  the animation clock, in seconds
     */
    void noteTurn(int turn, double now) {
        if (turn != lastTurn) {
            lastTurn = turn;
            turnStart = now;
        }
    }

    /**
     * Returns how long ago the current turn started.
     *
     * @param now the animation clock, in seconds
     * @return seconds since the turn changed; infinite if it has not changed since the reset
     */
    double sinceTurnStart(double now) {
        return now - turnStart;
    }

    /**
     * Returns where an element is drawn now, starting a new motion if the model moved it.
     *
     * @param element the element
     * @param isFrog  {@code true} for the frog, whose moves can be hops
     * @param now     the animation clock, in seconds
     * @return the element's motion
     */
    Motion motionOf(Element element, boolean isFrog, double now) {
        Vec2 at = element.getPosition();
        Motion current = motions.get(element);
        if (current == null) { // a new element: it drops in from where it is
            born.putIfAbsent(element, now);
            current = Motion.resting(at.getX(), at.getY());
            motions.put(element, current);
            return current;
        }
        if (Math.abs(current.targetX() - at.getX()) > 1e-9
                || Math.abs(current.targetY() - at.getY()) > 1e-9) {
            double fromX = current.x(now);
            double fromY = current.y(now);
            double distance = Math.hypot(at.getX() - fromX, at.getY() - fromY);
            boolean hop = isFrog && hopPending;
            double seconds = hop ? hopSeconds(distance) : GLIDE_SECONDS;
            double arc = hop ? Math.min(MAX_HOP_HEIGHT, distance * 0.55) : 0;
            current = new Motion(fromX, fromY, at.getX(), at.getY(), now, seconds, arc);
            motions.put(element, current);
            if (hop) {
                hopPending = false;
                if (distance > 0.004) {
                    frogTargetAngle = Draw.headingDegrees(fromX, fromY, at.getX(), at.getY());
                }
            }
        }
        return current;
    }

    /**
     * Returns where an element is drawn now, without starting a motion.
     *
     * @param element the element
     * @param now     the animation clock, in seconds
     * @return where it is drawn, or its real place if it is not tracked yet
     */
    Vec2 drawnAt(Element element, double now) {
        Motion motion = motions.get(element);
        return motion == null ? element.getPosition() : new Vec2(motion.x(now), motion.y(now));
    }

    /**
     * Returns how long ago an element appeared.
     *
     * @param element the element
     * @param now     the animation clock, in seconds
     * @return seconds since it appeared; infinite if it was there when the level started
     */
    double ageOf(Element element, double now) {
        return now - born.getOrDefault(element, Double.NEGATIVE_INFINITY);
    }

    /**
     * Forgets the elements that are no longer in the pond.
     *
     * @param pond the pond
     */
    void forgetGone(Pond pond) {
        Set<Element> present = Collections.newSetFromMap(new IdentityHashMap<>());
        present.addAll(pond.elementsInOrder());
        present.add(pond.getFrog());
        motions.keySet().retainAll(present);
        born.keySet().retainAll(present);
    }

    /**
     * Turns the frog part of the way towards where it last hopped.
     *
     * @param dt seconds since the last frame
     */
    void turnFrog(double dt) {
        frogAngle = Draw.turnTowards(frogAngle, frogTargetAngle, 1 - Math.exp(-dt * TURN_RATE));
    }

    /**
     * Returns which way the frog faces.
     *
     * @return the angle in degrees, clockwise from up
     */
    double frogAngle() {
        return frogAngle;
    }
}
