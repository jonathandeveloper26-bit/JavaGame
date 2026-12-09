package ripplepond.view;

import javafx.scene.canvas.GraphicsContext;

/**
 * How one kind of element looks in the river: which picture it uses, on which layer, how
 * much bigger than its real size it is drawn, how it moves on the spot, and what is drawn
 * under it (a shadow, a glow).
 * <p>
 * {@link Looks} gives each element its look, so the river is drawn without asking what
 * class an element is. Everything except {@link #drawUnder} is plain numbers and is unit
 * tested.
 */
abstract class ElementLook {

    /**
     * What a look needs to know to place its picture in one frame.
     *
     * @param time    the animation clock, in seconds
     * @param phase   a number from 0 to 6.28 that is different for each element, so that
     *                two lily pads do not bob in step
     * @param size    the element's real size, in pixels
     * @param drop    how far a new element still has to fall into place: 1 when it
     *                appears, 0 once it has landed
     * @param heading the direction from the element to the frog, in degrees clockwise
     *                from up
     */
    record Moment(double time, double phase, double size, double drop, double heading) {
    }

    private final String sprite;
    private final Layer layer;
    private final double scale;

    /**
     * Makes a look.
     *
     * @param sprite the picture's name, as listed in {@link SpriteCatalog}
     * @param layer  the layer it is drawn on
     * @param scale  how much bigger than the element's real size the picture is drawn
     */
    protected ElementLook(String sprite, Layer layer, double scale) {
        this.sprite = sprite;
        this.layer = layer;
        this.scale = scale;
    }

    /**
     * Returns the picture's name.
     *
     * @return the name, as listed in {@link SpriteCatalog}
     */
    final String sprite() {
        return sprite;
    }

    /**
     * Returns the layer the element is drawn on.
     *
     * @return the layer
     */
    final Layer layer() {
        return layer;
    }

    /**
     * Returns how much bigger than its real size the element is drawn. Small things such
     * as a fly are drawn bigger so that they can be seen.
     *
     * @return 1 for the real size, more for bigger
     */
    final double scale() {
        return scale;
    }

    /**
     * Says whether the element is dangerous. If its picture is missing, it is drawn as a
     * red dot instead of a brown one.
     *
     * @return {@code true} for predators
     */
    boolean isDangerous() {
        return false;
    }

    /**
     * Works out how the picture is placed in this frame.
     *
     * @param m the moment
     * @return the pose; {@link Pose#STILL} unless the look moves on the spot
     */
    Pose pose(Moment m) {
        return Pose.STILL;
    }

    /**
     * Draws what goes under the picture, such as a shadow. Nothing by default.
     *
     * @param g where the river is drawn
     * @param x the element's centre, in pixels
     * @param y the element's centre, in pixels
     * @param m the moment
     */
    void drawUnder(GraphicsContext g, double x, double y, Moment m) {
    }
}
