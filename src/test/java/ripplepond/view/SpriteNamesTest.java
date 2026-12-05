package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import ripplepond.model.element.Element;
import ripplepond.model.element.Frog;
import ripplepond.model.element.LilyPad;
import ripplepond.model.element.Reed;
import ripplepond.model.element.ThrowableKind;
import ripplepond.model.element.ThrownObject;
import ripplepond.model.element.Turtle;
import ripplepond.model.element.pickup.Breadcrumb;
import ripplepond.model.element.pickup.Fly;
import ripplepond.model.element.pickup.Minnow;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Snake;
import ripplepond.model.geometry.Vec2;
import ripplepond.model.progress.Rank;

class SpriteNamesTest {

    private static final Vec2 AT = new Vec2(0.5, 0.3);

    private static void assertSprite(String expected, Element element) {
        assertEquals(expected, SpriteNames.of(element).orElseThrow());
        assertTrue(SpriteCatalog.find(expected).isPresent(), expected + " must be listed in the catalog");
    }

    @Test
    void everyKindOfElementHasItsOwnPicture() {
        assertSprite("lilypad", new LilyPad(AT, 0.08));
        assertSprite("turtle", new Turtle(AT, 0.07));
        assertSprite("reed", new Reed(AT, 0.1));
        assertSprite("fly", new Fly(AT));
        assertSprite("minnow", new Minnow(AT));
        assertSprite("breadcrumb", new Breadcrumb(AT));
        assertSprite("snake", new Snake(AT, 0.08));
        assertSprite("bird", new Bird(AT, 0.06));
        assertSprite("fish", new Fish(AT, 0.06));
    }

    @Test
    void thrownObjectsAndTheirIconsFollowTheirKind() {
        for (ThrowableKind kind : ThrowableKind.values()) {
            String lower = kind.name().toLowerCase();
            assertSprite(lower, new ThrownObject(AT, kind));
            assertSprite("icon_" + lower, new ThrowableIcon(AT, kind));
        }
    }

    @Test
    void theFrogIsDrawnSeparatelyAndHasNoEntryHere() {
        assertTrue(SpriteNames.of(new Frog(AT, Rank.RANK_1)).isEmpty());
        assertTrue(SpriteCatalog.find("frog").isPresent());
    }

    @Test
    void aNullElementIsRejected() {
        assertThrows(NullPointerException.class, () -> SpriteNames.of(null));
    }
}
