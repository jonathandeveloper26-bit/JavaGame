package ripplepond.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Big words that pop up over the river for two seconds, such as "Level 2" or
 * "RANK UP!": they grow in with a little overshoot, hold, drift up, then fade out.
 * <p>
 * The timing is worked out by {@link #isShowing}, {@link #pop} and {@link #fade}, which
 * need no JavaFX and are unit tested; {@link #draw} only uses their results.
 */
final class Banner {

    /** How long the words take to grow to full size. */
    static final double POP_SECONDS = 0.4;

    /** How long the words stay fully visible. */
    static final double HOLD_SECONDS = 1.5;

    /** How long the words take to fade out after holding. */
    static final double FADE_SECONDS = 0.5;

    /** How long the banner shows in all. */
    static final double TOTAL_SECONDS = HOLD_SECONDS + FADE_SECONDS;

    private String text;
    private double shownAt;

    /**
     * Shows new words, replacing any still showing.
     *
     * @param text the words
     * @param now  the animation clock, in seconds
     */
    void show(String text, double now) {
        this.text = text;
        this.shownAt = now;
    }

    /**
     * Says whether the banner is on screen.
     *
     * @param now the animation clock, in seconds
     * @return {@code true} during the {@link #TOTAL_SECONDS} after {@link #show}
     */
    boolean isShowing(double now) {
        double age = now - shownAt;
        return text != null && age >= 0 && age <= TOTAL_SECONDS;
    }

    /**
     * Returns the words' size compared with full size.
     *
     * @param age seconds since the banner was shown
     * @return 0 at first, a little over 1 during the overshoot, then 1
     */
    static double pop(double age) {
        return Easing.outBack(age / POP_SECONDS);
    }

    /**
     * Returns how visible the words are.
     *
     * @param age seconds since the banner was shown
     * @return 1 while holding, then down to 0 at {@link #TOTAL_SECONDS}
     */
    static double fade(double age) {
        return age < HOLD_SECONDS ? 1 : 1 - (age - HOLD_SECONDS) / FADE_SECONDS;
    }

    /**
     * Draws the words over the river, if they are showing.
     *
     * @param g      where the river is drawn
     * @param x      the left edge of the river, in pixels
     * @param y      the top edge of the river, in pixels
     * @param width  the river's width, in pixels
     * @param height the river's height, in pixels
     * @param now    the animation clock, in seconds
     */
    void draw(GraphicsContext g, double x, double y, double width, double height, double now) {
        if (!isShowing(now)) {
            return;
        }
        double age = now - shownAt;
        double fontSize = width * 0.06 * pop(age);
        if (fontSize < 4) {
            return;
        }
        double fade = fade(age);
        double cx = x + width / 2;
        double cy = y + height * 0.36 - age * 6;
        g.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, fontSize));
        g.setTextAlign(TextAlignment.CENTER);
        g.setLineWidth(Math.max(4, fontSize * 0.14));
        g.setStroke(Color.rgb(16, 34, 46, 0.9 * fade));
        g.strokeText(text, cx, cy);
        g.setFill(Color.rgb(255, 226, 90, fade));
        g.fillText(text, cx, cy);
    }
}
