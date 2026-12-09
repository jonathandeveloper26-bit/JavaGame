package ripplepond.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * What the player sees when the frog is hurt: the river shakes for a moment, and a red
 * flash covers the frog and the whole river, then fades.
 * <p>
 * The timing is worked out by {@link #shakeStrength} and {@link #flash}, which need no
 * JavaFX and are unit tested; the draw methods only use their results.
 */
final class HurtFlash {

    /** How long the river shakes. */
    static final double SHAKE_SECONDS = 0.35;

    /** How far the river shakes at first, in pixels. */
    static final double SHAKE_PIXELS = 7;

    /** How long the red flash takes to fade. */
    static final double FLASH_SECONDS = 0.45;

    /** Before the first hit, the hit is "infinitely long ago", so nothing shows. */
    private double hitAt = Double.NEGATIVE_INFINITY;

    /**
     * Starts the shake and the flash.
     *
     * @param now the animation clock, in seconds
     */
    void hit(double now) {
        hitAt = now;
    }

    /** Stops the shake and the flash at once, for example when a new level starts. */
    void reset() {
        hitAt = Double.NEGATIVE_INFINITY;
    }

    /**
     * Returns how far the river shakes now.
     *
     * @param now the animation clock, in seconds
     * @return from {@link #SHAKE_PIXELS} just after a hit down to 0
     */
    double shakeStrength(double now) {
        double age = now - hitAt;
        return age < SHAKE_SECONDS ? (1 - age / SHAKE_SECONDS) * SHAKE_PIXELS : 0;
    }

    /**
     * Returns how strong the red flash is now.
     *
     * @param now the animation clock, in seconds
     * @return from 1 just after a hit down to 0
     */
    double flash(double now) {
        double age = now - hitAt;
        return age < FLASH_SECONDS ? 1 - age / FLASH_SECONDS : 0;
    }

    /**
     * Shakes everything drawn after this call.
     *
     * @param g   where the river is drawn
     * @param now the animation clock, in seconds
     */
    void shake(GraphicsContext g, double now) {
        double strength = shakeStrength(now);
        if (strength > 0) {
            g.translate(Math.sin(now * 90) * strength, Math.cos(now * 77) * strength * 0.6);
        }
    }

    /**
     * Draws the red flash over the frog.
     *
     * @param g    where the river is drawn
     * @param x    the centre of the frog, in pixels
     * @param y    the centre of the frog, in pixels
     * @param size the frog's drawn size, in pixels
     * @param now  the animation clock, in seconds
     */
    void drawOnFrog(GraphicsContext g, double x, double y, double size, double now) {
        double flash = flash(now);
        if (flash > 0) {
            g.setFill(Color.rgb(255, 60, 60, 0.55 * flash));
            g.fillOval(x - size * 0.4, y - size * 0.4, size * 0.8, size * 0.8);
        }
    }

    /**
     * Draws the red flash over the whole river.
     *
     * @param g      where the river is drawn
     * @param x      the left edge of the river, in pixels
     * @param y      the top edge of the river, in pixels
     * @param width  the river's width, in pixels
     * @param height the river's height, in pixels
     * @param now    the animation clock, in seconds
     */
    void drawOnRiver(GraphicsContext g, double x, double y, double width, double height, double now) {
        double flash = flash(now);
        if (flash > 0) {
            g.setFill(Color.rgb(220, 30, 30, 0.30 * flash));
            g.fillRect(x, y, width, height);
        }
    }
}
