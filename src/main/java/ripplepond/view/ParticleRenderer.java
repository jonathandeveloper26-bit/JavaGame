package ripplepond.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Draws the particles of a {@link Particles} system onto a canvas. The maths lives in
 * {@link Particles}; this class only turns particles into pixels.
 */
final class ParticleRenderer {

    private ParticleRenderer() {
    }

    /**
     * Draws every started particle.
     *
     * @param g       the canvas to draw on
     * @param system  the particles
     * @param originX the pixel x of play-area position 0
     * @param originY the pixel y of play-area position 0
     * @param scale   pixels per play-area width
     */
    static void draw(GraphicsContext g, Particles system, double originX, double originY, double scale) {
        Image sparkle = Sprites.get("sparkle");
        Image bubble = Sprites.get("bubble");
        for (Particles.Particle p : system.all()) {
            if (!p.isActive()) {
                continue;
            }
            double x = originX + p.x * scale;
            double y = originY + p.y * scale;
            double alpha = p.alpha();
            switch (p.kind) {
                case DROPLET -> {
                    g.setFill(Fx.rgb(p.colour, alpha));
                    double d = p.size * scale;
                    g.fillOval(x - d / 2, y - d / 2, d, d);
                }
                case SPARKLE -> {
                    double twinkle = 0.6 + 0.4 * Math.sin(p.age * 18 + p.spin);
                    double d = p.size * scale * 2.4 * twinkle;
                    Draw.sprite(g, sparkle, x, y, d, d, Math.toDegrees(p.spin) * 0.3, alpha);
                }
                case BUBBLE -> {
                    double d = p.size * scale * 2;
                    Draw.sprite(g, bubble, x, y, d, d, 0, alpha * 0.9);
                }
                case CONFETTI -> {
                    g.save();
                    g.translate(x, y);
                    g.rotate(Math.toDegrees(p.spin));
                    g.setFill(Fx.rgb(p.colour, alpha));
                    double w = p.size * scale;
                    // Squashing the height as it spins makes the scrap look like it tumbles.
                    g.fillRect(-w / 2, -w / 4 * Math.abs(Math.cos(p.age * 7 + p.spin)) - 1, w,
                            w / 2 * Math.abs(Math.cos(p.age * 7 + p.spin)) + 2);
                    g.restore();
                }
                case RING -> {
                    double radius = (p.size / 2 + p.growth * Easing.outCubic(p.progress())) * scale;
                    g.setStroke(Color.web("#e6f8ff", Math.max(0, (1 - p.progress()) * 0.85)));
                    g.setLineWidth(Math.max(1.5, scale * 0.004));
                    g.strokeOval(x - radius, y - radius * 0.92, radius * 2, radius * 1.84);
                }
            }
        }
    }
}
