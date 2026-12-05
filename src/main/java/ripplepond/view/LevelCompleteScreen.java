package ripplepond.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ripplepond.model.progress.Rank;

/**
 * The level complete screen (GDD section 5): turns used, health and energy left, XP
 * gained, the new rank if there is one, and Next level. The facts come from
 * {@link LevelSummary}; this class only lays them out and adds the celebration.
 */
final class LevelCompleteScreen {

    private LevelCompleteScreen() {
    }

    /**
     * Builds the screen.
     *
     * @param app     the application, which the buttons call
     * @param summary what to show about the level just won
     * @return the screen's root node
     */
    static Parent create(FxApp app, LevelSummary summary) {
        ImageView frog = Fx.picture("frog", 120);
        // The frog bounces for joy.
        TranslateTransition bounce = new TranslateTransition(Duration.millis(520), frog);
        bounce.setFromY(0);
        bounce.setToY(-26);
        bounce.setAutoReverse(true);
        bounce.setCycleCount(Animation.INDEFINITE);
        bounce.setInterpolator(Interpolator.EASE_OUT);
        RotateTransition wiggle = new RotateTransition(Duration.millis(1040), frog);
        wiggle.setFromAngle(-8);
        wiggle.setToAngle(8);
        wiggle.setAutoReverse(true);
        wiggle.setCycleCount(Animation.INDEFINITE);

        VBox card = new VBox(12);
        card.getStyleClass().add("menu-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setMinWidth(460);
        card.getChildren().addAll(frog, Screens.heading("Level complete!", "win"));

        int delay = 250;
        for (String line : summary.lines()) {
            String[] parts = Screens.splitLine(line);
            if (parts[0].toLowerCase().startsWith("new rank")) {
                continue; // shown as a banner below
            }
            Node row = Screens.statRow(parts[0], parts[1]);
            card.getChildren().add(row);
            Screens.slideIn(row, delay);
            delay += 130;
        }
        summary.newRank().ifPresent(rank -> card.getChildren().add(rankBanner(rank)));

        GameButton next = new GameButton("Next level", "green");
        next.setOnAction(event -> app.playNextLevel());
        // On the last level there is nothing to go on to.
        next.setDisable(!app.hasNextLevel());
        GameButton title = new GameButton("Back to title", "ghost small");
        title.setOnAction(event -> app.showTitle());
        VBox buttons = new VBox(14, next, title);
        buttons.setAlignment(Pos.CENTER);
        VBox.setMargin(buttons, new javafx.geometry.Insets(10, 0, 0, 0));
        card.getChildren().add(buttons);
        Screens.slideIn(buttons, delay + 100);

        StackPane root = Screens.menuRoot(new Backdrop(false, 0.1),
                new StackPane(card, new ConfettiLayer()));
        Screens.popIn(card, 0);
        Fx.loopWhileShown(root, new ParallelTransition(bounce, wiggle));
        return root;
    }

    private static Node rankBanner(Rank rank) {
        ImageView star = Fx.picture("icon_star", 34);
        RotateTransition spin = new RotateTransition(Duration.seconds(3), star);
        spin.setByAngle(360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);
        Label text = new Label("RANK UP!  " + LevelSummary.rankName(rank));
        text.getStyleClass().add("banner-text");
        HBox banner = new HBox(10, star, text);
        banner.getStyleClass().add("banner");
        banner.setAlignment(Pos.CENTER);
        Screens.popIn(banner, 1100);
        Fx.loopWhileShown(banner, spin);
        return banner;
    }
}
