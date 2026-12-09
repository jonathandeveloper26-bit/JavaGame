package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ripplepond.controller.GameController;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.io.LevelFormatException;
import ripplepond.model.io.LevelLoader;
import ripplepond.model.level.Won;
import ripplepond.model.progress.FrogProgress;
import ripplepond.model.progress.GameSession;

/**
 * Tests for {@link FxInputHandler}, with no window: the handler is given a
 * {@link TurnFeedback} that only records what it was told. The level is
 * {@code levels/quick-win.txt}: the frog starts at (0.50, 0.37) with an empty bag, and
 * one hop to (0.50, 0.29) wins.
 */
class FxInputHandlerTest {

    private static final Vec2 FAR_BANK = new Vec2(0.5, 0.29);
    private static final Vec2 OUT_OF_REACH = new Vec2(0.5, 0.05);

    /** Writes down, in order, everything the handler asks the screen to do. */
    private static final class RecordingFeedback implements TurnFeedback {
        final List<String> calls = new ArrayList<>();

        @Override
        public void say(String text) {
            calls.add("say: " + text);
        }

        @Override
        public void refresh() {
            calls.add("refresh");
        }

        @Override
        public void afterTurn() {
            calls.add("afterTurn");
        }

        String lastMessage() {
            for (int i = calls.size() - 1; i >= 0; i--) {
                if (calls.get(i).startsWith("say: ")) {
                    return calls.get(i).substring(5);
                }
            }
            return null;
        }
    }

    private final RecordingFeedback feedback = new RecordingFeedback();
    private GameController controller;
    private FxInputHandler input;

    @BeforeEach
    void startTheQuickWinLevel() throws LevelFormatException {
        GameSession session = new GameSession(Collections.nCopies(2, "levels/quick-win.txt"),
                new LevelLoader(), new FrogProgress());
        controller = new GameController(session);
        controller.startLevel(0);
        input = new FxInputHandler(controller, feedback);
    }

    @Test
    void theFrogStartsReadyToWalk() {
        assertTrue(input.choosingMove());
        assertSame(FxInputHandler.WALK, input.moveMode());
    }

    @Test
    void choosingSomethingThatIsNotInTheBagExplainsWhy() {
        input.chooseThrow(ThrowableKind.TWIG);

        assertEquals("No twig left in the bag.", feedback.lastMessage());
        assertFalse(input.choosingThrow());
    }

    @Test
    void choosingAMoveSaysWhatToDoNext() {
        input.chooseMove(FxInputHandler.HOP);

        assertSame(FxInputHandler.HOP, input.moveMode());
        assertEquals("Click where the frog should go by hop.", feedback.lastMessage());
        assertTrue(feedback.calls.contains("refresh"));
    }

    @Test
    void aSpotOutOfReachIsExplainedButStillShown() {
        input.chooseMove(FxInputHandler.HOP);

        input.clickPlayArea(OUT_OF_REACH);

        assertEquals("The frog cannot hop there.", feedback.lastMessage());
        assertEquals(OUT_OF_REACH, input.pending().moveTarget());
    }

    @Test
    void hoppingOntoTheFarBankWinsAndTellsTheScreen() {
        input.chooseMove(FxInputHandler.HOP);
        input.clickPlayArea(FAR_BANK);
        assertEquals("Press End turn to move.", feedback.lastMessage());

        input.endTurn();

        assertInstanceOf(Won.class, controller.getLevel().getState());
        assertEquals("afterTurn", feedback.calls.get(feedback.calls.size() - 1));
        assertNull(input.pending().moveTarget(), "the choices are cleared for the next turn");
    }

    @Test
    void aMoveThatCannotBeMadeIsDroppedAndTheTurnIsStillPlayed() {
        input.chooseMove(FxInputHandler.HOP);
        input.clickPlayArea(OUT_OF_REACH);

        input.endTurn();

        assertEquals("That move was dropped, so the turn was played without it.", feedback.lastMessage());
        assertEquals(1, controller.getLevel().getTurn());
        assertEquals(new Vec2(0.5, 0.37), controller.getLevel().getPond().getFrog().getPosition());
    }

    @Test
    void afterAResetTheMessageComesAfterTheRedrawSoItIsNotWipedOut() {
        input.reset();

        int refresh = feedback.calls.lastIndexOf("refresh");
        int message = feedback.calls.indexOf("say: The level was restarted.");
        assertTrue(refresh >= 0 && refresh < message);
    }
}
