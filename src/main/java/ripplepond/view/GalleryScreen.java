package ripplepond.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ripplepond.model.Balance;

/**
 * The sprite gallery: every picture the game ships with, in a grid you can filter by
 * group. Click a picture (or press the arrow keys) to inspect it: a big animated preview
 * on a background of your choice, its file, its pixel size and its size in the game.
 */
final class GalleryScreen {

    /** How big each sprite is in the game, as a diameter in play-area widths. */
    private static final Map<String, Double> GAME_SIZES = Map.ofEntries(
            Map.entry("frog", Balance.FROG_SIZE),
            Map.entry("twig", Balance.TWIG_SIZE),
            Map.entry("plank", Balance.PLANK_SIZE),
            Map.entry("log", Balance.LOG_SIZE),
            Map.entry("lilypad", Balance.LILY_PAD_SIZE),
            Map.entry("turtle", Balance.TURTLE_SIZE),
            Map.entry("reed", Balance.REED_SIZE),
            Map.entry("icon_twig", Balance.ICON_SIZE),
            Map.entry("icon_plank", Balance.ICON_SIZE),
            Map.entry("icon_log", Balance.ICON_SIZE),
            Map.entry("fly", Balance.FLY_SIZE),
            Map.entry("minnow", Balance.MINNOW_SIZE),
            Map.entry("breadcrumb", Balance.BREADCRUMB_SIZE),
            Map.entry("snake", Balance.SNAKE_SIZE),
            Map.entry("bird", Balance.BIRD_SIZE),
            Map.entry("fish", Balance.FISH_SIZE));

    /** Backgrounds the preview can be shown on: label and CSS colour. */
    private static final String[][] BACKGROUNDS = {
            {"Water", "linear-gradient(to bottom, #3aa5c7, #1b4a68)"},
            {"Grass", "linear-gradient(to bottom, #8fc95a, #6fa842)"},
            {"Dark", "#0f232e"},
            {"Light", "#f2f6f8"}};

    private final FxApp app;
    private final FlowPane grid = new FlowPane(14, 14);
    private final List<SpriteCatalog.Entry> shown = new ArrayList<>();
    private final List<StackPane> tiles = new ArrayList<>();
    private final Label countLabel = new Label();
    private SpriteCatalog.Category filter;
    private int selected = -1;
    private Consumer<SpriteCatalog.Entry> onSelect = entry -> { };

    private GalleryScreen(FxApp app) {
        this.app = app;
    }

    /**
     * Builds the screen.
     *
     * @param app the application, which the Back button calls
     * @return the screen's root node
     */
    static Parent create(FxApp app) {
        return new GalleryScreen(app).build();
    }

    private Parent build() {
        Label title = Screens.heading("Sprite Gallery", "");
        title.setStyle("-fx-font-size: 32px;");
        countLabel.getStyleClass().add("caption");
        VBox heading = new VBox(2, title, countLabel);

        HBox chips = new HBox(8);
        ToggleGroup group = new ToggleGroup();
        chips.getChildren().add(chip("All", null, group, true));
        for (SpriteCatalog.Category category : SpriteCatalog.Category.values()) {
            chips.getChildren().add(chip(category.label(), category, group, false));
        }

        VBox top = new VBox(12, heading, chips);
        top.setPadding(new Insets(22, 24, 6, 24));

        grid.setPadding(new Insets(10, 10, 10, 24));
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox detail = detailPanel();

        GameButton back = new GameButton("Back to title", "ghost small");
        back.setOnAction(event -> app.showTitle());
        HBox bottom = new HBox(back);
        bottom.setPadding(new Insets(10, 24, 18, 24));

        BorderPane layout = new BorderPane();
        layout.setTop(top);
        layout.setCenter(scroll);
        layout.setRight(detail);
        layout.setBottom(bottom);
        BorderPane.setMargin(detail, new Insets(10, 24, 0, 8));

        StackPane root = Screens.menuRoot(new Backdrop(false, 0.28), layout);
        refill();
        select(0);

        // Arrow keys walk through the pictures.
        root.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.DOWN) {
                select(Math.min(shown.size() - 1, selected + 1));
            } else if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.UP) {
                select(Math.max(0, selected - 1));
            }
        });
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                root.requestFocus();
            }
        });
        root.setFocusTraversable(true);
        return root;
    }

    private ToggleButton chip(String text, SpriteCatalog.Category category, ToggleGroup group,
            boolean on) {
        ToggleButton chip = new ToggleButton(text);
        chip.getStyleClass().add("chip");
        chip.setToggleGroup(group);
        chip.setSelected(on);
        chip.setOnAction(event -> {
            if (!chip.isSelected()) {
                chip.setSelected(true); // one filter is always on
            }
            filter = category;
            refill();
            select(0);
        });
        return chip;
    }

    private void refill() {
        shown.clear();
        tiles.clear();
        grid.getChildren().clear();
        for (SpriteCatalog.Entry entry : SpriteCatalog.all()) {
            if (filter == null || entry.category() == filter) {
                shown.add(entry);
                StackPane tile = tile(entry, shown.size() - 1);
                tiles.add(tile);
                grid.getChildren().add(tile);
            }
        }
        countLabel.setText(shown.size() + " pictures. Click one, or use the arrow keys.");
    }

    private StackPane tile(SpriteCatalog.Entry entry, int index) {
        ImageView view = new ImageView(Sprites.get(entry.name()));
        view.setFitWidth(entry.name().equals("logo") ? 100 : 66);
        view.setFitHeight(66);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        Label name = new Label(entry.label());
        name.getStyleClass().add("caption");
        name.setStyle("-fx-text-fill: #d6eef9;");
        VBox box = new VBox(6, view, name);
        box.setAlignment(Pos.CENTER);

        StackPane tile = new StackPane(box);
        tile.getStyleClass().add("gallery-tile");
        tile.setPrefSize(122, 112);
        tile.setMinSize(122, 112);
        tile.setOnMouseClicked(event -> select(index));
        ScaleTransition grow = new ScaleTransition(Duration.millis(120), tile);
        tile.setOnMouseEntered(event -> {
            grow.stop();
            grow.setToX(1.07);
            grow.setToY(1.07);
            grow.play();
        });
        tile.setOnMouseExited(event -> {
            grow.stop();
            grow.setToX(1);
            grow.setToY(1);
            grow.play();
        });
        return tile;
    }

    private void select(int index) {
        if (shown.isEmpty()) {
            return;
        }
        selected = Math.max(0, Math.min(index, shown.size() - 1));
        for (int i = 0; i < tiles.size(); i++) {
            Node tile = tiles.get(i);
            tile.getStyleClass().remove("selected");
            if (i == selected) {
                tile.getStyleClass().add("selected");
            }
        }
        onSelect.accept(shown.get(selected));
    }

    // ------------------------------------------------------------------ detail panel

    private VBox detailPanel() {
        StackPane stage = new StackPane();
        stage.setPrefSize(260, 210);
        stage.setMinSize(260, 210);
        ImageView preview = new ImageView();
        preview.setPreserveRatio(true);
        preview.setSmooth(true);
        preview.setFitWidth(170);
        preview.setFitHeight(170);
        // The picture sits in a holder: the idle float acts on the picture, while the Spin
        // and Hop buttons act on the holder, so the two never fight over the same value.
        stage.getChildren().add(new StackPane(preview));

        Label name = new Label();
        name.setStyle("-fx-font-size: 26px; -fx-font-weight: 900; -fx-text-fill: white;");
        Label group = new Label();
        group.getStyleClass().add("caption");
        Label note = new Label();
        note.getStyleClass().add("body-text");
        note.setWrapText(true);
        Label file = new Label();
        file.getStyleClass().add("caption");
        file.setWrapText(true);
        Label pixels = new Label();
        pixels.getStyleClass().add("caption");
        Label inGame = new Label();
        inGame.getStyleClass().add("caption");
        inGame.setWrapText(true);

        // idle animation of the preview: float and sway
        TranslateTransition bob = new TranslateTransition(Duration.seconds(1.5), preview);
        bob.setFromY(-8);
        bob.setToY(8);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        RotateTransition sway = new RotateTransition(Duration.seconds(2.6), preview);
        sway.setFromAngle(-4);
        sway.setToAngle(4);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);
        sway.setInterpolator(Interpolator.EASE_BOTH);
        ParallelTransition idle = new ParallelTransition(bob, sway);

        // background chips
        ToggleGroup backgrounds = new ToggleGroup();
        HBox backgroundChips = new HBox(6);
        for (int i = 0; i < BACKGROUNDS.length; i++) {
            String[] background = BACKGROUNDS[i];
            ToggleButton chip = new ToggleButton(background[0]);
            chip.getStyleClass().add("chip");
            chip.setStyle("-fx-padding: 4 11 4 11; -fx-font-size: 12px;");
            chip.setToggleGroup(backgrounds);
            chip.setSelected(i == 0);
            chip.setOnAction(event -> {
                chip.setSelected(true);
                stage.setStyle("-fx-background-color: " + background[1] + "; -fx-background-radius: 16;");
            });
            backgroundChips.getChildren().add(chip);
        }
        stage.setStyle("-fx-background-color: " + BACKGROUNDS[0][1] + "; -fx-background-radius: 16;");

        // action buttons
        GameButton spin = new GameButton("Spin", "blue small");
        spin.setMinWidth(80);
        spin.setOnAction(event -> {
            RotateTransition turn = new RotateTransition(Duration.millis(700), stage.getChildren().get(0));
            turn.setByAngle(360);
            turn.setInterpolator(Interpolator.EASE_BOTH);
            turn.play();
        });
        GameButton jump = new GameButton("Hop", "green small");
        jump.setMinWidth(80);
        jump.setOnAction(event -> {
            Node picture = stage.getChildren().get(0);
            TranslateTransition up = new TranslateTransition(Duration.millis(220), picture);
            up.setByY(-70);
            up.setInterpolator(Interpolator.EASE_OUT);
            TranslateTransition down = new TranslateTransition(Duration.millis(420), picture);
            down.setByY(70);
            down.setInterpolator(Fx.BOUNCE);
            new SequentialTransition(up, down).play();
        });
        HBox actions = new HBox(10, spin, jump);

        VBox panel = new VBox(10, stage, name, group, note, file, pixels, inGame,
                label("BACKGROUND"), backgroundChips, actions);
        panel.getStyleClass().add("detail-panel");
        panel.setPrefWidth(300);
        panel.setMinWidth(300);
        panel.setMaxWidth(300);
        panel.setMaxHeight(VBox.USE_PREF_SIZE);

        onSelect = entry -> {
            Image image = Sprites.get(entry.name());
            preview.setImage(image);
            name.setText(entry.label());
            group.setText(entry.category().label());
            note.setText(entry.note());
            file.setText("File: " + entry.resourcePath());
            pixels.setText(image == null ? "Missing file!"
                    : String.format("Picture: %d x %d px", (int) image.getWidth(), (int) image.getHeight()));
            Double size = GAME_SIZES.get(entry.name());
            inGame.setText(size == null ? "Not drawn on the river."
                    : String.format("In the game: %.3f play-area widths, about %d px in a 1000 px wide river.",
                            size, Math.round(size * 1000)));
            preview.setRotate(0);
            preview.setTranslateY(0);
        };
        Fx.loopWhileShown(panel, idle);
        return panel;
    }

    private static Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }
}
