/**
 * The controller: the single entry point the view uses to play the game.
 * <p>
 * {@link ripplepond.controller.GameController} starts levels, passes the player's
 * {@link ripplepond.model.level.TurnAction} to the current level, and completes a level
 * when it is won, awarding XP through the {@link ripplepond.model.progress.GameSession}.
 * It also restarts a level with {@code reset} and moves on with {@code nextLevel}. The
 * view holds no game rules: it reads the state from the controller and hears what
 * happens through {@link ripplepond.model.event.PondListener}s.
 */
package ripplepond.controller;