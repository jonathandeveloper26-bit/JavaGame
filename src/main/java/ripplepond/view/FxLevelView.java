package ripplepond.view;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import ripplepond.controller.GameController;
import ripplepond.model.Balance;
import ripplepond.model.element.Element;
import ripplepond.model.element.FloatingObject;
import ripplepond.model.element.Frog;
import ripplepond.model.element.Reed;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.element.Turtle;
import ripplepond.model.element.pickup.Food;
import ripplepond.model.element.pickup.Pickup;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Predator;
import ripplepond.model.element.predator.Snake;
import ripplepond.model.event.GameEvent;
import ripplepond.model.event.PondListener;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Level;
import ripplepond.model.level.Pond;
import ripplepond.model.level.Won;
import ripplepond.model.movement.MoveMode;
import ripplepond.model.progress.Rank;
import ripplepond.model.ripple.Ripple;

/**
 * The level screen: the river, the frog's status bars, the throw bag, the move choice,
 * the message bar and the turn buttons (GDD section 5).
 * <p>
 * The view only reads the model and draws it. Every player choice goes through
 * {@link FxInputHandler}, which in turn calls the {@link GameController}. The view
 * listens for events to write the message bar and to start splashes and sparkles.
 * <p>
 * The model moves things instantly, so the view keeps a {@link Motion} for every drawn
 * object and glides (or, for the frog, hops) it to its new place. Nothing here changes a
 * game rule: all the animation is on top of what the model says.
 * <p>
 * The canvas fills whatever space the window gives it. {@link PixelMapping} fits the 3:2
 * play area inside that space, centred, and the margins around it are drawn dark.
 */
final class FxLevelView implements PondListener {

    /** Starting canvas size. The canvas then follows the window. */
    static final double CANVAS_WIDTH = 720;
    static final double CANVAS_HEIGHT = 480;

    private static final double FROG_HOP_BASE_SECONDS = 0.30;
    private static final double GLIDE_SECONDS = 0.55;
    private static final double RIPPLE_GROW_SECONDS = 0.70;
    private static final double HURT_SECONDS = 0.45;

    /** Layers, so that things overlap the right way round. */
    private static final int UNDERWATER = 0;
    private static final int SURFACE = 10;
    private static final int PICKUPS = 15;
    private static final int FROG_LAYER = 20;
    private static final int AIR = 30;

    /** A scenery item on a bank. */
    private record Decor(String sprite, double x, double y, double size, double phase) {
    }

    private final GameController controller;
    private final Runnable onLevelOver;
    private final FxInputHandler input;
    private final Deque<String> messages = new ArrayDeque<>();

    // animation state
    private final Particles particles = new Particles();
    private final Map<Element, Motion> motions = new IdentityHashMap<>();
    private final Map<Element, Double> born = new IdentityHashMap<>();
    private final List<Decor> decor = new ArrayList<>();
    private Level lastLevel;
    private double time;
    private long lastNanos;
    private int lastTurn = -1;
    private double turnClock = -10;
    private boolean hopPending;
    private double lastHopDelay;
    private double frogAngle;
    private double frogTargetAngle;
    private double hurtTime = -10;
    private String banner;
    private double bannerStart = -10;
    private Vec2 hover;

    // widgets
    private final BorderPane root = new BorderPane();
    private final Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
    private final StackPane canvasHolder = new StackPane(canvas);
    private final Label levelTitle = new Label();
    private final Label levelSub = new Label();
    private final Label healthValue = new Label();
    private final Label energyValue = new Label();
    private final Label xpValue = new Label();
    private final Label turnValue = new Label();
    private final ProgressBar healthBar = bar("health");
    private final ProgressBar energyBar = bar("energy");
    private final ProgressBar xpBar = bar("xp");
    private final ProgressBar turnBar = bar("turns");
    private final Label toastMain = new Label();
    private final Label toastDim = new Label();
    private final Map<ThrowableKind, Button> bagButtons = new EnumMap<>(ThrowableKind.class);
    private final Map<MoveMode, Button> moveButtons = new LinkedHashMap<>();

    /** Advances the animation clock each frame and redraws. Stopped when the screen is hidden. */
    private final AnimationTimer waveTimer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastNanos == 0) {
                lastNanos = now;
            }
            double dt = Math.min(0.05, (now - lastNanos) / 1e9);
            lastNanos = now;
            time += dt;
            advance(dt);
            redraw();
        }
    };

    /**
     * Builds the level screen.
     *
     * @param controller  the game being played
     * @param onLevelOver runs after a turn that wins or loses the level
     */
    FxLevelView(GameController controller, Runnable onLevelOver) {
        this.controller = controller;
        this.onLevelOver = onLevelOver;
        this.input = new FxInputHandler(controller, this);

        canvas.setCursor(Cursor.CROSSHAIR);
        canvas.setOnMouseClicked(event -> {
            PixelMapping map = mapping();
            if (map.inPlayArea(event.getX(), event.getY())) {
                input.clickPlayArea(map.toFraction(event.getX(), event.getY()));
            }
        });
        canvas.setOnMouseMoved(event -> {
            PixelMapping map = mapping();
            hover = map.inPlayArea(event.getX(), event.getY())
                    ? map.toFraction(event.getX(), event.getY()) : null;
        });
        canvas.setOnMouseExited(event -> hover = null);

        // The canvas takes the size of its holder, so it grows and shrinks with the window.
        canvasHolder.setMinSize(0, 0);
        canvas.widthProperty().bind(canvasHolder.widthProperty());
        canvas.heightProperty().bind(canvasHolder.heightProperty());
        canvas.widthProperty().addListener((obs, oldV, newV) -> redraw());
        canvas.heightProperty().addListener((obs, oldV, newV) -> redraw());

        root.getStyleClass().add("level-root");
        root.setTop(buildHud());
        root.setCenter(canvasHolder);
        root.setRight(buildSidePanel());
        root.setBottom(buildToast());
    }

    // ------------------------------------------------------------------ widgets

    private static ProgressBar bar(String style) {
        ProgressBar bar = new ProgressBar(0);
        bar.getStyleClass().add(style);
        bar.setPrefWidth(190);
        return bar;
    }

    private HBox buildHud() {
        levelTitle.getStyleClass().add("hud-title");
        levelSub.getStyleClass().add("hud-sub");
        VBox title = new VBox(1, levelTitle, levelSub);
        title.setAlignment(Pos.CENTER_LEFT);
        title.setMinWidth(110);

        for (Label value : List.of(healthValue, energyValue, xpValue, turnValue)) {
            value.getStyleClass().add("hud-value");
        }
        HBox hud = new HBox(26, title,
                statBlock("icon_heart", "Health", healthValue, healthBar),
                statBlock("icon_bolt", "Energy", energyValue, energyBar),
                statBlock("icon_star", "Rank", xpValue, xpBar),
                statBlock("icon_turn", "Turn", turnValue, turnBar));
        hud.getStyleClass().add("hud");
        hud.setAlignment(Pos.CENTER_LEFT);
        return hud;
    }

    private static VBox statBlock(String icon, String name, Label value, ProgressBar bar) {
        Label label = new Label(name);
        label.getStyleClass().add("hud-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(7, Fx.picture(icon, 24), label, spacer, value);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox block = new VBox(5, top, bar);
        block.setPrefWidth(190);
        HBox.setHgrow(block, Priority.SOMETIMES);
        return block;
    }

    private VBox buildSidePanel() {
        VBox panel = new VBox(10);
        panel.getStyleClass().add("side-panel");
        panel.setPrefWidth(250);
        panel.setMinWidth(250);

        panel.getChildren().add(sectionTitle("THROW BAG"));
        for (ThrowableKind kind : ThrowableKind.values()) {
            Button card = ThrowBagView.card(kind);
            card.setOnAction(event -> input.chooseThrow(kind));
            bagButtons.put(kind, card);
            panel.getChildren().add(card);
        }

        Label moveTitle = sectionTitle("MOVE");
        VBox.setMargin(moveTitle, new Insets(10, 0, 0, 0));
        panel.getChildren().add(moveTitle);
        addMoveCard(panel, "Walk", FxInputHandler.WALK);
        addMoveCard(panel, "Hop", FxInputHandler.HOP);
        addMoveCard(panel, "Swim", FxInputHandler.SWIM);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        GameButton endTurn = new GameButton("End turn", "");
        endTurn.setMinWidth(0);
        endTurn.setMaxWidth(Double.MAX_VALUE);
        endTurn.setOnAction(event -> input.endTurn());
        GameButton reset = new GameButton("Reset", "ghost small");
        reset.setMinWidth(0);
        reset.setMaxWidth(Double.MAX_VALUE);
        reset.setOnAction(event -> input.reset());
        VBox.setMargin(endTurn, new Insets(0, 0, 4, 0));
        panel.getChildren().addAll(spacer, endTurn, reset);
        return panel;
    }

    private static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private void addMoveCard(VBox panel, String name, MoveMode mode) {
        Label title = new Label(name);
        title.getStyleClass().add("card-title");
        Label caption = new Label();
        caption.getStyleClass().add("caption");
        VBox text = new VBox(0, title, caption);
        Button card = new Button();
        card.setGraphic(text);
        card.getStyleClass().add("card-button");
        card.setMaxWidth(Double.MAX_VALUE);
        card.getProperties().put("caption", caption);
        card.setOnAction(event -> input.chooseMove(mode));
        moveButtons.put(mode, card);
        panel.getChildren().add(card);
    }

    private VBox buildToast() {
        toastMain.getStyleClass().add("toast-text");
        toastDim.getStyleClass().add("toast-text-dim");
        VBox toast = new VBox(2, toastMain, toastDim);
        toast.getStyleClass().add("toast");
        toast.setMinHeight(62);
        return toast;
    }

    /** Returns the screen's root node for the scene. */
    Parent root() {
        return root;
    }

    // ------------------------------------------------------------------ public actions

    /** Redraws the level and refreshes the bars, labels and buttons from the model. */
    void refresh() {
        redraw();
        Level level = controller.getLevel();
        if (level != null) {
            updateLabels(level);
        }
    }

    /** Starts the river animation. Called when the level screen is shown. */
    void startWaves() {
        lastNanos = 0;
        waveTimer.start();
    }

    /** Stops the river animation. Called when any other screen is shown. */
    void stopWaves() {
        waveTimer.stop();
    }

    /** Called after a turn: redraws, then tells the screen owner if the level is over. */
    void afterTurn() {
        refresh();
        Level level = controller.getLevel();
        if (level != null && level.getState().isOver()) {
            onLevelOver.run();
        }
    }

    /**
     * Writes a line to the message bar, keeping the last two.
     *
     * @param text the message; blank messages are ignored
     */
    void say(String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        messages.addLast(text);
        while (messages.size() > 2) {
            messages.removeFirst();
        }
        List<String> lines = new ArrayList<>(messages);
        toastMain.setText(lines.get(lines.size() - 1));
        toastDim.setText(lines.size() > 1 ? lines.get(0) : "");
        FadeTransition fade = new FadeTransition(Duration.millis(260), toastMain);
        fade.setFromValue(0.2);
        fade.setToValue(1);
        fade.play();
    }

    // ------------------------------------------------------------------ events

    /** Listens to the level's events: writes to the message bar and starts the effects. */
    @Override
    public void onEvent(GameEvent event) {
        say(describe(event));
        Element subject = event.getSubject();
        double x = subject == null ? 0.5 : subject.getPosition().getX();
        double y = subject == null ? 0.3 : subject.getPosition().getY();
        double size = subject == null ? 0.05 : subject.getSize();
        switch (event.getType()) {
            case OBJECT_THROWN -> particles.splash(x, y, 0.7 + size * 4, 0);
            case OBJECT_PUSHED -> particles.ring(x, y, size * 0.6, 0.05);
            case TURTLE_WOKE -> particles.bubbles(x, y, 5);
            case FROG_MOVED -> {
                hopPending = true;
                lastHopDelay = FROG_HOP_BASE_SECONDS + event.getAmount() * 1.5;
                particles.splash(x, y, 0.5, lastHopDelay);
            }
            case FROG_HURT -> {
                hurtTime = time;
                particles.hurt(x, y);
            }
            case FOOD_EATEN, ICON_GATHERED -> particles.sparkles(x, y, 10, lastHopDelay);
            case RANK_GAINED -> {
                showBanner("RANK UP!");
                particles.confetti(Pond.WIDTH, 40);
            }
            case LEVEL_WON -> particles.confetti(Pond.WIDTH, 40);
            default -> {
                // nothing to show for the other events
            }
        }
    }

    private static String describe(GameEvent event) {
        return switch (event.getType()) {
            case OBJECT_THROWN -> "Splash! Something landed on the water.";
            case OBJECT_PUSHED -> "A ripple pushed something.";
            case TURTLE_WOKE -> "A turtle woke up.";
            case FROG_MOVED -> "The frog moved.";
            case FROG_HURT -> "Ouch! The frog lost " + (int) event.getAmount() + " HP.";
            case FOOD_EATEN -> "The frog ate something tasty.";
            case ICON_GATHERED -> "The frog found a new object for the bag.";
            case RANK_GAINED -> "The frog reached a new rank!";
            default -> null;
        };
    }

    private void showBanner(String text) {
        banner = text;
        bannerStart = time;
    }

    // ------------------------------------------------------------------ labels and bars

    private void updateLabels(Level level) {
        Frog frog = level.getPond().getFrog();
        Rank rank = frog.getRank();
        int xp = controller.getSession().getProgress().getXp();

        levelTitle.setText("LEVEL " + (controller.getSession().getCurrentIndex() + 1));
        levelSub.setText("of " + controller.getSession().levelCount());

        healthValue.setText(frog.getHealth() + " / " + rank.maxHealth());
        animateBar(healthBar, frog.getHealth() / (double) rank.maxHealth());
        energyValue.setText(String.format("%.0f / %d", frog.getEnergy(), rank.maxEnergy()));
        animateBar(energyBar, frog.getEnergy() / rank.maxEnergy());

        int rankNumber = rank.ordinal() + 1;
        double xpFraction;
        if (rank.ordinal() + 1 < Rank.values().length) {
            Rank next = Rank.values()[rank.ordinal() + 1];
            xpValue.setText("Rank " + rankNumber + "  " + xp + " / " + next.xpNeeded() + " XP");
            xpFraction = (xp - rank.xpNeeded()) / (double) (next.xpNeeded() - rank.xpNeeded());
        } else {
            xpValue.setText("Rank " + rankNumber + "  max");
            xpFraction = 1;
        }
        animateBar(xpBar, Math.max(0, Math.min(1, xpFraction)));

        turnValue.setText(level.getTurn() + " / " + level.getTurnLimit());
        animateBar(turnBar, level.getTurn() / (double) level.getTurnLimit());
        if (level.getTurn() >= 0.8 * level.getTurnLimit()) {
            if (!turnBar.getStyleClass().contains("late")) {
                turnBar.getStyleClass().add("late");
            }
        } else {
            turnBar.getStyleClass().remove("late");
        }

        ThrowBagView.update(level.getBag(), bagButtons);
        highlightChoices(frog);
    }

    private void highlightChoices(Frog frog) {
        for (Map.Entry<ThrowableKind, Button> entry : bagButtons.entrySet()) {
            boolean on = input.choosingThrow() && input.pending().throwKind() == entry.getKey();
            setSelected(entry.getValue(), on);
        }
        for (Map.Entry<MoveMode, Button> entry : moveButtons.entrySet()) {
            MoveMode mode = entry.getKey();
            Button card = entry.getValue();
            setSelected(card, input.choosingMove() && input.moveMode() == mode);
            boolean locked = mode == FxInputHandler.SWIM && !frog.getRank().canSwim();
            card.setDisable(locked);
            if (card.getProperties().get("caption") instanceof Label caption) {
                caption.setText(locked ? "Unlocks at rank 3" : String.format(
                        "%.0f energy per %.2f  -  up to %.2f", mode.energyPerUnit(),
                        Balance.MOVE_UNIT, mode.maxDistance(frog)));
            }
        }
    }

    private static void setSelected(Button card, boolean on) {
        card.getStyleClass().remove("selected");
        if (on) {
            card.getStyleClass().add("selected");
        }
    }

    private static void animateBar(ProgressBar bar, double target) {
        Object running = bar.getProperties().get("timeline");
        if (running instanceof Timeline timeline) {
            timeline.stop();
        }
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(380),
                new KeyValue(bar.progressProperty(), Math.max(0, Math.min(1, target)),
                        Interpolator.EASE_BOTH)));
        bar.getProperties().put("timeline", timeline);
        timeline.play();
    }

    // ------------------------------------------------------------------ animation state

    /** Moves the effects on by {@code dt} seconds. */
    private void advance(double dt) {
        particles.update(dt);
        frogAngle = Draw.turnTowards(frogAngle, frogTargetAngle, 1 - Math.exp(-dt * 14));
    }

    /** Starts afresh when a different level has been loaded (first load, reset, next level). */
    private void syncLevel(Level level) {
        if (level == lastLevel) {
            return;
        }
        lastLevel = level;
        motions.clear();
        born.clear();
        particles.clear();
        hopPending = false;
        frogAngle = 0;
        frogTargetAngle = 0;
        lastTurn = level.getTurn();
        turnClock = time - 10;
        hurtTime = -10;
        Pond pond = level.getPond();
        for (Element element : pond.elementsInOrder()) {
            Vec2 at = element.getPosition();
            motions.put(element, Motion.resting(at.getX(), at.getY()));
            born.put(element, -10.0);
        }
        Vec2 frogAt = pond.getFrog().getPosition();
        motions.put(pond.getFrog(), Motion.resting(frogAt.getX(), frogAt.getY()));
        buildDecor(pond);
        showBanner("Level " + (controller.getSession().getCurrentIndex() + 1));
    }

    /** Scatters flowers, grass, rocks and bushes on the banks, the same way every time. */
    private void buildDecor(Pond pond) {
        decor.clear();
        Random random = new Random(1000L + controller.getSession().getCurrentIndex());
        Vec2 frogAt = pond.getFrog().getPosition();
        addDecor(random, 0, pond.getFarBankDepth(), frogAt, true);
        addDecor(random, Pond.HEIGHT - pond.getStartBankDepth(), Pond.HEIGHT, frogAt, false);
    }

    private void addDecor(Random random, double top, double bottom, Vec2 frogAt, boolean far) {
        double depth = bottom - top;
        if (depth < 0.03) {
            return;
        }
        String[] kinds = {"grass", "flower_pink", "grass", "flower_white", "rock", "grass",
                "flower_yellow", "bush", "grass", "flower_pink"};
        for (int i = 0; i < 26; i++) {
            String kind = kinds[random.nextInt(kinds.length)];
            if (kind.equals("bush") && depth < 0.085) {
                kind = "grass";
            }
            double size = switch (kind) {
                case "bush" -> 0.065;
                case "rock" -> 0.038;
                case "grass" -> 0.032;
                default -> 0.028;
            };
            double x = 0.02 + random.nextDouble() * 0.96;
            double y = top + depth * (0.30 + random.nextDouble() * 0.55);
            boolean nearFrog = Math.hypot(x - frogAt.getX(), y - frogAt.getY()) < 0.07;
            boolean nearFamily = far && Math.abs(x - 0.5) < 0.12;
            if (!nearFrog && !nearFamily) {
                decor.add(new Decor(kind, x, y, size, random.nextDouble() * 6));
            }
        }
        decor.sort(Comparator.comparingDouble(Decor::y));
    }

    /**
     * Where an element is drawn now. The model puts an element at its new place at once;
     * when that place changes, a {@link Motion} is started from where it is drawn to the
     * new place, so it glides there (the frog's own moves are hops).
     */
    private Motion motionOf(Element element, boolean isFrog) {
        Vec2 at = element.getPosition();
        Motion current = motions.get(element);
        if (current == null) {
            born.putIfAbsent(element, time);
            current = Motion.resting(at.getX(), at.getY());
            motions.put(element, current);
            return current;
        }
        if (Math.abs(current.targetX() - at.getX()) > 1e-9
                || Math.abs(current.targetY() - at.getY()) > 1e-9) {
            double fromX = current.x(time);
            double fromY = current.y(time);
            double distance = Math.hypot(at.getX() - fromX, at.getY() - fromY);
            boolean hop = isFrog && hopPending;
            double seconds = hop ? FROG_HOP_BASE_SECONDS + distance * 1.5 : GLIDE_SECONDS;
            double arc = hop ? Math.min(0.07, distance * 0.55) : 0;
            current = new Motion(fromX, fromY, at.getX(), at.getY(), time, seconds, arc);
            motions.put(element, current);
            if (hop) {
                hopPending = false;
                if (distance > 0.004) {
                    frogTargetAngle = Draw.headingDegrees(fromX, fromY, at.getX(), at.getY());
                }
            }
        }
        return current;
    }

    // ------------------------------------------------------------------ drawing

    /** Draws the level at the canvas's current size. The play area is centred; margins are dark. */
    private void redraw() {
        Level level = controller.getLevel();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (level == null || width <= 0 || height <= 0) {
            return;
        }
        syncLevel(level);
        if (level.getTurn() != lastTurn) {
            lastTurn = level.getTurn();
            turnClock = time;
        }

        Pond pond = level.getPond();
        PixelMapping map = mapping();
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#10222e"));
        g.fillRect(0, 0, width, height);

        PixelMapping.Point origin = map.toPixels(new Vec2(0, 0));
        double playWidth = Pond.WIDTH * map.scale();
        double playHeight = Pond.HEIGHT * map.scale();

        g.save();
        g.beginPath();
        g.rect(origin.x(), origin.y(), playWidth, playHeight);
        g.clip();
        double hurtAge = time - hurtTime;
        if (hurtAge < 0.35) { // a short shake when the frog is hurt
            double strength = (1 - hurtAge / 0.35) * 7;
            g.translate(Math.sin(time * 90) * strength, Math.cos(time * 77) * strength * 0.6);
        }

        drawWater(g, map, origin, playWidth, playHeight);
        drawBanks(g, map, pond);
        drawRipples(g, map, pond);
        drawRangeAndPreview(g, map, pond);
        drawElements(g, map, pond);
        ParticleRenderer.draw(g, particles, origin.x(), origin.y(), map.scale());
        drawOverlays(g, map, origin, playWidth, playHeight, level);
        g.restore();
    }

    private void drawWater(GraphicsContext g, PixelMapping map, PixelMapping.Point origin,
            double playWidth, double playHeight) {
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2f93b5")), new Stop(1, Color.web("#1b4a68"))));
        g.fillRect(origin.x(), origin.y(), playWidth, playHeight);

        // glints of light
        Image glint = Sprites.get("glint");
        for (int i = 0; i < 8; i++) {
            double gx = origin.x() + (((i * 0.131 + 0.07) % 1.0) * playWidth
                    + Math.sin(time * 0.15 + i) * playWidth * 0.02);
            double gy = origin.y() + (0.1 + ((i * 0.193) % 0.8)) * playHeight;
            double alpha = 0.3 + 0.3 * Math.sin(time * 0.7 + i * 1.7);
            Draw.sprite(g, glint, gx, gy, playWidth * 0.12, playWidth * 0.06, 0, alpha);
        }

        // moving wave lines
        g.setLineWidth(2);
        for (int row = 0; row < 2; row++) {
            g.setStroke(Color.rgb(255, 255, 255, row == 0 ? 0.08 : 0.05));
            for (double y = 12 + row * 10; y < playHeight; y += 24) {
                g.beginPath();
                for (double x = 0; x <= playWidth; x += 6) {
                    double dy = Math.sin(x / 40.0 + time * (row == 0 ? 1.4 : -1.0) + y / 30.0) * 3;
                    if (x == 0) {
                        g.moveTo(origin.x() + x, origin.y() + y + dy);
                    } else {
                        g.lineTo(origin.x() + x, origin.y() + y + dy);
                    }
                }
                g.stroke();
            }
        }
    }

    private void drawBanks(GraphicsContext g, PixelMapping map, Pond pond) {
        double scale = map.scale();
        drawBank(g, map, 0, pond.getFarBankDepth(), true);
        drawBank(g, map, Pond.HEIGHT - pond.getStartBankDepth(), Pond.HEIGHT, false);

        // scenery on top of the grass
        for (Decor d : decor) {
            Image image = Sprites.get(d.sprite());
            if (image == null) {
                continue;
            }
            PixelMapping.Point p = map.toPixels(new Vec2(d.x(), d.y()));
            double w = d.size() * scale;
            double sway = d.sprite().startsWith("flower") || d.sprite().equals("grass")
                    ? Easing.wobble(time, 0.35, d.phase(), 4) : 0;
            Draw.sprite(g, image, p.x(), p.y(), w, w * image.getHeight() / image.getWidth(), sway, 1);
        }
        drawFamily(g, map, pond);
    }

    private void drawBank(GraphicsContext g, PixelMapping map, double top, double bottom, boolean far) {
        if (bottom - top <= 0) {
            return;
        }
        double scale = map.scale();
        PixelMapping.Point a = map.toPixels(new Vec2(0, top));
        PixelMapping.Point b = map.toPixels(new Vec2(Pond.WIDTH, bottom));
        double w = b.x() - a.x();
        double h = b.y() - a.y();

        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(far ? "#79b04a" : "#93cb5c")),
                new Stop(1, Color.web(far ? "#93cb5c" : "#76ad48"))));
        g.fillRect(a.x(), a.y(), w, h);

        // mown stripes, like lanes of grass
        double stripe = 0.022 * scale;
        g.setFill(Color.rgb(255, 255, 255, 0.07));
        for (double y = a.y() + stripe; y < b.y(); y += stripe * 2) {
            g.fillRect(a.x(), y, w, Math.min(stripe, b.y() - y));
        }

        // the water's edge: sand, then white foam that slides back and forth
        double edge = far ? b.y() : a.y();
        double dir = far ? 1 : -1;
        g.setFill(Color.web("#ead7a0"));
        g.fillRect(a.x(), far ? edge - 0.011 * scale : edge, w, 0.011 * scale);
        g.setStroke(Color.rgb(255, 255, 255, 0.75));
        g.setLineWidth(Math.max(2, scale * 0.0035));
        g.beginPath();
        for (double x = 0; x <= w; x += 6) {
            double y = edge + dir * (0.006 * scale) + Math.sin(x / 30.0 + time * 1.6) * 2.5;
            if (x == 0) {
                g.moveTo(a.x() + x, y);
            } else {
                g.lineTo(a.x() + x, y);
            }
        }
        g.stroke();

        // a soft shadow where the bank falls into the water
        double shadowDepth = 0.02 * scale;
        g.setFill(new LinearGradient(0, far ? 0 : 1, 0, far ? 1 : 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 25, 40, 0.28)), new Stop(1, Color.rgb(0, 25, 40, 0))));
        g.fillRect(a.x(), far ? b.y() : a.y() - shadowDepth, w, shadowDepth);
    }

    /** The frog's family waits on the far bank, hopping for joy when the level is won. */
    private void drawFamily(GraphicsContext g, PixelMapping map, Pond pond) {
        Image frog = Sprites.get("frog");
        if (frog == null || pond.getFarBankDepth() < 0.05) {
            return;
        }
        boolean won = controller.getLevel().getState() instanceof Won;
        double[][] family = {{0.46, 0.047}, {0.52, 0.056}, {0.575, 0.040}};
        for (int i = 0; i < family.length; i++) {
            double size = family[i][1] * map.scale() * 1.4;
            double speed = won ? 3.6 : 0.8;
            double hopHeight = (won ? 0.020 : 0.004) * map.scale();
            double hop = Math.abs(Math.sin(time * speed + i * 1.3)) * hopHeight;
            PixelMapping.Point p = map.toPixels(new Vec2(family[i][0], pond.getFarBankDepth() * 0.52));
            Draw.shadow(g, p.x(), p.y() + size * 0.3, size * 0.7, size * 0.25, 0.22);
            Draw.sprite(g, frog, p.x(), p.y() - hop, size, size, 180 + Easing.wobble(time, 0.3, i, 6), 1);
        }
    }

    private void drawRipples(GraphicsContext g, PixelMapping map, Pond pond) {
        double maxRadius = Balance.RIPPLE_GROWTH_PER_TURN * Balance.RIPPLE_LIFETIME_TURNS;
        double grow = Easing.outCubic((time - turnClock) / RIPPLE_GROW_SECONDS);
        for (Ripple ripple : pond.ripples()) {
            PixelMapping.Point c = map.toPixels(ripple.getSource());
            double radius = Easing.lerp(ripple.getPreviousRadius(), ripple.getRadius(), grow);
            if (radius <= 0) {
                continue;
            }
            double life = Easing.clamp01(ripple.getRadius() / maxRadius);
            double alpha = 0.9 * (1 - 0.65 * life);
            double r = radius * map.scale();
            g.setFill(Color.rgb(255, 255, 255, 0.06 * (1 - life)));
            g.fillOval(c.x() - r, c.y() - r, 2 * r, 2 * r);
            double[] scales = {1.0, 0.78, 0.56};
            for (int i = 0; i < scales.length; i++) {
                double rr = r * scales[i];
                g.setStroke(Color.rgb(230, 248, 255, alpha * (1 - i * 0.28)));
                g.setLineWidth(Math.max(1.5, map.scale() * (0.0045 - i * 0.0012)));
                g.strokeOval(c.x() - rr, c.y() - rr, 2 * rr, 2 * rr);
            }
        }
    }

    /** The frog's reach, the chosen target and the throw preview. */
    private void drawRangeAndPreview(GraphicsContext g, PixelMapping map, Pond pond) {
        Frog frog = pond.getFrog();
        Motion frogMotion = motionOf(frog, true);
        PixelMapping.Point from = map.toPixels(new Vec2(frogMotion.x(time), frogMotion.y(time)));
        FxInputHandler.Pending pending = input.pending();
        double pulse = 0.5 + 0.5 * Math.sin(time * 4);

        if (input.choosingMove()) {
            MoveMode mode = input.moveMode();
            double reach = mode.maxDistance(frog) * map.scale();
            g.setFill(Color.rgb(255, 255, 255, 0.06));
            g.fillOval(from.x() - reach, from.y() - reach, 2 * reach, 2 * reach);
            g.setStroke(Color.rgb(255, 255, 255, 0.55));
            g.setLineWidth(2);
            g.setLineDashes(10, 8);
            g.setLineDashOffset(-time * 22);
            g.strokeOval(from.x() - reach, from.y() - reach, 2 * reach, 2 * reach);
            g.setLineDashes((double[]) null);
        }

        if (pending.moveTarget() != null) {
            Vec2 target = pending.moveTarget();
            MoveMode mode = input.moveMode();
            boolean ok = mode.isLegal(frog, target, pond) && frog.canAfford(mode, target);
            Color colour = ok ? Color.web("#fff6b0") : Color.web("#ff8a80");
            PixelMapping.Point to = map.toPixels(target);
            g.setStroke(colour);
            g.setLineWidth(3);
            g.setLineDashes(8, 8);
            g.setLineDashOffset(-time * 30);
            g.strokeLine(from.x(), from.y(), to.x(), to.y());
            g.setLineDashes((double[]) null);
            double r = 9 + 3 * pulse;
            g.setLineWidth(3);
            g.strokeOval(to.x() - r, to.y() - r, 2 * r, 2 * r);
            double distance = frog.getPosition().distanceTo(target);
            String text = ok ? String.format("%s %.2f  costs %.1f energy", mode, distance,
                    mode.costFor(distance)) : "Can't " + mode.toString().toLowerCase() + " there";
            drawTag(g, text, to.x(), to.y() - 26 - 3 * pulse, ok);
        }

        // the object about to be thrown: a ghost under the mouse, then pinned to the chosen spot
        if (input.choosingThrow() && pending.throwKind() != null) {
            ThrowableKind kind = pending.throwKind();
            Vec2 spot = pending.throwTarget() != null ? pending.throwTarget() : hover;
            if (spot != null) {
                boolean free = pond.isFree(spot, kind.size());
                PixelMapping.Point p = map.toPixels(spot);
                double d = kind.size() * map.scale();
                g.setStroke(free ? Color.rgb(255, 255, 255, 0.8) : Color.rgb(255, 120, 110, 0.9));
                g.setLineWidth(2);
                g.setLineDashes(7, 7);
                g.setLineDashOffset(-time * 20);
                g.strokeOval(p.x() - d / 2 - 3, p.y() - d / 2 - 3, d + 6, d + 6);
                g.setLineDashes((double[]) null);
                Draw.sprite(g, Sprites.get(kind.name().toLowerCase()), p.x(), p.y(), d, d, 0,
                        free ? 0.45 + 0.25 * pulse : 0.2);
            }
        }
    }

    private void drawTag(GraphicsContext g, String text, double cx, double cy, boolean ok) {
        Font font = Font.font("Segoe UI", FontWeight.BOLD, 14);
        Text measure = new Text(text);
        measure.setFont(font);
        double w = measure.getLayoutBounds().getWidth() + 20;
        double h = 26;
        g.setFill(Color.rgb(10, 30, 44, 0.88));
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, 12, 12);
        g.setFill(ok ? Color.web("#ffffff") : Color.web("#ffb4ab"));
        g.setFont(font);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText(text, cx, cy + 5);
    }

    private void drawElements(GraphicsContext g, PixelMapping map, Pond pond) {
        Set<Element> present = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Element> ordered = new ArrayList<>(pond.elementsInOrder());
        present.addAll(ordered);
        present.add(pond.getFrog());
        motions.keySet().retainAll(present);
        born.keySet().retainAll(present);

        // stable sort: by layer, and top to bottom inside a layer
        ordered.sort(Comparator.comparingInt(FxLevelView::layerOf));
        boolean frogDone = false;
        for (Element element : ordered) {
            if (!frogDone && layerOf(element) > FROG_LAYER) {
                drawFrog(g, map, pond);
                frogDone = true;
            }
            drawElement(g, map, pond, element);
        }
        if (!frogDone) {
            drawFrog(g, map, pond);
        }
    }

    private static int layerOf(Element element) {
        if (element instanceof Bird) {
            return AIR;
        }
        if (element instanceof Fish || element instanceof Turtle) {
            return UNDERWATER;
        }
        if (element instanceof Pickup) {
            return PICKUPS;
        }
        return SURFACE;
    }

    private static double visualScale(String sprite) {
        if (sprite == null) {
            return 1;
        }
        return switch (sprite) {
            case "fly" -> 1.9;
            case "breadcrumb" -> 1.8;
            case "minnow" -> 1.7;
            case "icon_twig", "icon_plank", "icon_log" -> 1.4;
            case "bird" -> 1.4;
            case "fish" -> 1.35;
            case "snake" -> 1.25;
            case "turtle", "reed" -> 1.1;
            default -> 1;
        };
    }

    private void drawElement(GraphicsContext g, PixelMapping map, Pond pond, Element element) {
        Motion motion = motionOf(element, false);
        PixelMapping.Point p = map.toPixels(new Vec2(motion.x(time), motion.y(time)));
        String name = SpriteNames.of(element).orElse(null);
        Image image = name == null ? null : Sprites.get(name);
        double d = element.getSize() * map.scale();
        double phase = (System.identityHashCode(element) % 628) / 100.0;
        double shown = d * visualScale(name);
        double height = image == null ? shown : shown * image.getHeight() / image.getWidth();

        double x = p.x();
        double y = p.y();
        double rotation = 0;
        double alpha = 1;
        double stretch = 1;

        // a new object drops in with a bounce
        double age = time - born.getOrDefault(element, -10.0);
        double drop = age < 0.5 ? 1 - Easing.outBounce(age / 0.5) : 0;

        if (element instanceof FloatingObject) {
            y += Easing.wobble(time, 0.45, phase, d * 0.03) - drop * d * 0.9;
            rotation = Easing.wobble(time, 0.12, phase, 3.5);
            Draw.shadow(g, p.x() + d * 0.05, p.y() + d * 0.12, d * 0.95 * (1 - drop * 0.3),
                    d * 0.7 * (1 - drop * 0.3), 0.20 * (1 - drop * 0.5));
        } else if (element instanceof Reed) {
            rotation = Easing.wobble(time, 0.25, phase, 2.5);
            Draw.shadow(g, p.x() + d * 0.05, p.y() + d * 0.15, d * 0.9, d * 0.6, 0.18);
        } else if (element instanceof Turtle turtle) {
            stretch = 1 + 0.025 * Math.sin(time * 1.8 + phase);
            if (turtle.isAwake()) {
                rotation = Easing.wobble(time, 0.6, phase, 6);
            } else {
                drawSleepyZs(g, p.x(), p.y(), d);
            }
        } else if (element instanceof Fish) {
            rotation = Draw.headingDegrees(motion.x(time), motion.y(time),
                    frogDrawnX(), frogDrawnY()) + Easing.wobble(time, 2.2, phase, 5);
        } else if (element instanceof Snake) {
            rotation = Easing.wobble(time, 0.8, phase, 9);
            Draw.shadow(g, p.x() + d * 0.04, p.y() + d * 0.2, d * 0.9, d * 0.5, 0.2);
        } else if (element instanceof Bird) {
            rotation = Draw.headingDegrees(motion.x(time), motion.y(time),
                    frogDrawnX(), frogDrawnY());
            stretch = 0.85 + 0.15 * Math.abs(Math.sin(time * 9 + phase));
            y += Easing.wobble(time, 0.7, phase, d * 0.08);
            // the bird's shadow slides over the water below it
            Draw.shadow(g, p.x() + d * 0.5, p.y() + d * 0.9, d * 0.8 * stretch, d * 0.4, 0.18);
        } else if (element instanceof Pickup) {
            drawPickupGlow(g, element, p.x(), p.y() + Easing.wobble(time, 0.8, phase, d * 0.15), d, phase);
            y += Easing.wobble(time, 0.8, phase, d * 0.15);
            stretch = 1 + 0.07 * Math.sin(time * 3.2 + phase);
            if (element instanceof Food && "fly".equals(name)) {
                x += Math.sin(time * 7 + phase) * d * 0.25;
                y += Math.cos(time * 9 + phase) * d * 0.25;
                stretch = 0.8 + 0.2 * Math.abs(Math.sin(time * 38 + phase));
            }
        }

        if (image == null) {
            g.setFill(element instanceof Predator ? Color.web("#d64541") : Color.web("#b07a4a"));
            g.fillOval(x - d / 2, y - d / 2, d, d);
            return;
        }
        double scaleIn = 1 + drop * 0.5;
        Draw.sprite(g, image, x, y, shown * stretch * scaleIn, height * scaleIn, rotation, alpha);
    }

    private double frogDrawnX() {
        Motion m = motions.get(lastLevel.getPond().getFrog());
        return m == null ? lastLevel.getPond().getFrog().getPosition().getX() : m.x(time);
    }

    private double frogDrawnY() {
        Motion m = motions.get(lastLevel.getPond().getFrog());
        return m == null ? lastLevel.getPond().getFrog().getPosition().getY() : m.y(time);
    }

    private void drawPickupGlow(GraphicsContext g, Element element, double x, double y, double d,
            double phase) {
        double pulse = 0.5 + 0.5 * Math.sin(time * 3 + phase);
        double r = d * (element instanceof ThrowableIcon ? 1.15 : 1.05) * (0.9 + 0.2 * pulse);
        g.setFill(Color.rgb(255, 244, 170, 0.22 + 0.18 * pulse));
        g.fillOval(x - r, y - r, 2 * r, 2 * r);
        if (element instanceof ThrowableIcon) {
            g.setStroke(Color.rgb(255, 255, 255, 0.55 + 0.3 * pulse));
            g.setLineWidth(2);
            g.setLineDashes(6, 6);
            g.setLineDashOffset(-time * 12);
            g.strokeOval(x - r, y - r, 2 * r, 2 * r);
            g.setLineDashes((double[]) null);
        }
    }

    /** Little "z"s that float up from a sleeping turtle. */
    private void drawSleepyZs(GraphicsContext g, double x, double y, double d) {
        g.setTextAlign(TextAlignment.CENTER);
        for (int i = 0; i < 3; i++) {
            double t = (time * 0.35 + i / 3.0) % 1.0;
            double size = d * (0.22 + 0.22 * t);
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(8, size)));
            g.setFill(Color.rgb(255, 255, 255, Math.sin(Math.PI * t) * 0.9));
            g.fillText("z", x + d * (0.45 + 0.35 * t), y - d * (0.25 + 0.85 * t));
        }
    }

    private void drawFrog(GraphicsContext g, PixelMapping map, Pond pond) {
        Frog frog = pond.getFrog();
        Motion motion = motionOf(frog, true);
        PixelMapping.Point p = map.toPixels(new Vec2(motion.x(time), motion.y(time)));
        double lift = motion.lift(time) * map.scale();
        double size = frog.getSize() * map.scale() * 1.5;
        boolean airborne = motion.lift(time) > 0.0005;
        double breathe = airborne ? 1 : 1 + 0.025 * Math.sin(time * 2.4);
        double squash = motion.squash(time) * breathe;

        // the shadow stays on the ground and shrinks while the frog is in the air
        double shrink = Math.max(0.45, 1 - lift / (size * 2));
        Draw.shadow(g, p.x(), p.y() + size * 0.22, size * 0.75 * shrink, size * 0.34 * shrink, 0.30);
        Draw.sprite(g, Sprites.get("frog"), p.x(), p.y() - lift - size * 0.04, size / squash,
                size * squash, frogAngle, 1);

        double hurtAge = time - hurtTime;
        if (hurtAge < HURT_SECONDS) {
            double flash = 1 - hurtAge / HURT_SECONDS;
            g.setFill(Color.rgb(255, 60, 60, 0.55 * flash));
            g.fillOval(p.x() - size * 0.4, p.y() - lift - size * 0.4, size * 0.8, size * 0.8);
        }
    }

    private void drawOverlays(GraphicsContext g, PixelMapping map, PixelMapping.Point origin,
            double playWidth, double playHeight, Level level) {
        double hurtAge = time - hurtTime;
        if (hurtAge < HURT_SECONDS) {
            g.setFill(Color.rgb(220, 30, 30, 0.30 * (1 - hurtAge / HURT_SECONDS)));
            g.fillRect(origin.x(), origin.y(), playWidth, playHeight);
        }
        // a low-health glow around the edges
        Frog frog = level.getPond().getFrog();
        if (frog.getHealth() <= frog.getRank().maxHealth() * 0.3 && frog.isAlive()) {
            double beat = 0.5 + 0.5 * Math.sin(time * 5);
            g.setStroke(Color.rgb(255, 60, 60, 0.18 + 0.20 * beat));
            g.setLineWidth(10);
            g.strokeRect(origin.x() + 5, origin.y() + 5, playWidth - 10, playHeight - 10);
        }
        drawBanner(g, origin, playWidth, playHeight);
    }

    private void drawBanner(GraphicsContext g, PixelMapping.Point origin, double playWidth,
            double playHeight) {
        double age = time - bannerStart;
        if (banner == null || age < 0 || age > 2.0) {
            return;
        }
        double pop = Easing.outBack(age / 0.4);
        double fade = age < 1.5 ? 1 : 1 - (age - 1.5) / 0.5;
        double fontSize = playWidth * 0.06 * pop;
        if (fontSize < 4) {
            return;
        }
        double cx = origin.x() + playWidth / 2;
        double cy = origin.y() + playHeight * 0.36 - age * 6;
        g.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, fontSize));
        g.setTextAlign(TextAlignment.CENTER);
        g.setLineWidth(Math.max(4, fontSize * 0.14));
        g.setStroke(Color.rgb(16, 34, 46, 0.9 * fade));
        g.strokeText(banner, cx, cy);
        g.setFill(Color.rgb(255, 226, 90, fade));
        g.fillText(banner, cx, cy);
    }

    private PixelMapping mapping() {
        return new PixelMapping(canvas.getWidth(), canvas.getHeight());
    }
}
