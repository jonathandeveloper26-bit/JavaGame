package ripplepond.view;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;

/** A see-through layer that rains confetti and sparkles for a while, for winning. */
final class ConfettiLayer extends Pane {

    private final Canvas canvas = new Canvas();
    private final Particles particles = new Particles();
    private long lastNanos;
    private double nextBurst;
    private double elapsed;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastNanos == 0) {
                lastNanos = now;
            }
            double dt = Math.min(0.05, (now - lastNanos) / 1e9);
            lastNanos = now;
            elapsed += dt;
            nextBurst -= dt;
            if (nextBurst <= 0 && elapsed < 6) {
                nextBurst = 1.3;
                particles.confetti(1.0, 30);
            }
            particles.update(dt);
            draw();
        }
    };

    ConfettiLayer() {
        setMouseTransparent(true);
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        Fx.whileShown(this, () -> {
            lastNanos = 0;
            timer.start();
        }, timer::stop);
    }

    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        ParticleRenderer.draw(g, particles, 0, 0, canvas.getWidth());
    }
}
