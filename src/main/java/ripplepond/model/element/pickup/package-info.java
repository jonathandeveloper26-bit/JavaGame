/**
 * Pickups: things the frog can collect from the pond, such as food and throwable icons.
 * <p>
 * {@link ripplepond.model.element.pickup.Pickup} is the abstract base. Its
 * {@code collect(frog, level)} method is the fixed part of collecting something: the
 * subclass supplies what happens to the frog, the pickup is removed from the level, and
 * an event is published. {@link ripplepond.model.element.pickup.ThrowableIcon} adds its
 * kind to the frog's throw bag when collected. The food classes, {@code Food} and its
 * subclasses {@code Fly}, {@code Minnow} and {@code Breadcrumb}, restore health or
 * energy by an amount set in {@link ripplepond.model.Balance}.
 * <p>
 * Pickups never block anything: an element is only solid if it overrides
 * {@code isSolid}, and pickups do not.
 */
package ripplepond.model.element.pickup;