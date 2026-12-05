package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ParticlesTest {

    private static long count(Particles system, Particles.Kind kind) {
        return system.all().stream().filter(p -> p.kind == kind).count();
    }

    @Test
    void startsEmpty() {
        assertEquals(0, new Particles().size());
    }

    @Test
    void aSplashMakesOneRingAndSomeDroplets() {
        Particles system = new Particles();
        system.splash(0.5, 0.3, 1, 0);
        assertEquals(1, count(system, Particles.Kind.RING));
        assertTrue(count(system, Particles.Kind.DROPLET) >= 6);
    }

    @Test
    void aBiggerSplashHasMoreDroplets() {
        Particles small = new Particles();
        small.splash(0, 0, 0.7, 0);
        Particles big = new Particles();
        big.splash(0, 0, 2, 0);
        assertTrue(count(big, Particles.Kind.DROPLET) > count(small, Particles.Kind.DROPLET));
    }

    @Test
    void dropletsFlyUpThenFallBack() {
        Particles system = new Particles();
        system.splash(0.5, 0.5, 1, 0);
        Particles.Particle drop = system.all().stream()
                .filter(p -> p.kind == Particles.Kind.DROPLET).findFirst().orElseThrow();
        double startY = drop.y;
        double highest = startY;
        for (int i = 0; i < 20; i++) {
            system.update(0.02);
            highest = Math.min(highest, drop.y);
        }
        assertTrue(highest < startY, "a droplet rises first (y gets smaller going up)");
        for (int i = 0; i < 20; i++) {
            system.update(0.02);
        }
        assertTrue(drop.vy > 0, "gravity eventually pulls it back down");
    }

    @Test
    void particlesAreRemovedWhenTheirLifeIsOver() {
        Particles system = new Particles();
        system.sparkles(0.5, 0.5, 5, 0);
        assertEquals(5, system.size());
        system.update(5);
        assertEquals(0, system.size());
    }

    @Test
    void aDelayedParticleWaitsBeforeItMovesOrAges() {
        Particles system = new Particles();
        system.sparkles(0.5, 0.5, 1, 1.0);
        Particles.Particle p = system.all().get(0);
        assertFalse(p.isActive());
        system.update(0.6);
        assertFalse(p.isActive());
        assertEquals(0, p.age, 1e-9);
        system.update(0.6);
        assertTrue(p.isActive());
        assertEquals(0.2, p.age, 1e-6, "only the time after the delay counts as age");
    }

    @Test
    void aDelayedParticleNeverFinishesBeforeItStarts() {
        Particles system = new Particles();
        system.sparkles(0.5, 0.5, 3, 2.0);
        system.update(1.5);
        assertEquals(3, system.size());
    }

    @Test
    void negativeTimeStepsAreIgnored() {
        Particles system = new Particles();
        system.sparkles(0.5, 0.5, 1, 0);
        Particles.Particle p = system.all().get(0);
        double x = p.x;
        system.update(-1);
        assertEquals(x, p.x, 1e-12);
        assertEquals(0, p.age, 1e-12);
    }

    @Test
    void alphaFadesOutOverTheEndOfALife() {
        Particles system = new Particles();
        system.bubbles(0.5, 0.5, 1);
        Particles.Particle p = system.all().get(0);
        system.update(0.01);
        assertEquals(1, p.alpha(), 1e-9);
        system.update(p.life * 0.9);
        assertTrue(p.alpha() < 0.5);
    }

    @Test
    void confettiStartsAboveTheScreenAndFallsDown() {
        Particles system = new Particles();
        system.confetti(1.0, 20);
        assertEquals(20, count(system, Particles.Kind.CONFETTI));
        for (Particles.Particle p : system.all()) {
            assertTrue(p.y < 0, "confetti starts above the top edge");
        }
    }

    @Test
    void hurtMakesRedDroplets() {
        Particles system = new Particles();
        system.hurt(0.5, 0.5);
        assertTrue(count(system, Particles.Kind.DROPLET) > 0);
        assertEquals(0xff6b6b, system.all().get(0).colour);
    }

    @Test
    void clearRemovesEverything() {
        Particles system = new Particles();
        system.splash(0, 0, 1, 0);
        system.confetti(1, 10);
        system.clear();
        assertEquals(0, system.size());
    }

    @Test
    void theSameCallsAlwaysGiveTheSameEffects() {
        Particles a = new Particles();
        Particles b = new Particles();
        a.splash(0.3, 0.3, 1, 0);
        b.splash(0.3, 0.3, 1, 0);
        for (int i = 0; i < a.size(); i++) {
            assertEquals(a.all().get(i).vx, b.all().get(i).vx, 0);
            assertEquals(a.all().get(i).vy, b.all().get(i).vy, 0);
        }
    }

    @Test
    void ringGrowsWhileItFades() {
        Particles system = new Particles();
        system.ring(0.5, 0.5, 0.05, 0);
        Particles.Particle ring = system.all().get(0);
        assertEquals(Particles.Kind.RING, ring.kind);
        assertTrue(ring.growth > 0);
        system.update(ring.life * 0.9);
        assertTrue(ring.alpha() < 1);
    }
}
