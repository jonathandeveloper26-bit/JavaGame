/**
 * The game model: the rules of Ripple Pond, with no JavaFX code.
 * <p>
 * The model holds the pond and its elements, the ripples that spread through it, the
 * turn engine that advances a level one turn at a time, the frog's progress through the
 * ranks, and the events the model publishes for the view to show. The view and the
 * controller depend on the model, never the other way round.
 * <p>
 * Subpackages: {@code geometry} (vectors), {@code event} (events and listeners),
 * {@code level} (levels, the pond, turns and end rules), {@code ripple} (ripples and how
 * they spread), {@code element} (everything that sits in the pond), {@code movement}
 * (walking, hopping and swimming), {@code progress} (ranks, experience and sessions) and
 * {@code io} (loading levels from files).
 * <p>
 * Tunable numbers such as distances, damage, energy and experience are kept in
 * {@link ripplepond.model.Balance}, not written inline.
 */
package ripplepond.model;