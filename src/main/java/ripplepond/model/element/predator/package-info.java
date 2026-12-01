/**
 * Predators: the creatures that hunt the frog in the pond.
 * <p>
 * {@link ripplepond.model.element.predator.Predator} is the abstract base, with
 * {@code getDamage} and {@code canEnter} answered differently by each kind:
 * {@link ripplepond.model.element.predator.Snake}, {@link ripplepond.model.element.predator.Bird}
 * and {@link ripplepond.model.element.predator.Fish}. Each predator moves towards the frog
 * through a {@link ripplepond.model.element.predator.ChaseStrategy}, implemented by
 * {@link ripplepond.model.element.predator.StraightLineChase}, staying in the areas it
 * is allowed to enter. Predators move only on even turns, but they can attack on any turn
 * when the frog is in reach.
 * <p>
 * The turn engine calls these predators from its predator step, and the
 * {@code ElementFactory} creates them from their names in level files.
 */
package ripplepond.model.element.predator;