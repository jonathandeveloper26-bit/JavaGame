package ripplepond.view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Building blocks shared by the menu-style screens. */
final class Screens {

    private Screens() {
    }

    /** Puts content on top of an animated backdrop and applies the menu look. */
    static StackPane menuRoot(Backdrop backdrop, Node content) {
        backdrop.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane root = new StackPane(backdrop, content);
        root.getStyleClass().add("menu-root");
        return root;
    }

    /** Makes a node spring into view: it fades in while growing with a little overshoot. */
    static void popIn(Node node, double delayMillis) {
        node.setOpacity(0);
        node.setScaleX(0.8);
        node.setScaleY(0.8);
        FadeTransition fade = new FadeTransition(Duration.millis(260), node);
        fade.setToValue(1);
        ScaleTransition grow = new ScaleTransition(Duration.millis(460), node);
        grow.setToX(1);
        grow.setToY(1);
        grow.setInterpolator(Fx.BACK);
        ParallelTransition both = new ParallelTransition(fade, grow);
        both.setDelay(Duration.millis(delayMillis));
        both.play();
    }

    /** Makes a node fade in while sliding up a little. */
    static void slideIn(Node node, double delayMillis) {
        node.setOpacity(0);
        node.setTranslateY(26);
        FadeTransition fade = new FadeTransition(Duration.millis(320), node);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(420), node);
        slide.setToY(0);
        slide.setInterpolator(Fx.BACK);
        ParallelTransition both = new ParallelTransition(fade, slide);
        both.setDelay(Duration.millis(delayMillis));
        both.play();
    }

    /** A heading label. {@code tone} is {@code "win"}, {@code "lose"} or {@code ""}. */
    static Label heading(String text, String tone) {
        Label label = new Label(text);
        label.getStyleClass().add("heading");
        if (!tone.isEmpty()) {
            label.getStyleClass().add(tone);
        }
        return label;
    }

    /**
     * Splits a summary line such as {@code "Health left: 10 / 12"} into its label and its
     * value, at the first colon. A line with no colon gives the whole line and an empty
     * value.
     *
     * @param line one line of a level or loss summary
     * @return an array of two strings: the label and the value
     */
    static String[] splitLine(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) {
            return new String[] {line.strip(), ""};
        }
        return new String[] {line.substring(0, colon).strip(), line.substring(colon + 1).strip()};
    }

    /** Picks the icon for a summary row from the start of its label. */
    static String iconFor(String label) {
        String lower = label.toLowerCase();
        if (lower.startsWith("turn")) {
            return "icon_turn";
        }
        if (lower.startsWith("health")) {
            return "icon_heart";
        }
        if (lower.startsWith("energy")) {
            return "icon_bolt";
        }
        if (lower.startsWith("xp") || lower.contains("rank")) {
            return "icon_star";
        }
        return null;
    }

    /** One row of a results card: an icon, a label on the left and a value on the right. */
    static HBox statRow(String label, String value) {
        HBox row = new HBox(12);
        row.getStyleClass().add("stat-row");
        row.setAlignment(Pos.CENTER_LEFT);
        String icon = iconFor(label);
        if (icon != null) {
            ImageView view = Fx.picture(icon, 28);
            row.getChildren().add(view);
        }
        Label name = new Label(label);
        name.getStyleClass().add("stat-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(name, spacer);
        if (!value.isEmpty()) {
            Label amount = new Label(value);
            amount.getStyleClass().add("stat-value");
            row.getChildren().add(amount);
        }
        return row;
    }
}
