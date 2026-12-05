package ripplepond.view;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The How to Play screen: the rules text from {@code how-to-play.txt} on a card. */
final class HowToPlayScreen {

    private HowToPlayScreen() {
    }

    /**
     * Builds the screen.
     *
     * @param app the application, which the Back button calls
     * @return the screen's root node
     */
    static Parent create(FxApp app) {
        Label text = new Label(HowToPlayText.load());
        // Monospaced, so the numbered steps of a turn line up.
        text.getStyleClass().add("mono-text");
        text.setWrapText(true);
        text.setMaxWidth(760);

        HBox friends = new HBox(18, Fx.picture("frog", 64), Fx.picture("lilypad", 64),
                Fx.picture("fly", 54), Fx.picture("log", 76));
        friends.setAlignment(Pos.CENTER);

        GameButton back = new GameButton("Back to title", "green");
        back.setOnAction(event -> app.showTitle());

        VBox card = new VBox(16, Screens.heading("How to Play", ""), friends, text, back);
        card.getStyleClass().add("menu-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);

        StackPane root = Screens.menuRoot(new Backdrop(false, 0.2), card);
        Screens.popIn(card, 0);
        return root;
    }
}
