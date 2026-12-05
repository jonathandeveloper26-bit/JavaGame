package ripplepond.view;

import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.level.ThrowBag;

/**
 * Builds and updates the throw bag buttons of the level screen: one card per kind of
 * object, with its picture, its name and how many are left. A kind with none left is
 * greyed out and cannot be chosen.
 */
final class ThrowBagView {

    private static final String COUNT_KEY = "bag-count";

    private ThrowBagView() {
    }

    /**
     * Builds the card for one kind of throwable object.
     *
     * @param kind the kind of object
     * @return a button showing its picture, name and count
     */
    static Button card(ThrowableKind kind) {
        ImageView picture = Fx.picture(kind.name().toLowerCase(), 54);
        picture.setFitHeight(40);

        Label name = new Label(name(kind));
        name.getStyleClass().add("card-title");
        Label size = new Label(sizeNote(kind));
        size.getStyleClass().add("caption");
        VBox text = new VBox(0, name, size);

        Label count = new Label("0");
        count.getStyleClass().add("card-count");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox content = new HBox(10, picture, text, spacer, count);
        content.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(content);
        // A button does not stretch its picture, so the card is told to follow the button's
        // width; the spacer then pushes the count to the right-hand edge.
        content.prefWidthProperty().bind(button.widthProperty().subtract(34));
        button.getStyleClass().add("card-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.getProperties().put(COUNT_KEY, count);
        return button;
    }

    /**
     * Refreshes every card from the bag.
     *
     * @param bag     the bag of the level being played
     * @param buttons the cards, by kind
     */
    static void update(ThrowBag bag, Map<ThrowableKind, Button> buttons) {
        for (Map.Entry<ThrowableKind, Button> entry : buttons.entrySet()) {
            ThrowableKind kind = entry.getKey();
            Button button = entry.getValue();
            int count = bag.count(kind);
            if (button.getProperties().get(COUNT_KEY) instanceof Label label) {
                label.setText("x" + count);
            } else {
                button.setText(name(kind) + " x" + count);
            }
            button.setDisable(count == 0);
        }
    }

    private static String name(ThrowableKind kind) {
        String lower = kind.name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static String sizeNote(ThrowableKind kind) {
        return switch (kind) {
            case TWIG -> "small";
            case PLANK -> "medium";
            case LOG -> "large";
        };
    }
}
