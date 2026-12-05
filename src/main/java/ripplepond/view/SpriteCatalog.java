package ripplepond.view;

import java.util.List;
import java.util.Optional;

/**
 * The list of every picture the game ships with: what it is called, which group it
 * belongs to and where its file lives. The sprite gallery shows this list, and a test
 * checks that every file in it really exists.
 * <p>
 * This class has no JavaFX in it. Adding a new picture to the game means adding the PNG
 * under {@code resources/} and one line here.
 */
final class SpriteCatalog {

    /** The groups used by the gallery's filter buttons. */
    enum Category {
        ANIMALS("Animals"),
        OBJECTS("River objects"),
        FOOD("Food"),
        DECOR("Scenery"),
        UI("Interface");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        /** The name shown on the filter button. */
        String label() {
            return label;
        }
    }

    /**
     * One picture.
     *
     * @param name     the short name used in code, such as {@code "frog"}
     * @param label    the name shown to the player
     * @param category the group it belongs to
     * @param folder   the resource folder it lives in, {@code "sprites"} or {@code "ui"}
     * @param note     a short line about what it is used for
     */
    record Entry(String name, String label, Category category, String folder, String note) {

        /** The path of the PNG inside the resources, starting with a slash. */
        String resourcePath() {
            return "/" + folder + "/" + name + ".png";
        }
    }

    private static final List<Entry> ALL = List.of(
            new Entry("frog", "Frog", Category.ANIMALS, "sprites", "You! Hops, walks and swims."),
            new Entry("turtle", "Turtle", Category.ANIMALS, "sprites", "Sleeps until a ripple wakes it."),
            new Entry("snake", "Snake", Category.ANIMALS, "sprites", "Hunts on the banks and in reeds."),
            new Entry("bird", "Bird", Category.ANIMALS, "sprites", "Swoops over any area."),
            new Entry("fish", "Fish", Category.ANIMALS, "sprites", "Patrols the open water."),
            new Entry("lilypad", "Lily pad", Category.OBJECTS, "sprites", "Floats. Stand on it."),
            new Entry("reed", "Reed clump", Category.OBJECTS, "sprites", "Solid. Blocks ripples."),
            new Entry("twig", "Twig", Category.OBJECTS, "sprites", "Small thrown object."),
            new Entry("plank", "Plank", Category.OBJECTS, "sprites", "Medium thrown object."),
            new Entry("log", "Log", Category.OBJECTS, "sprites", "Large thrown object."),
            new Entry("icon_twig", "Twig icon", Category.OBJECTS, "sprites", "Touch it to get a twig."),
            new Entry("icon_plank", "Plank icon", Category.OBJECTS, "sprites", "Touch it to get a plank."),
            new Entry("icon_log", "Log icon", Category.OBJECTS, "sprites", "Touch it to get a log."),
            new Entry("fly", "Fly", Category.FOOD, "sprites", "+2 health, +4 energy."),
            new Entry("minnow", "Minnow", Category.FOOD, "sprites", "+5 energy."),
            new Entry("breadcrumb", "Breadcrumb", Category.FOOD, "sprites", "+3 health."),
            new Entry("grass", "Grass tuft", Category.DECOR, "ui", "Bank scenery."),
            new Entry("flower_pink", "Pink flower", Category.DECOR, "ui", "Bank scenery."),
            new Entry("flower_white", "White flower", Category.DECOR, "ui", "Bank scenery."),
            new Entry("flower_yellow", "Yellow flower", Category.DECOR, "ui", "Bank scenery."),
            new Entry("rock", "Rock", Category.DECOR, "ui", "Bank scenery."),
            new Entry("bush", "Bush", Category.DECOR, "ui", "Bank scenery."),
            new Entry("leaf", "Leaf", Category.DECOR, "ui", "Drifts across the menu pond."),
            new Entry("bubble", "Bubble", Category.DECOR, "ui", "Rises from waking turtles."),
            new Entry("sparkle", "Sparkle", Category.DECOR, "ui", "Pops when you eat or win."),
            new Entry("glint", "Water glint", Category.DECOR, "ui", "Light on the water."),
            new Entry("icon_heart", "Heart", Category.UI, "ui", "Health bar icon."),
            new Entry("icon_bolt", "Bolt", Category.UI, "ui", "Energy bar icon."),
            new Entry("icon_star", "Star", Category.UI, "ui", "Rank and XP icon."),
            new Entry("icon_turn", "Stopwatch", Category.UI, "ui", "Turn counter icon."),
            new Entry("logo", "Logo", Category.UI, "ui", "Title screen logo."),
            new Entry("app_icon", "App icon", Category.UI, "ui", "Window icon."));

    private SpriteCatalog() {
    }

    /** Every picture, in the order the gallery shows them. */
    static List<Entry> all() {
        return ALL;
    }

    /** The pictures of one group. */
    static List<Entry> in(Category category) {
        return ALL.stream().filter(e -> e.category() == category).toList();
    }

    /** Finds a picture by its short name. */
    static Optional<Entry> find(String name) {
        return ALL.stream().filter(e -> e.name().equals(name)).findFirst();
    }
}
