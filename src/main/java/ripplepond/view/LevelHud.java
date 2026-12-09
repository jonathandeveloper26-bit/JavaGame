package ripplepond.view;

import java.util.List;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ripplepond.model.element.Frog;
import ripplepond.model.level.Level;
import ripplepond.model.progress.GameSession;
import ripplepond.model.progress.Rank;

/**
 * The bar across the top of the level screen: which level this is, then the frog's
 * health, energy, rank and the turn count, each as a number and a bar that slides to its
 * new value.
 * <p>
 * The text and the bar fractions are worked out by small static methods with no JavaFX,
 * so they can be unit tested; {@link #update} only puts their results on screen.
 */
final class LevelHud {

    /** From this share of the turn limit on, the turn bar turns to its "late" colour. */
    static final double LATE_SHARE = 0.8;

    private static final double BAR_WIDTH = 190;
    private static final Duration BAR_SLIDE = Duration.millis(380);

    private final Label levelTitle = new Label();
    private final Label levelSub = new Label();
    private final Label healthValue = new Label();
    private final Label energyValue = new Label();
    private final Label xpValue = new Label();
    private final Label turnValue = new Label();
    private final SlidingBar healthBar = new SlidingBar("health");
    private final SlidingBar energyBar = new SlidingBar("energy");
    private final SlidingBar xpBar = new SlidingBar("xp");
    private final SlidingBar turnBar = new SlidingBar("turns");
    private final HBox box;

    /** Builds the bar, empty until the first {@link #update}. */
    LevelHud() {
        levelTitle.getStyleClass().add("hud-title");
        levelSub.getStyleClass().add("hud-sub");
        VBox title = new VBox(1, levelTitle, levelSub);
        title.setAlignment(Pos.CENTER_LEFT);
        title.setMinWidth(110);

        for (Label value : List.of(healthValue, energyValue, xpValue, turnValue)) {
            value.getStyleClass().add("hud-value");
        }
        box = new HBox(26, title,
                statBlock("icon_heart", "Health", healthValue, healthBar),
                statBlock("icon_bolt", "Energy", energyValue, energyBar),
                statBlock("icon_star", "Rank", xpValue, xpBar),
                statBlock("icon_turn", "Turn", turnValue, turnBar));
        box.getStyleClass().add("hud");
        box.setAlignment(Pos.CENTER_LEFT);
    }

    /** Returns the bar, to place on the screen. */
    Node node() {
        return box;
    }

    /**
     * Shows the current state of the level and of the frog.
     *
     * @param level   the level being played
     * @param session the game session, for the level number and the frog's experience
     */
    void update(Level level, GameSession session) {
        Frog frog = level.getPond().getFrog();
        Rank rank = frog.getRank();
        int xp = session.getProgress().getXp();

        levelTitle.setText(levelTitle(session.getCurrentIndex()));
        levelSub.setText(levelSub(session.levelCount()));

        healthValue.setText(healthText(frog.getHealth(), rank.maxHealth()));
        healthBar.slideTo(fraction(frog.getHealth(), rank.maxHealth()));
        energyValue.setText(energyText(frog.getEnergy(), rank.maxEnergy()));
        energyBar.slideTo(fraction(frog.getEnergy(), rank.maxEnergy()));
        xpValue.setText(xpText(rank, xp));
        xpBar.slideTo(xpFraction(rank, xp));
        turnValue.setText(turnText(level.getTurn(), level.getTurnLimit()));
        turnBar.slideTo(fraction(level.getTurn(), level.getTurnLimit()));
        turnBar.setLate(isLate(level.getTurn(), level.getTurnLimit()));
    }

    // ------------------------------------------------------------------ text and fractions

    /**
     * Returns the level heading, numbered from 1 for players.
     *
     * @param index the level's index in the session, from 0
     * @return for example "LEVEL 2"
     */
    static String levelTitle(int index) {
        return "LEVEL " + (index + 1);
    }

    /**
     * Returns the line under the level heading.
     *
     * @param levelCount how many levels the game has
     * @return for example "of 5"
     */
    static String levelSub(int levelCount) {
        return "of " + levelCount;
    }

    /**
     * Returns the health text.
     *
     * @param health    the frog's health
     * @param maxHealth the most health the frog's rank allows
     * @return for example "8 / 10"
     */
    static String healthText(int health, int maxHealth) {
        return health + " / " + maxHealth;
    }

    /**
     * Returns the energy text, rounded to a whole number.
     *
     * @param energy    the frog's energy
     * @param maxEnergy the most energy the frog's rank allows
     * @return for example "16 / 20"
     */
    static String energyText(double energy, int maxEnergy) {
        return String.format("%.0f / %d", energy, maxEnergy);
    }

    /**
     * Returns the rank text: the rank and the XP needed for the next one, or "max" at the
     * top rank.
     *
     * @param rank the frog's rank
     * @param xp   the frog's experience
     * @return for example "Rank 2  80 / 120 XP", or "Rank 5  max"
     */
    static String xpText(Rank rank, int xp) {
        String name = "Rank " + (rank.ordinal() + 1);
        Rank next = nextRank(rank);
        return next == null ? name + "  max" : name + "  " + xp + " / " + next.xpNeeded() + " XP";
    }

    /**
     * Returns how far the frog is from its rank to the next one.
     *
     * @param rank the frog's rank
     * @param xp   the frog's experience
     * @return from 0 (just reached this rank) to 1 (next rank reached, or top rank)
     */
    static double xpFraction(Rank rank, int xp) {
        Rank next = nextRank(rank);
        if (next == null) {
            return 1;
        }
        return fraction(xp - rank.xpNeeded(), next.xpNeeded() - rank.xpNeeded());
    }

    /**
     * Returns the turn text.
     *
     * @param turn  the turns played
     * @param limit the turn limit
     * @return for example "3 / 25"
     */
    static String turnText(int turn, int limit) {
        return turn + " / " + limit;
    }

    /**
     * Says whether the level is near its turn limit.
     *
     * @param turn  the turns played
     * @param limit the turn limit
     * @return {@code true} from {@link #LATE_SHARE} of the limit on
     */
    static boolean isLate(int turn, int limit) {
        return turn >= LATE_SHARE * limit;
    }

    /**
     * Returns {@code value / max}, kept between 0 and 1, for a bar.
     *
     * @param value the amount
     * @param max   the amount that fills the bar
     * @return the share of the bar to fill
     */
    static double fraction(double value, double max) {
        return Math.max(0, Math.min(1, value / max));
    }

    private static Rank nextRank(Rank rank) {
        Rank[] ranks = Rank.values();
        return rank.ordinal() + 1 < ranks.length ? ranks[rank.ordinal() + 1] : null;
    }

    // ------------------------------------------------------------------ widgets

    private static VBox statBlock(String icon, String name, Label value, SlidingBar bar) {
        Label label = new Label(name);
        label.getStyleClass().add("hud-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(7, Fx.picture(icon, 24), label, spacer, value);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox block = new VBox(5, top, bar.bar);
        block.setPrefWidth(BAR_WIDTH);
        HBox.setHgrow(block, Priority.SOMETIMES);
        return block;
    }

    /** A progress bar that slides to each new value instead of jumping. */
    private static final class SlidingBar {

        private final ProgressBar bar = new ProgressBar(0);
        private Timeline running;

        SlidingBar(String style) {
            bar.getStyleClass().add(style);
            bar.setPrefWidth(BAR_WIDTH);
        }

        /** Slides to {@code target}, first stopping a slide that is still running. */
        void slideTo(double target) {
            if (running != null) {
                running.stop();
            }
            running = new Timeline(new KeyFrame(BAR_SLIDE,
                    new KeyValue(bar.progressProperty(), target, Interpolator.EASE_BOTH)));
            running.play();
        }

        /** Gives the bar its "late" colour, or takes it away. */
        void setLate(boolean late) {
            bar.getStyleClass().remove("late");
            if (late) {
                bar.getStyleClass().add("late");
            }
        }
    }
}
