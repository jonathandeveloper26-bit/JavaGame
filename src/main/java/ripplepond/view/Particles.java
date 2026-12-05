package ripplepond.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A small particle system for splashes, sparkles, bubbles, confetti and rings.
 * <p>
 * Particles live in play-area widths (like everything in the game) so the view can draw
 * them at any window size. The system only does the maths: {@link #update} moves the
 * particles, and the view draws what {@link #all} returns. There is no JavaFX in this
 * class, so it can be unit tested without a window.
 * <p>
 * A fixed random seed is used, so the same events always give the same effects.
 */
final class Particles {

    /** What a particle looks like. */
    enum Kind {
        /** A drop of water that arcs up and falls back. */
        DROPLET,
        /** A twinkling star that rises and fades. */
        SPARKLE,
        /** A bubble that drifts up and fades. */
        BUBBLE,
        /** A coloured scrap that tumbles down. */
        CONFETTI,
        /** A ring that grows outward and fades. */
        RING
    }

    /** One particle. Fields are read by the view; only {@link Particles} changes them. */
    static final class Particle {
        final Kind kind;
        double x;
        double y;
        double vx;
        double vy;
        final double gravity;
        final double size;
        final double life;
        final double growth;
        final int colour;
        double age;
        double delay;
        double spin;

        private Particle(Kind kind, double x, double y, double vx, double vy, double gravity,
                double size, double life, double growth, int colour, double delay) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.gravity = gravity;
            this.size = size;
            this.life = life;
            this.growth = growth;
            this.colour = colour;
            this.delay = delay;
        }

        /** Whether the particle has started (its delay is over). */
        boolean isActive() {
            return delay <= 0;
        }

        /** How far through its life the particle is, from 0 to 1. */
        double progress() {
            return Easing.clamp01(age / life);
        }

        /** Opacity from 1 down to 0, fading over the last part of its life. */
        double alpha() {
            double p = progress();
            return p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
        }
    }

    /** Palette for confetti, as 0xRRGGBB. */
    private static final int[] CONFETTI = {0xffd23f, 0xee4266, 0x3bceac, 0x0ead69, 0x5fa8ff, 0xff9f1c};

    private static final int WATER = 0xcdeeff;
    private static final int RED = 0xff6b6b;

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random(7);

    /** The particles to draw now, including ones still waiting for their delay. */
    List<Particle> all() {
        return Collections.unmodifiableList(particles);
    }

    /** Number of particles alive or waiting. */
    int size() {
        return particles.size();
    }

    /** Removes every particle. */
    void clear() {
        particles.clear();
    }

    /**
     * Advances every particle by {@code dt} seconds and removes the ones that finished.
     *
     * @param dt seconds since the last update; negative values are treated as 0
     */
    void update(double dt) {
        double step = Math.max(0, dt);
        for (Particle p : particles) {
            double moving = step;
            if (p.delay > 0) {
                if (p.delay >= step) {
                    p.delay -= step;
                    continue;
                }
                moving = step - p.delay; // only the time left over once it started
                p.delay = 0;
            }
            p.age += moving;
            p.vy += p.gravity * moving;
            p.x += p.vx * moving;
            p.y += p.vy * moving;
            p.spin += moving * 6;
        }
        particles.removeIf(p -> p.age >= p.life);
    }

    /**
     * A splash: a ring on the water and drops flying up and out.
     *
     * @param delay seconds to wait before the splash starts
     * @param scale 1 for a normal splash; larger for a bigger object
     */
    void splash(double x, double y, double scale, double delay) {
        particles.add(new Particle(Kind.RING, x, y, 0, 0, 0, 0.01 * scale, 0.7, 0.10 * scale, WATER, delay));
        int drops = (int) Math.round(8 * Math.max(0.6, scale));
        for (int i = 0; i < drops; i++) {
            double angle = -Math.PI / 2 + (random.nextDouble() - 0.5) * 2.2;
            double speed = (0.10 + random.nextDouble() * 0.12) * scale;
            particles.add(new Particle(Kind.DROPLET, x, y, Math.cos(angle) * speed,
                    Math.sin(angle) * speed, 0.55, 0.006 + random.nextDouble() * 0.005, 0.55,
                    0, WATER, delay));
        }
    }

    /** A burst of twinkling sparkles, for eating food or finding an icon. */
    void sparkles(double x, double y, int count, double delay) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.03 + random.nextDouble() * 0.06;
            particles.add(new Particle(Kind.SPARKLE, x, y, Math.cos(angle) * speed,
                    Math.sin(angle) * speed - 0.03, 0, 0.012 + random.nextDouble() * 0.010,
                    0.7 + random.nextDouble() * 0.3, 0, 0xfff4aa, delay));
        }
    }

    /** Red drops, for when the frog is hurt. */
    void hurt(double x, double y) {
        for (int i = 0; i < 10; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.06 + random.nextDouble() * 0.10;
            particles.add(new Particle(Kind.DROPLET, x, y, Math.cos(angle) * speed,
                    Math.sin(angle) * speed - 0.05, 0.5, 0.006 + random.nextDouble() * 0.004, 0.5,
                    0, RED, 0));
        }
    }

    /** Bubbles rising from a point, for a waking turtle. */
    void bubbles(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(Kind.BUBBLE, x + (random.nextDouble() - 0.5) * 0.02, y,
                    (random.nextDouble() - 0.5) * 0.02, -0.05 - random.nextDouble() * 0.04, 0,
                    0.008 + random.nextDouble() * 0.008, 1.0 + random.nextDouble() * 0.6, 0, 0xffffff,
                    i * 0.08));
        }
    }

    /** A shower of confetti falling from above, for winning. */
    void confetti(double width, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(Kind.CONFETTI, random.nextDouble() * width,
                    -0.05 - random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.08,
                    0.05 + random.nextDouble() * 0.10, 0.02, 0.012 + random.nextDouble() * 0.01,
                    3.0 + random.nextDouble() * 1.5, 0, CONFETTI[random.nextInt(CONFETTI.length)],
                    random.nextDouble() * 0.8));
        }
    }

    /** A single ring, for a ripple pushing something. */
    void ring(double x, double y, double size, double delay) {
        particles.add(new Particle(Kind.RING, x, y, 0, 0, 0, size, 0.6, size * 1.8, WATER, delay));
    }
}
