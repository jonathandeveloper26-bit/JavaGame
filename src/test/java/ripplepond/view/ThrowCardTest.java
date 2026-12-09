package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ripplepond.model.element.ThrowableKind;

/** Tests for the text on a {@link ThrowCard} in the throw bag. */
class ThrowCardTest {

    @Test
    void eachKindHasANameForPlayers() {
        assertEquals("Twig", ThrowCard.displayName(ThrowableKind.TWIG));
        assertEquals("Plank", ThrowCard.displayName(ThrowableKind.PLANK));
        assertEquals("Log", ThrowCard.displayName(ThrowableKind.LOG));
    }

    @Test
    void eachKindHasASizeWord() {
        assertEquals("small", ThrowCard.sizeNote(ThrowableKind.TWIG));
        assertEquals("medium", ThrowCard.sizeNote(ThrowableKind.PLANK));
        assertEquals("large", ThrowCard.sizeNote(ThrowableKind.LOG));
    }

    @Test
    void theCountShowsHowManyAreLeft() {
        assertEquals("x3", ThrowCard.countText(3));
        assertEquals("x0", ThrowCard.countText(0));
    }
}
