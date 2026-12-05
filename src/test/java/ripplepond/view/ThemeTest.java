package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ThemeTest {

    private static String css() throws IOException {
        try (InputStream in = FxApp.class.getResourceAsStream(FxApp.THEME)) {
            assertNotNull(in, "the theme stylesheet is missing: " + FxApp.THEME);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void theStylesheetDefinesEveryStyleClassTheScreensUse() throws IOException {
        String css = css();
        for (String selector : new String[] {".menu-root", ".level-root", ".heading", ".menu-card",
                ".stat-row", ".game-button", ".game-button.green", ".game-button.blue",
                ".game-button.purple", ".game-button.red", ".game-button.ghost", ".card-button",
                ".card-button.selected", ".chip", ".gallery-tile", ".detail-panel", ".hud",
                ".side-panel", ".toast", ".progress-bar.health", ".progress-bar.energy",
                ".progress-bar.xp", ".progress-bar.turns", ".banner"}) {
            assertTrue(css.contains(selector), "theme.css has no rule for " + selector);
        }
    }

    @Test
    void bracesInTheStylesheetAreBalanced() throws IOException {
        String css = css();
        long open = css.chars().filter(c -> c == '{').count();
        long close = css.chars().filter(c -> c == '}').count();
        assertTrue(open == close, "unbalanced braces in theme.css: " + open + " open, " + close + " close");
    }

    @Test
    void theWindowKeepsTheThreeByTwoShapeOfThePlayArea() {
        assertTrue(Math.abs(FxApp.WIDTH / FxApp.HEIGHT - 1.5) < 1e-9);
    }
}
