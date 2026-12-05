package ripplepond.view;

import javafx.animation.ScaleTransition;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/**
 * A chunky game button that grows when the mouse is over it and squashes when it is
 * pressed. The colours come from the style class given at construction (see
 * {@code theme.css}): {@code green}, {@code blue}, {@code purple}, {@code red},
 * {@code ghost} or none for the default yellow.
 */
final class GameButton extends Button {

    private static final double HOVER = 1.06;
    private static final double PRESSED = 0.95;

    private final ScaleTransition scale = new ScaleTransition(Duration.millis(110), this);

    /**
     * Creates a button.
     *
     * @param text    what it says
     * @param variant extra style classes, such as {@code "green"} or {@code "ghost small"}
     */
    GameButton(String text, String variant) {
        super(text);
        getStyleClass().add("game-button");
        for (String style : variant.split("\\s+")) {
            if (!style.isBlank()) {
                getStyleClass().add(style);
            }
        }
        addEventHandler(MouseEvent.MOUSE_ENTERED, e -> grow(HOVER));
        addEventHandler(MouseEvent.MOUSE_EXITED, e -> grow(1.0));
        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> grow(PRESSED));
        addEventHandler(MouseEvent.MOUSE_RELEASED, e -> grow(isHover() ? HOVER : 1.0));
    }

    private void grow(double target) {
        if (isDisabled()) {
            return;
        }
        scale.stop();
        scale.setToX(target);
        scale.setToY(target);
        scale.playFromStart();
    }
}
