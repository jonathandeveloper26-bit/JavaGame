package ripplepond.view;

/**
 * What {@link FxInputHandler} needs from the screen to answer the player: a message, a
 * redraw, and a check after each turn.
 * <p>
 * This is Dependency Inversion: the input handler depends on this small interface, not
 * on the whole level screen. {@link FxLevelView} implements it in the game, and tests
 * give the handler a stand-in that only records what it was told, so the handler is
 * tested without opening a window.
 */
interface TurnFeedback {

    /**
     * Shows the player a message.
     *
     * @param text the message; blank messages are ignored
     */
    void say(String text);

    /** Shows the player's latest choices and the level as it is now. */
    void refresh();

    /** Called after a turn is played, to show it and to notice if the level is over. */
    void afterTurn();
}
