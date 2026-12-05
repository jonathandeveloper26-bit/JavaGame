package ripplepond.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The title screen (GDD section 5): the animated pond, the logo, and the buttons Play,
 * How to Play, Sprite Gallery and Quit. Everything animates in when the screen opens.
 */
final class TitleScreen {

    private TitleScreen() {
    }

    /**
     * Builds the screen.
     *
     * @param app the application, which each button calls
     * @return the screen's root node
     */
    static Parent create(FxApp app) {
        Backdrop backdrop = new Backdrop(true, 0);

        ImageView logo = Fx.picture("logo", 540);
        Label tagline = new Label("Throw. Ripple. Hop across.");
        tagline.getStyleClass().add("subheading");

        GameButton play = new GameButton("Play", "green wide");
        play.setOnAction(event -> app.startGame());
        GameButton how = new GameButton("How to Play", "blue wide");
        how.setOnAction(event -> app.showHowToPlay());
        GameButton gallery = new GameButton("Sprite Gallery", "purple wide");
        gallery.setOnAction(event -> app.showGallery());
        GameButton quit = new GameButton("Quit", "red wide");
        quit.setOnAction(event -> app.quit());

        VBox buttons = new VBox(20, play, how, gallery, quit);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        VBox content = new VBox(6, logo, tagline, buttons);
        content.setAlignment(Pos.CENTER);
        StackPane root = Screens.menuRoot(backdrop, content);

        // The logo springs in, the tagline and buttons slide up one after another.
        Screens.popIn(logo, 0);
        Screens.slideIn(tagline, 350);
        int i = 0;
        for (var button : buttons.getChildren()) {
            Screens.slideIn(button, 500 + 110 * i++);
        }

        // The logo then floats and sways for as long as the screen is shown.
        TranslateTransition bob = new TranslateTransition(Duration.seconds(2.1), logo);
        bob.setFromY(-5);
        bob.setToY(7);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        RotateTransition sway = new RotateTransition(Duration.seconds(3.4), logo);
        sway.setFromAngle(-1.4);
        sway.setToAngle(1.4);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);
        sway.setInterpolator(Interpolator.EASE_BOTH);
        Fx.loopWhileShown(root, new ParallelTransition(bob, sway));
        return root;
    }
}
