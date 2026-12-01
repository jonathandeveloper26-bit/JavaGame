package ripplepond.view;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** The How to Play screen: the text from how-to-play.txt, with a button back to the title. */
final class HowToPlayScreen {

    private static final String RESOURCE = "/how-to-play.txt";

    private HowToPlayScreen() {
    }

    static Parent create(FxApp app) {
        Label text = new Label(loadText());
        text.setWrapText(true);
        text.setMaxWidth(560);

        Button back = new Button("Back to title");
        back.setOnAction(event -> app.showTitle());

        VBox box = new VBox(16, text, back);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        return box;
    }

    /** Reads the instructions from the classpath, or returns a message if they cannot be read. */
    private static String loadText() {
        try (InputStream in = HowToPlayScreen.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                return "The How to Play text is missing from the game files.";
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "The How to Play text could not be read: " + e.getMessage();
        }
    }
}
