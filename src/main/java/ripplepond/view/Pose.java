package ripplepond.view;

/**
 * How an element's picture is placed in one frame of the animation, compared with
 * where the element really is: a small shift, a turn and a stretch. Bobbing, wobbling,
 * flapping and facing the frog are all poses.
 * <p>
 * Only numbers, no JavaFX, so poses can be unit tested.
 *
 * @param dx       shift to the right, in pixels
 * @param dy       shift down, in pixels
 * @param rotation turn, in degrees clockwise
 * @param stretch  width compared with the normal width: 1 is normal, under 1 is thinner
 */
record Pose(double dx, double dy, double rotation, double stretch) {

    /** Exactly where the element is, not turned or stretched. */
    static final Pose STILL = new Pose(0, 0, 0, 1);
}
