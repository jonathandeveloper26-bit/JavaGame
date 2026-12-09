package ripplepond.model.element;

import ripplepond.model.element.pickup.Breadcrumb;
import ripplepond.model.element.pickup.Fly;
import ripplepond.model.element.pickup.Minnow;
import ripplepond.model.element.pickup.ThrowableIcon;
import ripplepond.model.element.predator.Bird;
import ripplepond.model.element.predator.Fish;
import ripplepond.model.element.predator.Snake;

/**
 * Something that does a different thing for each kind of element: the Visitor pattern.
 * <p>
 * Code outside the model sometimes needs to know which kind of element it has, for
 * example the view, to pick each element's picture. Instead of asking
 * {@code element instanceof Snake}, it calls {@link Element#accept}, and the element
 * calls back the one method below that matches its own class. Each kind of element is
 * handled in its own method, and the compiler checks that none is forgotten: adding a
 * new kind of element means adding a method here, and every visitor then has to handle
 * it.
 * <p>
 * The model knows nothing about drawing: a visitor can return anything, such as a
 * picture name, a number or nothing at all.
 *
 * @param <R> what the visitor returns for each element
 */
public interface ElementVisitor<R> {

    /**
     * Handles the frog.
     *
     * @param frog the frog
     * @return the result for the frog
     */
    R visitFrog(Frog frog);

    /**
     * Handles a lily pad.
     *
     * @param pad the lily pad
     * @return the result for the lily pad
     */
    R visitLilyPad(LilyPad pad);

    /**
     * Handles a thrown twig, plank or log.
     *
     * @param thrown the thrown object
     * @return the result for the thrown object
     */
    R visitThrownObject(ThrownObject thrown);

    /**
     * Handles a reed clump.
     *
     * @param reed the reed clump
     * @return the result for the reed clump
     */
    R visitReed(Reed reed);

    /**
     * Handles a turtle.
     *
     * @param turtle the turtle
     * @return the result for the turtle
     */
    R visitTurtle(Turtle turtle);

    /**
     * Handles a fly.
     *
     * @param fly the fly
     * @return the result for the fly
     */
    R visitFly(Fly fly);

    /**
     * Handles a minnow.
     *
     * @param minnow the minnow
     * @return the result for the minnow
     */
    R visitMinnow(Minnow minnow);

    /**
     * Handles a breadcrumb.
     *
     * @param breadcrumb the breadcrumb
     * @return the result for the breadcrumb
     */
    R visitBreadcrumb(Breadcrumb breadcrumb);

    /**
     * Handles a throwable icon.
     *
     * @param icon the throwable icon
     * @return the result for the icon
     */
    R visitThrowableIcon(ThrowableIcon icon);

    /**
     * Handles a snake.
     *
     * @param snake the snake
     * @return the result for the snake
     */
    R visitSnake(Snake snake);

    /**
     * Handles a bird.
     *
     * @param bird the bird
     * @return the result for the bird
     */
    R visitBird(Bird bird);

    /**
     * Handles a fish.
     *
     * @param fish the fish
     * @return the result for the fish
     */
    R visitFish(Fish fish);
}
