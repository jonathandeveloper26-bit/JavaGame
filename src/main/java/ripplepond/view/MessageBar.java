package ripplepond.view;

import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The message bar under the river: the newest message in full, the one before it dimmed.
 * A new message fades in.
 * <p>
 * Which messages are shown is decided by a {@link MessageLog}; this class only shows them.
 */
final class MessageBar {

    private final MessageLog log = new MessageLog();
    private final Label newest = new Label();
    private final Label previous = new Label();
    private final VBox box = new VBox(2, newest, previous);

    /** Builds an empty message bar. */
    MessageBar() {
        newest.getStyleClass().add("toast-text");
        previous.getStyleClass().add("toast-text-dim");
        box.getStyleClass().add("toast");
        box.setMinHeight(62);
    }

    /** Returns the bar, to place on the screen. */
    Node node() {
        return box;
    }

    /**
     * Shows a new message, moving the last one to the dimmed line.
     *
     * @param text the message; {@code null} or blank messages are ignored
     */
    void say(String text) {
        if (!log.add(text)) {
            return;
        }
        show();
        FadeTransition fade = new FadeTransition(Duration.millis(260), newest);
        fade.setFromValue(0.2);
        fade.setToValue(1);
        fade.play();
    }

    /** Empties the bar, so that a new level does not show the last level's messages. */
    void clear() {
        log.clear();
        show();
    }

    private void show() {
        newest.setText(log.newest());
        previous.setText(log.previous());
    }
}
