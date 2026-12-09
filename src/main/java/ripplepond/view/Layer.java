package ripplepond.view;

/**
 * How high something is drawn, so that things overlap the right way round: what is
 * under the water is drawn first and what flies is drawn last. Layers are listed from
 * the bottom up.
 */
enum Layer {

    /** Under the surface: fish and turtles. */
    UNDERWATER,

    /** On the surface: lily pads, thrown objects, reeds and snakes. */
    SURFACE,

    /** Food and throwable icons, bobbing just above the surface. */
    PICKUPS,

    /** The frog, above everything in the water. */
    FROG,

    /** In the air: birds, above the frog. */
    AIR;

    /**
     * Says whether this layer is drawn after the frog.
     *
     * @return {@code true} for layers above the frog
     */
    boolean isAboveFrog() {
        return compareTo(FROG) > 0;
    }
}
