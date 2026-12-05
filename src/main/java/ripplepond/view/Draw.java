package ripplepond.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** Small canvas drawing helpers shared by the animated screens. */
final class Draw {

    private Draw() {
    }

    /**
     * Draws a picture centred on a point, turned and see-through if wanted. The canvas
     * state (turn, opacity) is put back afterwards.
     *
     * @param image   the picture; if {@code null} nothing is drawn
     * @param cx      the centre x in pixels
     * @param cy      the centre y in pixels
     * @param width   the drawn width in pixels
     * @param height  the drawn height in pixels
     * @param degrees how far to turn it clockwise around its centre; 0 keeps it upright
     * @param alpha   1 for solid, 0 for invisible
     */
    static void sprite(GraphicsContext g, Image image, double cx, double cy, double width,
            double height, double degrees, double alpha) {
        if (image == null || alpha <= 0) {
            return;
        }
        g.save();
        g.setGlobalAlpha(Math.min(1, alpha) * g.getGlobalAlpha());
        g.translate(cx, cy);
        g.rotate(degrees);
        g.drawImage(image, -width / 2, -height / 2, width, height);
        g.restore();
    }

    /** Draws a soft dark oval, used as the shadow under floating things. */
    static void shadow(GraphicsContext g, double cx, double cy, double width, double height,
            double alpha) {
        g.setFill(Color.rgb(0, 20, 35, Math.max(0, Math.min(1, alpha))));
        g.fillOval(cx - width / 2, cy - height / 2, width, height);
    }

    /**
     * The angle, in degrees clockwise from "up", that points from one position to another.
     * The sprites all face up, so this turns a sprite towards a target.
     */
    static double headingDegrees(double fromX, double fromY, double toX, double toY) {
        return Math.toDegrees(Math.atan2(toX - fromX, -(toY - fromY)));
    }

    /** Moves an angle part of the way towards another by the shortest turn. */
    static double turnTowards(double current, double target, double fraction) {
        double diff = ((target - current + 540) % 360) - 180;
        return current + diff * Math.max(0, Math.min(1, fraction));
    }
}
