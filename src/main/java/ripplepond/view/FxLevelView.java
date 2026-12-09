package ripplepond.view;

import javafx.animation.AnimationTimer;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import ripplepond.controller.GameController;
import ripplepond.model.element.Element;
import ripplepond.model.event.GameEvent;
import ripplepond.model.event.PondListener;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Level;
import ripplepond.model.level.Pond;

/**
 * The level screen (GDD section 5). It puts the parts together and keeps them in step:
 * <ul>
 *   <li>{@link LevelHud} at the top: level, health, energy, rank and turn;</li>
 *   <li>the river in the middle, drawn by {@link RiverRenderer};</li>
 *   <li>{@link ControlPanel} on the right: throw bag, move choice, End turn and Reset;</li>
 *   <li>{@link MessageBar} at the bottom.</li>
 * </ul>
 * The view only reads the model. Every player choice goes through {@link FxInputHandler},
 * which in turn calls the {@link GameController}. The view listens to the level's events
 * to write messages and start splashes, sparkles and other effects.
 * <p>
 * The canvas fills whatever space the window gives it. {@link PixelMapping} fits the 3:2
 * river inside that space, centred, and the margins around it are drawn dark.
 */
final class FxLevelView implements PondListener, TurnFeedback {

    /** Starting canvas size. The canvas then follows the window. */
    static final double CANVAS_WIDTH = 720;
    static final double CANVAS_HEIGHT = 480;

    private final GameController controller;
    private final Runnable onLevelOver;
    private final FxInputHandler input;

    // the parts of the screen
    private final BorderPane root = new BorderPane();
    private final Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
    private final StackPane canvasHolder = new StackPane(canvas);
    private final LevelHud hud = new LevelHud();
    private final ControlPanel controls;
    private final MessageBar messageBar = new MessageBar();

    // the river's animation
    private final MotionTracker tracker = new MotionTracker();
    private final Scenery scenery = new Scenery();
    private final Particles particles = new Particles();
    private final HurtFlash hurt = new HurtFlash();
    private final Banner banner = new Banner();
    private final RiverRenderer river;
    private Level lastLevel;
    private double time;
    private long lastNanos;
    private Vec2 hover;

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
            particles.update(dt);
            tracker.turnFrog(dt);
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
        this.controls = new ControlPanel(input);
        this.river = new RiverRenderer(input, tracker, scenery, particles, hurt, banner);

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
        root.setTop(hud.node());
        root.setCenter(canvasHolder);
        root.setRight(controls.node());
        root.setBottom(messageBar.node());
    }

    /** Returns the screen's root node for the scene. */
    Parent root() {
        return root;
    }

    // ------------------------------------------------------------------ actions

    /** Redraws the level and refreshes the bars, labels and buttons from the model. */
    @Override
    public void refresh() {
        redraw();
        Level level = controller.getLevel();
        if (level != null) {
            hud.update(level, controller.getSession());
            controls.update(level);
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
    @Override
    public void afterTurn() {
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
    @Override
    public void say(String text) {
        messageBar.say(text);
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
                tracker.expectHop(event.getAmount());
                particles.splash(x, y, 0.5, tracker.lastHopSeconds());
            }
            case FROG_HURT -> {
                hurt.hit(time);
                particles.hurt(x, y);
            }
            case FOOD_EATEN, ICON_GATHERED -> particles.sparkles(x, y, 10, tracker.lastHopSeconds());
            case RANK_GAINED -> {
                banner.show("RANK UP!", time);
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

    // ------------------------------------------------------------------ drawing

    /** Starts afresh when a different level has been loaded (first load, reset, next level). */
    private void syncLevel(Level level) {
        if (level == lastLevel) {
            return;
        }
        lastLevel = level;
        int index = controller.getSession().getCurrentIndex();
        messageBar.clear();
        particles.clear();
        hurt.reset();
        tracker.reset(level.getPond(), level.getTurn());
        scenery.rebuild(level.getPond(), index);
        banner.show("Level " + (index + 1), time);
    }

    /** Draws the level at the canvas's current size: dark margins, the river in the middle. */
    private void redraw() {
        Level level = controller.getLevel();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (level == null || width <= 0 || height <= 0) {
            return;
        }
        syncLevel(level);
        tracker.noteTurn(level.getTurn(), time);

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#10222e"));
        g.fillRect(0, 0, width, height);
        river.draw(g, mapping(), level, time, hover);
    }

    private PixelMapping mapping() {
        return new PixelMapping(canvas.getWidth(), canvas.getHeight());
    }
}
