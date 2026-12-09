package ripplepond.view;

import javafx.scene.Node;
import javafx.scene.control.Button;

/**
 * A clickable card in the level screen's side panel. The throw bag ({@link ThrowCard}) and
 * the move choice ({@link MoveCard}) both use these cards: each card is a button that can
 * be highlighted as the current choice, and greyed out when it cannot be chosen.
 * <p>
 * The subclasses decide what the card shows.
 */
abstract class PanelCard {

    /** The card itself. Subclasses set its picture and text. */
    protected final Button button = new Button();

    /**
     * Builds an empty card.
     *
     * @param onClick what happens when the player clicks the card
     */
    protected PanelCard(Runnable onClick) {
        button.getStyleClass().add("card-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> onClick.run());
    }

    /** Returns the card, to place on the screen. */
    final Node node() {
        return button;
    }

    /**
     * Highlights the card as the current choice, or takes the highlight away.
     *
     * @param selected whether this card is the current choice
     */
    protected final void setSelected(boolean selected) {
        button.getStyleClass().remove("selected");
        if (selected) {
            button.getStyleClass().add("selected");
        }
    }

    /**
     * Greys the card out, or makes it clickable again.
     *
     * @param available whether the player can choose this card
     */
    protected final void setAvailable(boolean available) {
        button.setDisable(!available);
    }
}
