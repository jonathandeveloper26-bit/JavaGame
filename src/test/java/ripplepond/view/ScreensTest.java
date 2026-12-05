package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ScreensTest {

    @Test
    void splitLineSplitsAtTheFirstColon() {
        assertArrayEquals(new String[] {"Health left", "10 / 12"}, Screens.splitLine("Health left: 10 / 12"));
        assertArrayEquals(new String[] {"Turns used", "12 of 25"}, Screens.splitLine("Turns used: 12 of 25"));
    }

    @Test
    void splitLineKeepsLaterColonsInTheValue() {
        assertArrayEquals(new String[] {"Time", "1:30"}, Screens.splitLine("Time: 1:30"));
    }

    @Test
    void aLineWithoutAColonIsAllLabel() {
        assertArrayEquals(new String[] {"The frog ran out of health.", ""},
                Screens.splitLine("The frog ran out of health."));
    }

    @Test
    void theRealSummaryLinesAllSplitIntoLabelAndValue() {
        for (String line : new String[] {"Turns used: 3 of 25", "Health left: 10 / 10",
                "Energy left: 19.0 / 20", "XP gained: 80 (total 80)", "New rank: Rank 2!"}) {
            String[] parts = Screens.splitLine(line);
            assertEquals(2, parts.length);
            assertTrue(!parts[0].isEmpty() && !parts[1].isEmpty(), line);
        }
    }

    @Test
    void rowsGetTheRightIcon() {
        assertEquals("icon_turn", Screens.iconFor("Turns used"));
        assertEquals("icon_heart", Screens.iconFor("Health left"));
        assertEquals("icon_bolt", Screens.iconFor("Energy left"));
        assertEquals("icon_star", Screens.iconFor("XP gained"));
        assertEquals("icon_star", Screens.iconFor("New rank"));
        assertNull(Screens.iconFor("The frog ran out of health."));
    }

    @Test
    void everyIconThatCanBePickedExistsInTheCatalog() {
        for (String label : new String[] {"Turns used", "Health left", "Energy left", "XP gained"}) {
            assertTrue(SpriteCatalog.find(Screens.iconFor(label)).isPresent(), label);
        }
    }
}
