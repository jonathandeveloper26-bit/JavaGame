package ripplepond.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

/**
 * Small JavaFX helpers shared by the screens: a springy interpolator, a way to stop
 * animations when a screen is no longer shown, and picture views.
 */
final class Fx {

    /** Overshoots and settles, like a pop-up springing into place. */
    static final Interpolator BACK = new Interpolator() {
        @Override
        protected double curve(double t) {
            return Easing.outBack(t);
        }
    };

    /** Bounces at the end like a dropped ball. */
    static final Interpolator BOUNCE = new Interpolator() {
        @Override
        protected double curve(double t) {
            return Easing.outBounce(t);
        }
    };

    private Fx() {
    }

    /**
     * Runs {@code stop} when the node leaves the window and {@code start} when it enters
     * it, so looping animations never keep running behind a screen nobody can see.
     *
     * @param node  a node of the screen
     * @param start called each time the node is put into a window
     * @param stop  called each time the node is taken out of its window
     */
    static void whileShown(Node node, Runnable start, Runnable stop) {
        node.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                stop.run();
            } else {
                start.run();
            }
        });
        if (node.getScene() != null) {
            start.run();
        }
    }

    /** Plays an animation now and stops it when {@code owner} leaves the window. */
    static void loopWhileShown(Node owner, Animation animation) {
        whileShown(owner, animation::play, animation::stop);
    }

    /**
     * Makes a picture view of a sprite.
     *
     * @param name  the sprite name, see {@link Sprites}
     * @param width the width to show it at; the height follows
     * @return the view; empty (no picture) if the sprite is missing
     */
    static ImageView picture(String name, double width) {
        ImageView view = new ImageView(Sprites.get(name));
        view.setFitWidth(width);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    /** Builds a colour from 0xRRGGBB and an opacity. */
    static Color rgb(int rgb, double alpha) {
        return Color.rgb((rgb >> 16) & 0xff, (rgb >> 8) & 0xff, rgb & 0xff, alpha);
    }
}
