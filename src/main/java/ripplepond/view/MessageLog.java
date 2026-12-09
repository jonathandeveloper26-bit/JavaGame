package ripplepond.view;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * The lines shown in the level screen's message bar: the newest message and the one
 * before it. Older messages are dropped and blank ones are ignored.
 * <p>
 * No JavaFX in here, so the rules of the message bar can be unit tested. {@link MessageBar}
 * shows what this log holds.
 */
final class MessageLog {

    /** How many messages the bar shows at once. */
    static final int KEPT = 2;

    private final Deque<String> lines = new ArrayDeque<>();

    /**
     * Adds a message, dropping the oldest one if more than {@link #KEPT} are held.
     *
     * @param text the message; {@code null} or blank messages are ignored
     * @return {@code true} if the message was added, {@code false} if it was ignored
     */
    boolean add(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        lines.addLast(text);
        while (lines.size() > KEPT) {
            lines.removeFirst();
        }
        return true;
    }

    /** Forgets every message, for example when a new level starts. */
    void clear() {
        lines.clear();
    }

    /**
     * Returns the newest message.
     *
     * @return the newest message, or an empty string if there is none
     */
    String newest() {
        return lines.isEmpty() ? "" : lines.getLast();
    }

    /**
     * Returns the message before the newest one.
     *
     * @return that message, or an empty string if fewer than two are held
     */
    String previous() {
        return lines.size() < 2 ? "" : lines.getFirst();
    }
}
