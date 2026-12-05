package ripplepond.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The game over screen (GDD section 5): why the level was lost, Retry and Back to title.
 * The facts come from {@link LossSummary}; this class only lays them out.
 */
final class GameOverScreen {

    private GameOverScreen() {
    }

    /**
     * Builds the screen.
     *
     * @param app     the application, which the buttons call
     * @param summary why the level was lost
     * @return the screen's root node
     */
    static Parent create(FxApp app, LossSummary summary) {
        ImageView frog = Fx.picture("frog", 110);
        // A tired, washed-out frog that droops slowly.
        frog.setEffect(new ColorAdjust(0, -0.55, -0.15, 0));
        RotateTransition droop = new RotateTransition(Duration.seconds(2.4), frog);
        droop.setFromAngle(6);
        droop.setToAngle(16);
        droop.setAutoReverse(true);
        droop.setCycleCount(Animation.INDEFINITE);
        droop.setInterpolator(Interpolator.EASE_BOTH);

        VBox card = new VBox(12);
        card.getStyleClass().add("menu-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setMinWidth(440);
        card.getChildren().addAll(frog, Screens.heading("Game over", "lose"));

        boolean first = true;
        for (String line : summary.lines()) {
            if (first) {
                // The first line says why the level was lost.
                Label reason = new Label(line);
                reason.getStyleClass().add("subheading");
                reason.setWrapText(true);
                card.getChildren().add(reason);
                first = false;
                continue;
            }
            String[] parts = Screens.splitLine(line);
            Node row = Screens.statRow(parts[0], parts[1]);
            card.getChildren().add(row);
        }

        GameButton retry = new GameButton("Retry", "");
        retry.setOnAction(event -> app.retryLevel());
        GameButton title = new GameButton("Back to title", "ghost small");
        title.setOnAction(event -> app.showTitle());
        VBox buttons = new VBox(14, retry, title);
        buttons.setAlignment(Pos.CENTER);
        VBox.setMargin(buttons, new javafx.geometry.Insets(10, 0, 0, 0));
        card.getChildren().add(buttons);

        StackPane root = Screens.menuRoot(new Backdrop(false, 0.45), card);
        Screens.popIn(card, 0);
        shake(card);
        Fx.loopWhileShown(root, droop);
        return root;
    }

    /** A short sideways shake as the card appears, like a bad bump. */
    private static void shake(Node card) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(70), card);
        shake.setFromX(-10);
        shake.setToX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setOnFinished(event -> card.setTranslateX(0));
        shake.setDelay(Duration.millis(120));
        shake.play();
    }
}
