package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests for {@link MessageLog}, the rules behind the level screen's message bar. */
class MessageLogTest {

    @Test
    void anEmptyLogShowsNothing() {
        MessageLog log = new MessageLog();

        assertEquals("", log.newest());
        assertEquals("", log.previous());
    }

    @Test
    void oneMessageIsTheNewestAndThereIsNoPrevious() {
        MessageLog log = new MessageLog();

        assertTrue(log.add("The frog moved."));

        assertEquals("The frog moved.", log.newest());
        assertEquals("", log.previous());
    }

    @Test
    void theTwoLatestMessagesAreKept() {
        MessageLog log = new MessageLog();
        log.add("first");
        log.add("second");
        log.add("third");

        assertEquals("third", log.newest());
        assertEquals("second", log.previous());
    }

    @Test
    void blankMessagesAreIgnored() {
        MessageLog log = new MessageLog();
        log.add("kept");

        assertFalse(log.add(null));
        assertFalse(log.add(""));
        assertFalse(log.add("   "));

        assertEquals("kept", log.newest());
        assertEquals("", log.previous());
    }

    @Test
    void clearingForgetsEveryMessage() {
        MessageLog log = new MessageLog();
        log.add("from level 1");
        log.add("also from level 1");

        log.clear();

        assertEquals("", log.newest());
        assertEquals("", log.previous());
    }
}
