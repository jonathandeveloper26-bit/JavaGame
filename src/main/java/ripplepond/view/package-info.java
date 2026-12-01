/**
 * The JavaFX view: the windows, screens and input the player sees and uses.
 * <p>
 * {@link ripplepond.view.FxApp} owns the window and switches between the title,
 * level, level complete and game over screens. {@link ripplepond.view.FxLevelView}
 * draws the river and its elements, and shows the side panel and event messages.
 * {@link ripplepond.view.FxInputHandler} turns the player's clicks into a
 * {@link ripplepond.model.level.TurnAction} and passes it to the
 * {@link ripplepond.controller.GameController}. {@link ripplepond.view.Launcher} holds
 * the {@code main} method that starts the application.
 * <p>
 * The view holds no game rules. It reads the state from the controller and the model,
 * and it never changes the pond directly.
 */
package ripplepond.view;