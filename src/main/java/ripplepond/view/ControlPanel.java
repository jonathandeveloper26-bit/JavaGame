package ripplepond.view;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ripplepond.model.element.Frog;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.level.Level;
import ripplepond.model.level.ThrowBag;
import ripplepond.model.progress.Rank;

/**
 * The side panel of the level screen: the throw bag, the move choice, and the End turn
 * and Reset buttons. Every click is passed to the {@link FxInputHandler}; {@link #update}
 * then shows what is left in the bag and which choices are made.
 */
final class ControlPanel {

    private static final double WIDTH = 250;

    private final FxInputHandler input;
    private final List<ThrowCard> throwCards = new ArrayList<>();
    private final List<MoveCard> moveCards = new ArrayList<>();
    private final VBox box = new VBox(10);

    /**
     * Builds the panel.
     *
     * @param input where the player's clicks go
     */
    ControlPanel(FxInputHandler input) {
        this.input = input;
        box.getStyleClass().add("side-panel");
        box.setPrefWidth(WIDTH);
        box.setMinWidth(WIDTH);

        box.getChildren().add(sectionTitle("THROW BAG"));
        for (ThrowableKind kind : ThrowableKind.values()) {
            add(new ThrowCard(kind, () -> input.chooseThrow(kind)));
        }

        Label moveTitle = sectionTitle("MOVE");
        VBox.setMargin(moveTitle, new Insets(10, 0, 0, 0));
        box.getChildren().add(moveTitle);
        add(new MoveCard("Walk", FxInputHandler.WALK, frog -> true, "",
                () -> input.chooseMove(FxInputHandler.WALK)));
        add(new MoveCard("Hop", FxInputHandler.HOP, frog -> true, "",
                () -> input.chooseMove(FxInputHandler.HOP)));
        add(new MoveCard("Swim", FxInputHandler.SWIM, frog -> frog.getRank().canSwim(),
                swimLockedNote(), () -> input.chooseMove(FxInputHandler.SWIM)));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        GameButton endTurn = wideButton("End turn", "", input::endTurn);
        GameButton reset = wideButton("Reset", "ghost small", input::reset);
        VBox.setMargin(endTurn, new Insets(0, 0, 4, 0));
        box.getChildren().addAll(spacer, endTurn, reset);
    }

    /** Returns the panel, to place on the screen. */
    Node node() {
        return box;
    }

    /**
     * Shows the bag's counts, the move captions, and the choices made so far.
     *
     * @param level the level being played
     */
    void update(Level level) {
        ThrowBag bag = level.getBag();
        for (ThrowCard card : throwCards) {
            boolean chosen = input.choosingThrow() && input.pending().throwKind() == card.kind();
            card.show(bag.count(card.kind()), chosen);
        }
        Frog frog = level.getPond().getFrog();
        for (MoveCard card : moveCards) {
            card.show(frog, input.choosingMove() && input.moveMode() == card.mode());
        }
    }

    /**
     * Returns the swim card's caption while swimming is locked, naming the first rank
     * that can swim.
     *
     * @return for example "Unlocks at rank 3"
     */
    static String swimLockedNote() {
        for (Rank rank : Rank.values()) {
            if (rank.canSwim()) {
                return "Unlocks at rank " + (rank.ordinal() + 1);
            }
        }
        return "Locked";
    }

    private void add(ThrowCard card) {
        throwCards.add(card);
        box.getChildren().add(card.node());
    }

    private void add(MoveCard card) {
        moveCards.add(card);
        box.getChildren().add(card.node());
    }

    private static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private static GameButton wideButton(String text, String variant, Runnable action) {
        GameButton button = new GameButton(text, variant);
        button.setMinWidth(0);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }
}
