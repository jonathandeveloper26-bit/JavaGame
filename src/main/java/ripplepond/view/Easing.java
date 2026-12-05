package ripplepond.view;

/**
 * Small easing and wobble functions that make movement feel alive. Every method takes a
 * progress {@code t} from 0 to 1 and returns a value that is 0 at the start and 1 at the
 * end (the wobble helpers are the exception, see their notes).
 * <p>
 * This class has no JavaFX in it, so the maths can be unit tested without a window.
 */
final class Easing {

    private Easing() {
    }

    /** Keeps {@code value} between 0 and 1. */
    static double clamp01(double value) {
        return Math.max(0, Math.min(1, value));
    }

    /** Linear blend from {@code a} to {@code b}. */
    static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** Starts fast and slows down smoothly. Good for things gliding to a stop. */
    static double outCubic(double t) {
        double u = 1 - clamp01(t);
        return 1 - u * u * u;
    }

    /** Slow start, slow end. Good for looping idle motion and fades. */
    static double inOutSine(double t) {
        return -(Math.cos(Math.PI * clamp01(t)) - 1) / 2;
    }

    /** Overshoots the end a little and settles back: a cheerful "pop" for pop-ups. */
    static double outBack(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        double u = clamp01(t) - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    /** Bounces at the end like a dropped ball. */
    static double outBounce(double t) {
        double x = clamp01(t);
        double n1 = 7.5625;
        double d1 = 2.75;
        if (x < 1 / d1) {
            return n1 * x * x;
        } else if (x < 2 / d1) {
            x -= 1.5 / d1;
            return n1 * x * x + 0.75;
        } else if (x < 2.5 / d1) {
            x -= 2.25 / d1;
            return n1 * x * x + 0.9375;
        }
        x -= 2.625 / d1;
        return n1 * x * x + 0.984375;
    }

    /**
     * A parabola that is 0 at both ends and 1 in the middle: the height of a hop.
     */
    static double arc(double t) {
        double x = clamp01(t);
        return 4 * x * (1 - x);
    }

    /**
     * A smooth wobble that swings between {@code -amplitude} and {@code +amplitude}.
     *
     * @param seconds   the animation clock
     * @param speed     swings per second (1 = one full swing a second)
     * @param phase     offset in radians, so objects do not all move in step
     * @param amplitude the largest value returned
     */
    static double wobble(double seconds, double speed, double phase, double amplitude) {
        return Math.sin(seconds * speed * 2 * Math.PI + phase) * amplitude;
    }
}
