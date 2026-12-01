/**
 * Everything that sits in the pond: the frog, the floating objects it rides on, the
 * things that can be thrown, and the solid features that block or shape the water.
 * <p>
 * {@link ripplepond.model.element.Element} is the interface every element implements.
 * It gives each element a position, a size and a radius, and a {@code reactTo} method
 * that the turn engine calls when ripples reach it. {@link ripplepond.model.element.AbstractElement}
 * provides the shared parts, including the template method that checks whether a ripple
 * passes the element before calling {@code onRipple}. The concrete elements are
 * {@link ripplepond.model.element.Frog}, {@link ripplepond.model.element.FloatingObject},
 * {@link ripplepond.model.element.ThrownObject}, {@link ripplepond.model.element.LilyPad},
 * {@link ripplepond.model.element.Turtle} and {@link ripplepond.model.element.Reed}.
 * <p>
 * Subpackages hold the predators ({@code predator}) and the pickups ({@code pickup}).
 */
package ripplepond.model.element;