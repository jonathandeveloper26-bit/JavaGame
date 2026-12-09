package ripplepond.view;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.level.Pond;

/**
 * The river's setting, which has no effect on the game: the water with its glints and
 * waves, the two grassy banks with flowers, grass, rocks and bushes, and the frog's
 * family waiting on the far bank.
 * <p>
 * Where the flowers and grass go is worked out by {@link #scatter}, which needs no JavaFX
 * and is unit tested. Each level always gets the same scenery.
 */
final class Scenery {

    /**
     * One flower, tuft of grass, rock or bush on a bank.
     *
     * @param sprite its picture
     * @param x      where it is, in play-area units
     * @param y      where it is, in play-area units
     * @param size   how wide it is, in play-area units
     * @param phase  where it starts in its sway, so that flowers do not sway in step
     */
    record Decor(String sprite, double x, double y, double size, double phase) {

        /** Flowers and grass sway in the wind; rocks and bushes do not. */
        boolean sways() {
            return sprite.startsWith("flower") || sprite.equals("grass");
        }
    }

    /** How close to the frog nothing is put, so that the frog is never hidden. */
    static final double CLEAR_AROUND_FROG = 0.07;

    /** How far either side of the middle of the far bank nothing is put, for the family. */
    static final double CLEAR_FOR_FAMILY = 0.12;

    private static final String[] KINDS = {"grass", "flower_pink", "grass", "flower_white", "rock",
        "grass", "flower_yellow", "bush", "grass", "flower_pink"};
    private static final int TRIES_PER_BANK = 26;

    /** The family on the far bank: where each one sits across the bank, and its size. */
    private static final double[][] FAMILY = {{0.46, 0.047}, {0.52, 0.056}, {0.575, 0.040}};

    private List<Decor> decor = List.of();

    /**
     * Works out the scenery of a level, the same way every time.
     *
     * @param pond       the level's pond, for the banks and where the frog starts
     * @param levelIndex the level's number, from 0, so each level looks a bit different
     * @return the scenery, from the top of the screen down
     */
    static List<Decor> scatter(Pond pond, int levelIndex) {
        List<Decor> result = new ArrayList<>();
        Random random = new Random(1000L + levelIndex);
        Vec2 frogAt = pond.getFrog().getPosition();
        scatterOnBank(result, random, 0, pond.getFarBankDepth(), frogAt, true);
        scatterOnBank(result, random, Pond.HEIGHT - pond.getStartBankDepth(), Pond.HEIGHT, frogAt,
                false);
        result.sort(Comparator.comparingDouble(Decor::y));
        return result;
    }

    private static void scatterOnBank(List<Decor> result, Random random, double top, double bottom,
            Vec2 frogAt, boolean far) {
        double depth = bottom - top;
        if (depth < 0.03) {
            return;
        }
        for (int i = 0; i < TRIES_PER_BANK; i++) {
            String kind = KINDS[random.nextInt(KINDS.length)];
            if (kind.equals("bush") && depth < 0.085) {
                kind = "grass"; // a bush does not fit on a narrow bank
            }
            double size = switch (kind) {
                case "bush" -> 0.065;
                case "rock" -> 0.038;
                case "grass" -> 0.032;
                default -> 0.028;
            };
            double x = 0.02 + random.nextDouble() * 0.96;
            double y = top + depth * (0.30 + random.nextDouble() * 0.55);
            boolean nearFrog = Math.hypot(x - frogAt.getX(), y - frogAt.getY()) < CLEAR_AROUND_FROG;
            boolean nearFamily = far && Math.abs(x - 0.5) < CLEAR_FOR_FAMILY;
            if (!nearFrog && !nearFamily) {
                result.add(new Decor(kind, x, y, size, random.nextDouble() * 6));
            }
        }
    }

    /**
     * Sets up the scenery for a new level.
     *
     * @param pond       the level's pond
     * @param levelIndex the level's number, from 0
     */
    void rebuild(Pond pond, int levelIndex) {
        decor = scatter(pond, levelIndex);
    }

    /**
     * Draws the water: a deep blue fade, drifting glints of light and moving wave lines.
     *
     * @param g      where the river is drawn
     * @param x      the left edge of the river, in pixels
     * @param y      the top edge of the river, in pixels
     * @param width  the river's width, in pixels
     * @param height the river's height, in pixels
     * @param time   the animation clock, in seconds
     */
    void drawWater(GraphicsContext g, double x, double y, double width, double height, double time) {
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2f93b5")), new Stop(1, Color.web("#1b4a68"))));
        g.fillRect(x, y, width, height);

        Image glint = Sprites.get("glint");
        for (int i = 0; i < 8; i++) {
            double gx = x + (((i * 0.131 + 0.07) % 1.0) * width + Math.sin(time * 0.15 + i) * width * 0.02);
            double gy = y + (0.1 + ((i * 0.193) % 0.8)) * height;
            double alpha = 0.3 + 0.3 * Math.sin(time * 0.7 + i * 1.7);
            Draw.sprite(g, glint, gx, gy, width * 0.12, width * 0.06, 0, alpha);
        }

        g.setLineWidth(2);
        for (int row = 0; row < 2; row++) {
            g.setStroke(Color.rgb(255, 255, 255, row == 0 ? 0.08 : 0.05));
            for (double wy = 12 + row * 10; wy < height; wy += 24) {
                g.beginPath();
                for (double wx = 0; wx <= width; wx += 6) {
                    double dy = Math.sin(wx / 40.0 + time * (row == 0 ? 1.4 : -1.0) + wy / 30.0) * 3;
                    if (wx == 0) {
                        g.moveTo(x + wx, y + wy + dy);
                    } else {
                        g.lineTo(x + wx, y + wy + dy);
                    }
                }
                g.stroke();
            }
        }
    }

    /**
     * Draws both banks, the scenery on them and the frog's family.
     *
     * @param g    where the river is drawn
     * @param map  how play-area units turn into pixels
     * @param pond the pond, for the banks' depths
     * @param won  {@code true} once the level is won, so the family hops for joy
     * @param time the animation clock, in seconds
     */
    void drawBanks(GraphicsContext g, PixelMapping map, Pond pond, boolean won, double time) {
        drawBank(g, map, 0, pond.getFarBankDepth(), true, time);
        drawBank(g, map, Pond.HEIGHT - pond.getStartBankDepth(), Pond.HEIGHT, false, time);

        for (Decor d : decor) {
            Image image = Sprites.get(d.sprite());
            if (image == null) {
                continue;
            }
            PixelMapping.Point p = map.toPixels(new Vec2(d.x(), d.y()));
            double w = d.size() * map.scale();
            double sway = d.sways() ? Easing.wobble(time, 0.35, d.phase(), 4) : 0;
            Draw.sprite(g, image, p.x(), p.y(), w, w * image.getHeight() / image.getWidth(), sway, 1);
        }
        drawFamily(g, map, pond, won, time);
    }

    private static void drawBank(GraphicsContext g, PixelMapping map, double top, double bottom,
            boolean far, double time) {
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
    private static void drawFamily(GraphicsContext g, PixelMapping map, Pond pond, boolean won,
            double time) {
        Image frog = Sprites.get("frog");
        if (frog == null || pond.getFarBankDepth() < 0.05) {
            return;
        }
        for (int i = 0; i < FAMILY.length; i++) {
            double size = FAMILY[i][1] * map.scale() * 1.4;
            double speed = won ? 3.6 : 0.8;
            double hopHeight = (won ? 0.020 : 0.004) * map.scale();
            double hop = Math.abs(Math.sin(time * speed + i * 1.3)) * hopHeight;
            PixelMapping.Point p = map.toPixels(new Vec2(FAMILY[i][0], pond.getFarBankDepth() * 0.52));
            Draw.shadow(g, p.x(), p.y() + size * 0.3, size * 0.7, size * 0.25, 0.22);
            Draw.sprite(g, frog, p.x(), p.y() - hop, size, size, 180 + Easing.wobble(time, 0.3, i, 6), 1);
        }
    }
}
