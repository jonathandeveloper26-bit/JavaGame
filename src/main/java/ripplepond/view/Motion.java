package ripplepond.view;

/**
 * One piece of movement of a drawn object: it glides (or hops) from one point to another
 * over a short time. The game model moves objects instantly; the view uses a {@code Motion}
 * to show the move gradually.
 * <p>
 * Positions are in play-area widths, times are in seconds on the view's animation clock.
 * This class has no JavaFX in it, so it can be unit tested without a window.
 */
final class Motion {

    private final double fromX;
    private final double fromY;
    private final double toX;
    private final double toY;
    private final double start;
    private final double duration;
    private final double arcHeight;

    /**
     * Creates a motion.
     *
     * @param fromX     where the object is drawn when the motion starts
     * @param fromY     where the object is drawn when the motion starts
     * @param toX       where the object ends up
     * @param toY       where the object ends up
     * @param start     the clock time the motion starts
     * @param duration  how long it lasts; 0 or less means it is over at once
     * @param arcHeight how high the object rises in the middle, for a hop; 0 for a glide
     */
    Motion(double fromX, double fromY, double toX, double toY, double start, double duration,
            double arcHeight) {
        this.fromX = fromX;
        this.fromY = fromY;
        this.toX = toX;
        this.toY = toY;
        this.start = start;
        this.duration = duration;
        this.arcHeight = arcHeight;
    }

    /** A motion that is already over, so the object just sits at the given point. */
    static Motion resting(double x, double y) {
        return new Motion(x, y, x, y, 0, 0, 0);
    }

    /** Progress from 0 (just started) to 1 (arrived). */
    double progress(double now) {
        if (!(duration > 0)) {
            return 1;
        }
        return Easing.clamp01((now - start) / duration);
    }

    /** Whether the object has arrived. */
    boolean isDone(double now) {
        return progress(now) >= 1;
    }

    /** The x position at the given time, on the ground. */
    double x(double now) {
        return Easing.lerp(fromX, toX, ease(now));
    }

    /** The y position at the given time, on the ground. */
    double y(double now) {
        return Easing.lerp(fromY, toY, ease(now));
    }

    /** How far the object is lifted off the ground (0 when gliding or at rest). */
    double lift(double now) {
        return arcHeight * Easing.arc(progress(now));
    }

    /**
     * How much the object is stretched or squashed: above 1 while rising, below 1 as it
     * lands. Multiply the drawn height by this and divide the width by it.
     */
    double squash(double now) {
        if (arcHeight <= 0) {
            return 1;
        }
        double p = progress(now);
        if (p >= 1) {
            return 1;
        }
        if (p < 0.15) {
            return 1 - 0.18 * Easing.outCubic(p / 0.15); // crouch before the jump
        }
        if (p > 0.85) {
            return 1 - 0.22 * Math.sin((p - 0.85) / 0.15 * Math.PI); // squash on landing
        }
        return 1 + 0.12 * Easing.arc((p - 0.15) / 0.7); // stretch in the air
    }

    /** The x the motion ends at. */
    double targetX() {
        return toX;
    }

    /** The y the motion ends at. */
    double targetY() {
        return toY;
    }

    /** The time the motion started. */
    double startTime() {
        return start;
    }

    private double ease(double now) {
        return Easing.outCubic(progress(now));
    }
}
