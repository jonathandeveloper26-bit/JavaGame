package ripplepond.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ripplepond.model.element.ThrowableKind;

/**
 * The card for one kind of object in the throw bag: its picture, its name and size, and
 * how many are left. A kind with none left is greyed out and cannot be chosen.
 */
final class ThrowCard extends PanelCard {

    /** The card's padding, which the picture and text must leave free. */
    private static final double PADDING = 34;

    private final ThrowableKind kind;
    private final Label count = new Label();

    /**
     * Builds the card.
     *
     * @param kind    the kind of object
     * @param onClick what happens when the player clicks the card
     */
    ThrowCard(ThrowableKind kind, Runnable onClick) {
        super(onClick);
        this.kind = kind;

        ImageView picture = Fx.picture(kind.name().toLowerCase(), 54);
        picture.setFitHeight(40);
        Label name = new Label(displayName(kind));
        name.getStyleClass().add("card-title");
        Label size = new Label(sizeNote(kind));
        size.getStyleClass().add("caption");
        count.getStyleClass().add("card-count");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox content = new HBox(10, picture, new VBox(0, name, size), spacer, count);
        content.setAlignment(Pos.CENTER_LEFT);
        // A button does not stretch its picture, so the content is told to follow the
        // button's width; the spacer then pushes the count to the right-hand edge.
        content.prefWidthProperty().bind(button.widthProperty().subtract(PADDING));
        button.setGraphic(content);
    }

    /** Returns the kind of object this card chooses. */
    ThrowableKind kind() {
        return kind;
    }

    /**
     * Shows how many are left, and whether this kind is the current choice.
     *
     * @param left     how many of this kind are left in the bag
     * @param selected whether this kind is the one about to be thrown
     */
    void show(int left, boolean selected) {
        count.setText(countText(left));
        setAvailable(left > 0);
        setSelected(selected);
    }

    /**
     * Returns a kind's name for players.
     *
     * @param kind the kind of object
     * @return for example "Plank"
     */
    static String displayName(ThrowableKind kind) {
        String lower = kind.name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * Returns a word for a kind's size.
     *
     * @param kind the kind of object
     * @return "small", "medium" or "large"
     */
    static String sizeNote(ThrowableKind kind) {
        return switch (kind) {
            case TWIG -> "small";
            case PLANK -> "medium";
            case LOG -> "large";
        };
    }

    /**
     * Returns the count shown on the card.
     *
     * @param left how many are left
     * @return for example "x3"
     */
    static String countText(int left) {
        return "x" + left;
    }
}
