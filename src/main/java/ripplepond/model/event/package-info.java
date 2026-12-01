/**
 * Events published by the pond as the game runs.
 * <p>
 * The pond describes what happens during each turn (an object being thrown, a frog
 * being hurt, a level being won or lost) by creating a {@link ripplepond.model.event.GameEvent}.
 * Each event has an {@link ripplepond.model.event.EventType} saying what happened, the
 * {@link ripplepond.model.element.Element} it happened to, and an amount.
 * <p>
 * Interested parties implement {@link ripplepond.model.event.PondListener} and receive
 * every event the pond publishes, which lets the user interface react without the model
 * needing to know about it.
 */
package ripplepond.model.event;