package ripplepond.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * The living pond behind the menus: shimmering water, drifting lily pads and leaves,
 * rising bubbles, buzzing flies, and a little frog that hops from pad to pad making
 * splashes. It is drawn on one canvas and runs only while it is on screen.
 * <p>
 * Positions use play-area widths like the rest of the game: x runs 0 to 1 across the
 * window, and y is measured in the same unit, so the picture never stretches.
 */
final class Backdrop extends Pane {

    /** A lily pad that sways gently around its home spot. */
    private static final class Pad {
        final double homeX;
        /** Where the pad sits in the water, from 0 (top) to 1 (the shore). */
        final double homeFraction;
        final double size;
        final double phase;
        double x;
        double y;
        double dipStart = -10;

        Pad(double homeX, double homeFraction, double size, double phase) {
            this.homeX = homeX;
            this.homeFraction = homeFraction;
            this.size = size;
            this.phase = phase;
            this.x = homeX;
        }
    }

    /** A fly that zips around a point on a looping path. */
    private record Fly(double cx, double cy, double ax, double ay, double w1, double w2, double p1,
            double p2) {

        double x(double t) {
            return cx + ax * Math.sin(w1 * t + p1);
        }

        /** The y position, where {@code water} is the height of the water. */
        double y(double t, double water) {
            return (cy + ay * Math.sin(w2 * t + p2)) * water;
        }
    }

    /** A scenery item on the shore. */
    private record Decor(String sprite, double x, double yFraction, double size, double phase) {
    }

    private static final double HOP_SECONDS = 0.55;

    private final Canvas canvas = new Canvas();
    private final Particles particles = new Particles();
    private final Random random = new Random(11);
    private final List<Pad> pads = new ArrayList<>();
    private final List<Fly> flies = new ArrayList<>();
    private final List<Decor> decor = new ArrayList<>();
    private final boolean withFrog;
    private final double dim;

    private double time;
    /** Window height divided by width, so the y positions can follow the window's shape. */
    private double aspect = 2.0 / 3.0;
    private long lastNanos;
    private double nextBubble = 0.8;
    private double nextSparkle = 1.5;

    private int frogPad;
    private int targetPad = -1;
    private Motion hop;
    private double sitUntil = 1.0;
    private double frogHeading;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastNanos == 0) {
                lastNanos = now;
            }
            double dt = Math.min(0.05, (now - lastNanos) / 1e9);
            lastNanos = now;
            time += dt;
            update(dt);
            draw();
        }
    };

    /**
     * Creates the pond.
     *
     * @param withFrog whether the little frog hops around (the title screen has it)
     * @param dim      how much to darken the picture, 0 (not at all) to 0.7 (very dark)
     */
    Backdrop(boolean withFrog, double dim) {
        this.withFrog = withFrog;
        this.dim = Math.max(0, Math.min(0.7, dim));
        setMouseTransparent(true);
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        // x across the window; the second number is how far down the water (0 top, 1 shore)
        double[][] padSpots = {
                {0.10, 0.22, 0.12}, {0.27, 0.42, 0.10}, {0.46, 0.24, 0.13}, {0.64, 0.44, 0.11},
                {0.84, 0.26, 0.12}, {0.18, 0.70, 0.09}, {0.40, 0.62, 0.10}, {0.58, 0.78, 0.09},
                {0.78, 0.66, 0.11}, {0.94, 0.52, 0.08}};
        for (int i = 0; i < padSpots.length; i++) {
            pads.add(new Pad(padSpots[i][0], padSpots[i][1], padSpots[i][2], i * 1.7));
        }
        frogPad = 2;
        frogHeading = 0;

        for (int i = 0; i < 4; i++) {
            flies.add(new Fly(0.15 + random.nextDouble() * 0.7, 0.2 + random.nextDouble() * 0.5,
                    0.05 + random.nextDouble() * 0.06, 0.06 + random.nextDouble() * 0.08,
                    0.9 + random.nextDouble() * 0.8, 1.3 + random.nextDouble() * 0.9,
                    random.nextDouble() * 6, random.nextDouble() * 6));
        }

        String[] kinds = {"bush", "rock", "flower_pink", "grass", "flower_white", "grass",
                "flower_yellow", "bush", "rock", "grass", "flower_pink", "grass", "bush",
                "flower_white", "grass", "flower_yellow"};
        double[] sizes = {0.095, 0.060, 0.040, 0.045, 0.040, 0.045, 0.040, 0.090, 0.055, 0.045,
                0.040, 0.045, 0.100, 0.040, 0.045, 0.040};
        for (int i = 0; i < kinds.length; i++) {
            decor.add(new Decor(kinds[i], 0.03 + 0.062 * i + random.nextDouble() * 0.02,
                    0.30 + random.nextDouble() * 0.55, sizes[i], random.nextDouble() * 6));
        }

        Fx.whileShown(this, () -> {
            lastNanos = 0;
            timer.start();
        }, timer::stop);
    }

    // ------------------------------------------------------------------ simulation

    /** The height of the water in play-area widths: the window's height minus the shore. */
    private double waterHeight() {
        double depth = Math.min(aspect * 0.28, 0.14);
        return aspect - depth;
    }

    private void update(double dt) {
        if (canvas.getWidth() > 0 && canvas.getHeight() > 0) {
            aspect = canvas.getHeight() / canvas.getWidth();
        }
        double water = waterHeight();
        for (Pad pad : pads) {
            pad.x = pad.homeX + Math.sin(time * 0.35 + pad.phase) * 0.012;
            pad.y = (0.08 + pad.homeFraction * 0.80) * water + Math.cos(time * 0.27 + pad.phase) * 0.008;
        }
        if (withFrog) {
            updateFrog();
        }

        nextBubble -= dt;
        if (nextBubble <= 0) {
            nextBubble = 1.2 + random.nextDouble() * 2.0;
            particles.bubbles(random.nextDouble(), water * (0.5 + random.nextDouble() * 0.4), 3);
        }
        nextSparkle -= dt;
        if (nextSparkle <= 0) {
            nextSparkle = 1.5 + random.nextDouble() * 2.0;
            particles.sparkles(random.nextDouble(), water * (0.05 + random.nextDouble() * 0.6), 2, 0);
        }
        particles.update(dt);
    }

    private void updateFrog() {
        if (hop != null) {
            if (hop.isDone(time)) {
                Pad landed = pads.get(targetPad);
                frogPad = targetPad;
                targetPad = -1;
                hop = null;
                landed.dipStart = time;
                particles.splash(landed.x, landed.y, 0.7, 0);
                sitUntil = time + 1.1 + random.nextDouble() * 1.4;
            }
            return;
        }
        if (time < sitUntil) {
            return;
        }
        Pad from = pads.get(frogPad);
        List<Integer> options = new ArrayList<>();
        for (int i = 0; i < pads.size(); i++) {
            double d = Math.hypot(pads.get(i).x - from.x, pads.get(i).y - from.y);
            if (i != frogPad && d > 0.08 && d < 0.28) {
                options.add(i);
            }
        }
        if (options.isEmpty()) {
            sitUntil = time + 0.5;
            return;
        }
        targetPad = options.get(random.nextInt(options.size()));
        Pad to = pads.get(targetPad);
        hop = new Motion(from.x, from.y, to.x, to.y, time, HOP_SECONDS, 0.07);
        frogHeading = Draw.headingDegrees(from.x, from.y, to.x, to.y);
    }

    // ------------------------------------------------------------------ drawing

    private void draw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        GraphicsContext g = canvas.getGraphicsContext2D();
        drawWater(g, w, h);
        drawShore(g, w, h);
        drawPads(g, w);
        if (withFrog) {
            drawFrog(g, w);
        }
        drawFlies(g, w);
        ParticleRenderer.draw(g, particles, 0, 0, w);
        drawVignette(g, w, h);
    }

    private void drawWater(GraphicsContext g, double w, double h) {
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#37a6c8")), new Stop(1, Color.web("#15425d"))));
        g.fillRect(0, 0, w, h);

        // slanting beams of light
        for (int i = 0; i < 3; i++) {
            double x0 = w * (0.05 + 0.32 * i) + Math.sin(time * 0.2 + i * 2) * w * 0.03;
            g.setFill(Color.rgb(255, 255, 255, 0.045 + 0.02 * Math.sin(time * 0.5 + i)));
            g.fillPolygon(new double[] {x0, x0 + w * 0.12, x0 + w * 0.46, x0 + w * 0.26},
                    new double[] {0, 0, h, h}, 4);
        }

        // moving wave lines
        g.setLineWidth(2);
        for (int row = 0; row < 2; row++) {
            g.setStroke(Color.rgb(255, 255, 255, row == 0 ? 0.07 : 0.05));
            for (double y = 14 + row * 12; y < h; y += 26) {
                g.beginPath();
                for (double x = 0; x <= w; x += 8) {
                    double dy = Math.sin(x / 46.0 + time * (row == 0 ? 1.1 : -0.8) + y / 28.0) * 3.5;
                    if (x == 0) {
                        g.moveTo(x, y + dy);
                    } else {
                        g.lineTo(x, y + dy);
                    }
                }
                g.stroke();
            }
        }

        // glints of sunlight
        Image glint = Sprites.get("glint");
        for (int i = 0; i < 9; i++) {
            double gx = ((i * 0.137 + 0.08) % 1.0) * w + Math.sin(time * 0.12 + i) * w * 0.03;
            double gy = (0.06 + ((i * 0.211) % 0.7)) * h;
            double a = 0.35 + 0.35 * Math.sin(time * 0.6 + i * 1.9);
            Draw.sprite(g, glint, gx, gy, w * 0.13, w * 0.065, 0, a);
        }
    }

    private void drawShore(GraphicsContext g, double w, double h) {
        double depth = Math.min(h * 0.28, w * 0.14);
        double top = h - depth;
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8fc95a")), new Stop(1, Color.web("#6fa842"))));
        g.fillRect(0, top, w, depth);
        // mown stripes, like lanes of grass
        g.setFill(Color.rgb(255, 255, 255, 0.07));
        double stripe = Math.max(10, depth / 6);
        for (double y = top + stripe; y < h; y += stripe * 2) {
            g.fillRect(0, y, w, stripe);
        }
        // sand and foam where the grass meets the water
        g.setFill(Color.web("#ead7a0"));
        g.fillRect(0, top - 6, w, 8);
        g.setStroke(Color.rgb(255, 255, 255, 0.75));
        g.setLineWidth(3);
        g.beginPath();
        for (double x = 0; x <= w; x += 8) {
            double y = top - 9 + Math.sin(x / 34.0 + time * 1.6) * 3;
            if (x == 0) {
                g.moveTo(x, y);
            } else {
                g.lineTo(x, y);
            }
        }
        g.stroke();

        for (Decor d : decor) {
            Image image = Sprites.get(d.sprite());
            if (image == null) {
                continue;
            }
            double cx = d.x() * w;
            double cy = top + depth * d.yFraction();
            double size = d.size() * w;
            double sway = d.sprite().startsWith("flower") || d.sprite().equals("grass")
                    ? Easing.wobble(time, 0.35, d.phase(), 4) : 0;
            Draw.sprite(g, image, cx, cy, size, size * image.getHeight() / image.getWidth(), sway, 1);
        }
    }

    private void drawPads(GraphicsContext g, double w) {
        Image pad = Sprites.get("lilypad");
        for (Pad p : pads) {
            double dip = Math.max(0, 1 - (time - p.dipStart) / 0.45);
            double squash = 1 - 0.07 * Math.sin(dip * Math.PI);
            double size = p.size * w * squash;
            double cx = p.x * w;
            double cy = p.y * w;
            Draw.shadow(g, cx + size * 0.04, cy + size * 0.08, size * 0.95, size * 0.8, 0.22);
            Draw.sprite(g, pad, cx, cy, size, size, Easing.wobble(time, 0.06, p.phase, 8), 1);
        }
    }

    private void drawFrog(GraphicsContext g, double w) {
        Image frog = Sprites.get("frog");
        double x;
        double y;
        double lift = 0;
        double squash = 1;
        if (hop != null) {
            x = hop.x(time);
            y = hop.y(time);
            lift = hop.lift(time);
            squash = hop.squash(time);
        } else {
            Pad pad = pads.get(frogPad);
            x = pad.x;
            y = pad.y;
            squash = 1 + 0.025 * Math.sin(time * 2.4); // breathing
        }
        double size = 0.075 * w;
        // shadow stays on the pad while the frog is in the air
        Draw.shadow(g, x * w, y * w + size * 0.18, size * (0.7 - lift * 2), size * 0.38, 0.28);
        double heading = frogHeading + (hop == null ? Easing.wobble(time, 0.2, 0, 4) : 0);
        Draw.sprite(g, frog, x * w, (y - lift) * w - size * 0.05, size / squash, size * squash,
                heading, 1);
    }

    private void drawFlies(GraphicsContext g, double w) {
        Image fly = Sprites.get("fly");
        double water = waterHeight();
        for (Fly f : flies) {
            double x = f.x(time);
            double y = f.y(time, water);
            double heading = Draw.headingDegrees(x, y, f.x(time + 0.03), f.y(time + 0.03, water));
            double flutter = 0.8 + 0.2 * Math.abs(Math.sin(time * 38 + f.p1()));
            double size = 0.034 * w;
            Draw.shadow(g, x * w, y * w + size * 1.6, size * 0.8, size * 0.3, 0.12);
            Draw.sprite(g, fly, x * w, y * w, size * flutter, size, heading, 1);
        }
    }

    private void drawVignette(GraphicsContext g, double w, double h) {
        g.setFill(new RadialGradient(0, 0, w / 2, h / 2, Math.max(w, h) * 0.75, false,
                CycleMethod.NO_CYCLE, new Stop(0.55, Color.rgb(0, 12, 24, 0)),
                new Stop(1, Color.rgb(0, 12, 24, 0.42))));
        g.fillRect(0, 0, w, h);
        if (dim > 0) {
            g.setFill(Color.rgb(8, 14, 28, dim));
            g.fillRect(0, 0, w, h);
        }
    }
}
