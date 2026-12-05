package ripplepond.view;

import java.util.Objects;
import java.util.Optional;

import ripplepond.model.element.Element;
import ripplepond.model.element.LilyPad;
import ripplepond.model.element.Reed;
import ripplepond.model.element.ThrownObject;
import ripplepond.model.element.Turtle;
import ripplepond.model.element.pickup.Breadcrumb;
import ripplepond.model.element.pickup.Fly;
import ripplepond.model.element.pickup.Minnow;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Snake;

/**
 * Says which picture belongs to which kind of element. The view is the one place that
 * maps model types to pictures, so the model never knows about art.
 * <p>
 * No JavaFX in here, so it can be unit tested.
 */
final class SpriteNames {

    private SpriteNames() {
    }

    /**
     * Returns the sprite name of an element.
     *
     * @param element any element of the river
     * @return the name as listed in {@link SpriteCatalog}, or empty if it has no picture
     * @throws NullPointerException if {@code element} is {@code null}
     */
    static Optional<String> of(Element element) {
        Objects.requireNonNull(element, "element");
        if (element instanceof Snake) {
            return Optional.of("snake");
        }
        if (element instanceof Bird) {
            return Optional.of("bird");
        }
        if (element instanceof Fish) {
            return Optional.of("fish");
        }
        if (element instanceof Reed) {
            return Optional.of("reed");
        }
        if (element instanceof Turtle) {
            return Optional.of("turtle");
        }
        if (element instanceof LilyPad) {
            return Optional.of("lilypad");
        }
        if (element instanceof Fly) {
            return Optional.of("fly");
        }
        if (element instanceof Minnow) {
            return Optional.of("minnow");
        }
        if (element instanceof Breadcrumb) {
            return Optional.of("breadcrumb");
        }
        if (element instanceof ThrowableIcon icon) {
            return Optional.of("icon_" + icon.getKind().name().toLowerCase());
        }
        if (element instanceof ThrownObject thrown) {
            return Optional.of(thrown.getKind().name().toLowerCase());
        }
        return Optional.empty();
    }
}
