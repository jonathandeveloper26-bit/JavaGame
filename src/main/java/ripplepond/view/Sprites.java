package ripplepond.view;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;

/**
 * Loads the pictures from {@code resources/sprites} (the creatures and objects) and
 * {@code resources/ui} (the logo, icons and scenery) and keeps each one in memory, so a
 * picture is read from disk once and not on every frame.
 * <p>
 * A picture is a PNG named after what it shows, for example {@code frog.png}. If a file
 * is missing, {@link #get} returns {@code null} and the view draws a plain circle.
 */
final class Sprites {

    private static final String[] FOLDERS = {"sprites", "ui"};
    private static final Map<String, Image> CACHE = new HashMap<>();

    private Sprites() {
    }

    /**
     * Returns the picture with the given name.
     *
     * @param name the file name without {@code .png}, such as {@code "frog"}
     * @return the picture, or {@code null} if there is no such file
     */
    static Image get(String name) {
        if (!CACHE.containsKey(name)) {
            Image loaded = null;
            for (String folder : FOLDERS) {
                try (InputStream in = Sprites.class.getResourceAsStream("/" + folder + "/" + name + ".png")) {
                    if (in != null) {
                        loaded = new Image(in);
                        break;
                    }
                } catch (java.io.IOException e) {
                    // A file that cannot be read counts as missing.
                }
            }
            CACHE.put(name, loaded);
        }
        return CACHE.get(name);
    }
}
