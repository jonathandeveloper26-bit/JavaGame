package ripplepond.view;

import java.util.function.Predicate;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ripplepond.model.Balance;
import ripplepond.model.element.Frog;
import ripplepond.model.movement.MoveMode;

/**
 * The card for one way of moving (walk, hop or swim): its name, and under it what it
 * costs and how far it reaches for the frog's rank. A way of moving the frog has not
 * unlocked yet is greyed out and says when it unlocks.
 */
final class MoveCard extends PanelCard {

    private final MoveMode mode;
    private final Predicate<Frog> unlocked;
    private final String lockedNote;
    private final Label caption = new Label();

    /**
     * Builds the card.
     *
     * @param name       the name shown on the card, such as "Hop"
     * @param mode       the way of moving this card chooses
     * @param unlocked   says whether a frog can use this way of moving yet
     * @param lockedNote the caption shown while it is locked
     * @param onClick    what happens when the player clicks the card
     */
    MoveCard(String name, MoveMode mode, Predicate<Frog> unlocked, String lockedNote,
            Runnable onClick) {
        super(onClick);
        this.mode = mode;
        this.unlocked = unlocked;
        this.lockedNote = lockedNote;

        Label title = new Label(name);
        title.getStyleClass().add("card-title");
        caption.getStyleClass().add("caption");
        button.setGraphic(new VBox(0, title, caption));
    }

    /** Returns the way of moving this card chooses. */
    MoveMode mode() {
        return mode;
    }

    /**
     * Shows the card for the frog: its caption, whether it can be chosen, and whether it
     * is the current choice.
     *
     * @param frog     the frog being played
     * @param selected whether this way of moving is the current choice
     */
    void show(Frog frog, boolean selected) {
        boolean open = unlocked.test(frog);
        setSelected(selected);
        setAvailable(open);
        caption.setText(open ? caption(mode, frog) : lockedNote);
    }

    /**
     * Returns the caption of an unlocked card: the energy it costs and how far it reaches.
     *
     * @param mode the way of moving
     * @param frog the frog, whose rank sets the reach
     * @return for example "2 energy per 0.10  -  up to 0.12"
     */
    static String caption(MoveMode mode, Frog frog) {
        return String.format("%.0f energy per %.2f  -  up to %.2f",
                mode.energyPerUnit(), Balance.MOVE_UNIT, mode.maxDistance(frog));
    }
}
