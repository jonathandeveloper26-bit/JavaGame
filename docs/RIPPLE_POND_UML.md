# Ripple Pond - UML class diagram

Version 4, 9 December 2026. Matches Draft 5 of the Game Design Document and the code in
`main` on 9 December together with pull requests #30 and #31, which split the level
screen into small parts.

This file is the editable source of the class diagram. The diagrams are written in
Mermaid, which GitHub, IntelliJ IDEA and VS Code (with a Mermaid extension) render
directly. Edit the text between the code fences and the picture follows. When it
changes, export a new PDF revision (`RIPPLE_POND_UML_REV_n.pdf`) and keep the old ones.

All positions and sizes are in play-area widths: x runs from 0 to 1 and y from 0 to
2/3, so a distance means the same in every direction. Every element is a circle and
its size is its diameter (GDD section 2.1).

The design is split into seven views, because one picture of every class would be
unreadable. A class can appear in more than one view; its members are listed only in
the view where it matters most.

Every class shown is written. (Version 3 marked the predators, the level screen and the
end screens as planned; they all exist now.) Small helper classes of the view, such as
the ones that load pictures or ease an animation, are left out.

How to read the arrows:

| Arrow | Meaning |
| --- | --- |
| `A <\|-- B` (solid line, hollow triangle) | B extends A |
| `A <\|.. B` (dashed line, hollow triangle) | B implements interface A |
| `A *-- B` (filled diamond) | A owns B; B does not exist without A |
| `A o-- B` (hollow diamond) | A holds B, but B can exist without A |
| `A --> B` (solid arrow) | A keeps a reference to B |
| `A ..> B` (dashed arrow) | A uses B for a moment (parameter, creates, throws) |

Members: `+` public, `#` protected, `~` package-private, `-` private. Italic (written
with a trailing `*`) means abstract. Underlined (trailing `$`) means static.

## 1. Elements: everything that sits in the river

Every thing in the river is an `Element` with a position and a size. Subclasses exist
where behaviour differs. Thrown objects differ only in size, so they are one class with
a `ThrowableKind` value rather than three subclasses.

```mermaid
classDiagram
direction LR

class Element {
  <<interface>>
  +getPosition() Vec2
  +getSize() double
  +getRadius() double
  +touches(other: Element) boolean
  +distanceTo(other: Element) double
  +isSolid() boolean
  +blocksLine(from: Vec2, to: Vec2) boolean
  +reactTo(push: Vec2, level: Level)
  +accept(visitor: ElementVisitor~R~) R
}
class ElementVisitor~R~ {
  <<interface>>
  +visitFrog(frog: Frog) R
  +visitLilyPad(pad: LilyPad) R
  +visitThrownObject(thrown: ThrownObject) R
  +visitReed(reed: Reed) R
  +visitTurtle(turtle: Turtle) R
  +visitFly(fly: Fly) R
  +visitMinnow(minnow: Minnow) R
  +visitBreadcrumb(breadcrumb: Breadcrumb) R
  +visitThrowableIcon(icon: ThrowableIcon) R
  +visitSnake(snake: Snake) R
  +visitBird(bird: Bird) R
  +visitFish(fish: Fish) R
}
class AbstractElement {
  <<abstract>>
  -position: Vec2
  -size: double
  +reactTo(push: Vec2, level: Level)
  #onRipple(push: Vec2, level: Level)
  #moveTo(target: Vec2)
}
class Vec2 {
  -x: double
  -y: double
  +plus(other: Vec2) Vec2
  +minus(other: Vec2) Vec2
  +scale(factor: double) Vec2
  +normalised() Vec2
  +dot(other: Vec2) double
  +distanceTo(other: Vec2) double
  +stepTowards(target: Vec2, maxStep: double) Vec2
}
class Frog
class FloatingObject {
  <<abstract>>
  -rider: Frog
  +isSolid() boolean
  #onRipple(push: Vec2, level: Level)
  +push(direction: Vec2, distance: double, pond: Pond) boolean
  +covers(point: Vec2) boolean
}
class ThrownObject {
  -kind: ThrowableKind
}
class LilyPad
class ThrowableKind {
  <<enumeration>>
  TWIG
  PLANK
  LOG
  +size() double
}
class Turtle {
  -awake: boolean
  +isSolid() boolean
  #onRipple(push: Vec2, level: Level)
  +isAwake() boolean
}
class Reed {
  +isSolid() boolean
  +blocksLine(from: Vec2, to: Vec2) boolean
  +liesBetween(from: Vec2, to: Vec2) boolean
}
class Predator {
  <<abstract>>
  -chase: ChaseStrategy
  +act(pond: Pond, turn: int) int
  +getDamage() int*
  #canEnter(pond: Pond, centre: Vec2) boolean*
  ~isLegalAt(pond: Pond, centre: Vec2) boolean
}
class Snake {
  +getDamage() int
  #canEnter(pond: Pond, centre: Vec2) boolean
}
class Bird {
  +getDamage() int
  #canEnter(pond: Pond, centre: Vec2) boolean
}
class Fish {
  +getDamage() int
  #canEnter(pond: Pond, centre: Vec2) boolean
}
class Pickup {
  <<abstract>>
  +collect(frog: Frog, level: Level)*
}
class Food {
  <<abstract>>
  +collect(frog: Frog, level: Level)
  #applyTo(frog: Frog)*
}
class Fly
class Minnow
class Breadcrumb
class ThrowableIcon {
  -kind: ThrowableKind
  +collect(frog: Frog, level: Level)
}

Element <|.. AbstractElement
Element ..> ElementVisitor : accept calls back
AbstractElement *-- Vec2 : position
AbstractElement <|-- Frog
AbstractElement <|-- FloatingObject
AbstractElement <|-- Turtle
AbstractElement <|-- Reed
AbstractElement <|-- Predator
AbstractElement <|-- Pickup
FloatingObject <|-- ThrownObject
FloatingObject <|-- LilyPad
FloatingObject --> Frog : carries 0..1
ThrownObject --> ThrowableKind
ThrowableIcon --> ThrowableKind
Predator <|-- Snake
Predator <|-- Bird
Predator <|-- Fish
Pickup <|-- Food
Pickup <|-- ThrowableIcon
Food <|-- Fly
Food <|-- Minnow
Food <|-- Breadcrumb
```

Notes:

- `getSize` is the diameter and `getRadius` half of it. `touches` is true when the
  distance between centres is no more than the sum of the radii.
- Reacting to ripples is a Template method. The turn engine works out which ripples
  passed an element this turn, adds up their pushes and calls `reactTo` once with the
  combined push. `AbstractElement.reactTo` is `final` and hands the push to `onRipple`,
  which does nothing by default. A floating object is pushed (and publishes
  `OBJECT_PUSHED`), a turtle wakes and moves (and publishes `TURTLE_WOKE` the first
  time), everything else ignores it. `reactTo` gets the `Level` so each element can
  publish its own event.
- `isSolid` is a default method on `Element` that returns `false`. `Reed`, `Turtle` and
  `FloatingObject` return `true`: they block pushed objects and turtles. Pickups do not.
- `FloatingObject.push` moves its `rider` with it; this is the riding rule. The push is
  blocked, and nothing moves, if `Pond.isClearFor` says the new spot would overlap a
  solid element or reach onto a bank.
- `Reed` is a solid clump that never moves. `liesBetween` answers whether the clump is
  on the straight line between two points. `blocksLine` is a default method on
  `Element` that returns `false`; `Reed` overrides it with `liesBetween`, so
  `Pond.reedBetween` asks every element instead of checking for reeds by class. The
  ripple uses it for the reed shadow rule, and walking and swimming use it too.
- Each concrete element has an `accept` method that calls the one `ElementVisitor`
  method made for its own class: `Snake.accept` calls `visitSnake(this)`. This is the
  Visitor pattern. Code outside the model, such as the view choosing each element's
  picture, writes one visitor instead of asking `element instanceof Snake`, and the
  compiler makes every visitor handle every kind of element. `R` is whatever the
  visitor returns, so the model still knows nothing about pictures.
- `Predator.act` is `final` (a Template method): on every second turn the predator
  moves towards the frog with its `ChaseStrategy`, trying a half step if a full step is
  not allowed; then, on every turn, it attacks if it touches the frog. It returns the
  damage dealt. `Snake`, `Bird` and `Fish` fill in only `getDamage` (3, 2 and 2) and
  `canEnter`: a snake stays on the banks or in reeds, a bird goes anywhere, and a fish
  stays in open water. `isLegalAt` adds the play area's edges to `canEnter`.
- Predators ignore ripples: they inherit the `onRipple` that does nothing.
- `Food.collect` is `final` (a Template method): restore, leave the pond, publish
  `FOOD_EATEN`. `Fly`, `Minnow` and `Breadcrumb` each implement only `applyTo`.
  `ThrowableIcon.collect` adds its kind to the throw bag and publishes `ICON_GATHERED`.

## 2. The frog: movement, energy and experience

The three ways of moving are separate classes behind one interface. The frog asks the
chosen `MoveMode` whether a move is legal and what it costs.

```mermaid
classDiagram
direction TB

class Frog {
  -health: int
  -energy: double
  -rank: Rank
  -standingOn: FloatingObject
  +move(mode: MoveMode, target: Vec2, pond: Pond) boolean
  +canAfford(mode: MoveMode, target: Vec2) boolean
  +takeDamage(amount: int)
  +restoreHealth(amount: int)
  +spendEnergy(amount: double)
  +restoreEnergy(amount: double)
  +isAlive() boolean
  +hasEnergy() boolean
  +standingOn() Optional~FloatingObject~
  ~standOn(surface: FloatingObject)
}
class MoveMode {
  <<interface>>
  +energyPerUnit() double
  +maxDistance(frog: Frog) double
  +isLegal(frog: Frog, target: Vec2, pond: Pond) boolean
  +costFor(distance: double) double
}
class AbstractMoveMode {
  <<abstract>>
  +isLegal(frog: Frog, target: Vec2, pond: Pond) boolean
  +costFor(distance: double) double
  #allows(frog: Frog, target: Vec2, pond: Pond) boolean*
}
class Walk
class Hop
class Swim
class Rank {
  <<enumeration>>
  RANK_1
  RANK_2
  RANK_3
  RANK_4
  RANK_5
  +xpNeeded() int
  +hopRange() double
  +maxHealth() int
  +maxEnergy() int
  +canSwim() boolean
  +forXp(xp: int) Rank$
}
class FrogProgress {
  -xp: int
  +addXp(amount: int)
  +getRank() Rank
}
class ExperienceRules {
  +xpFor(frog: Frog) int
}
class GameSession {
  +LEVEL_FILES: List~String~$
  -levelFiles: List~String~
  -unlockedLevels: int
  +startLevel(index: int) Level
  +completeLevel(level: Level) int
  +isUnlocked(index: int) boolean
}
class ThrowBag {
  -counts: Map~ThrowableKind, Integer~
  +add(kind: ThrowableKind)
  +count(kind: ThrowableKind) int
  +has(kind: ThrowableKind) boolean
  +take(kind: ThrowableKind, target: Vec2) ThrownObject
  +isEmpty() boolean
}
class Level

MoveMode <|.. AbstractMoveMode
AbstractMoveMode <|-- Walk
AbstractMoveMode <|-- Hop
AbstractMoveMode <|-- Swim
Frog ..> MoveMode : moves with
Frog --> Rank
FrogProgress --> Rank
GameSession *-- FrogProgress
GameSession ..> ExperienceRules : awards XP
ExperienceRules ..> Frog : reads health and energy
GameSession ..> Level : starts
Level *-- ThrowBag
```

Notes:

- `AbstractMoveMode.isLegal` is a Template method and `final`: a move must go somewhere,
  stay within `maxDistance` (with a tiny allowance for decimal rounding) and inside the
  play area; only then does the subclass's `allows` decide. `costFor` is the same
  formula for every mode: energy per unit times the number of 0.10 units travelled.
- `Walk`, `Hop` and `Swim` return 1, 2 and 4 from `energyPerUnit`. Walk stays on the
  same bank or object; Hop goes from a surface to a surface and reads the frog's
  `hopRange`; Swim needs `Rank.canSwim` and one end of the move in the water. A reed
  clump blocks a walk or a swim, but a hop goes over it.
- `Frog.move` refuses an illegal or unaffordable move and changes nothing. Otherwise it
  pays, moves, and calls `standOn` with the floating object under the target (or none).
  `standOn` is package-private and keeps `standingOn` and the object's rider in step.
- `Rank` holds the table from section 4.3 of the GDD as data.
- `FrogProgress` lives in the `GameSession`, so experience survives from level to level.
  A `Frog` is created fresh for each level with full health and energy for its rank.
- `GameSession.completeLevel` accepts only the level being played, only once, and only
  if it is won. It returns the XP awarded, unlocks the next level and publishes
  `RANK_GAINED` when the rank rises.
- `ThrowBag.take` refuses a kind the bag does not hold, and returns the new object
  already placed at the throw target.

## 3. The turn engine, ripples and level state

`Level.playTurn` refuses a turn once the level is over, counts the turn, and hands it to
the current `LevelState`. Only `InProgress` runs the `TurnEngine`; `Won` and `Lost` refuse
further turns.

```mermaid
classDiagram
direction TB

class Level {
  -turn: int
  -turnLimit: int
  -state: LevelState
  +playTurn(action: TurnAction)
  +getState() LevelState
  +getPond() Pond
  +getBag() ThrowBag
  +addListener(listener: PondListener)
  +publish(event: GameEvent)
}
class LevelState {
  <<interface>>
  +playTurn(level: Level, action: TurnAction) LevelState
  +isOver() boolean
  +isWon() boolean
}
class InProgress {
  -engine: TurnEngine
  -rules: EndRules
}
class Won
class Lost {
  -reason: LoseReason
}
class LoseReason {
  <<enumeration>>
  NO_HEALTH
  NO_ENERGY
  TURN_LIMIT
}
class TurnAction {
  -throwKind: ThrowableKind
  -throwTarget: Vec2
  -moveMode: MoveMode
  -moveTarget: Vec2
  +hasThrow() boolean
  +hasMove() boolean
}
class TurnEngine {
  +runTurn(level: Level, action: TurnAction)
  #throwStep(level: Level, action: TurnAction)
  #spreadRipples(pond: Pond)
  #objectsReact(level: Level)
  #frogMoves(level: Level, action: TurnAction)
  #predatorsAct(level: Level)
  ~pushStep(summed: Vec2) Vec2
}
class EndRules {
  +hasWon(level: Level) boolean
  +evaluate(level: Level) LevelState
}
class Pond {
  +WIDTH: double$
  +HEIGHT: double$
  -areas: List~Area~
  -elements: List~Element~
  -ripples: List~Ripple~
  -frog: Frog
  +areaAt(point: Vec2) AreaType
  +isFree(point: Vec2, size: double) boolean
  +isClearFor(mover: Element, centre: Vec2) boolean
  +surfaceAt(point: Vec2) Optional~FloatingObject~
  +reedBetween(from: Vec2, to: Vec2) boolean
  +isInReed(point: Vec2) boolean
  +elementsInOrder() List~Element~
  +add(element: Element)
  +remove(element: Element)
  +addRipple(ripple: Ripple)
  +removeFadedRipples()
}
class ElementOrder {
  +sorted(elements: Collection~Element~) List~Element~$
}
class Area {
  -type: AreaType
  -top: double
  -bottom: double
  +contains(point: Vec2) boolean
}
class AreaType {
  <<enumeration>>
  FAR_BANK
  WATER
  START_BANK
}
class Ripple {
  -source: Vec2
  -origin: Element
  -radius: double
  -previousRadius: double
  -turnsLeft: int
  -alreadyPassed: Set~Element~
  +advance(pond: Pond)
  +passes(element: Element, pond: Pond) boolean
  +pushDirection(element: Element) Vec2
  +isFaded() boolean
}
class RippleSpread {
  <<interface>>
  +nextRadius(ripple: Ripple) double
  +ringCrosses(ripple: Ripple, element: Element) boolean
}
class CircularSpread
class ChaseStrategy {
  <<interface>>
  +nextPosition(from: Vec2, target: Vec2, maxStep: double) Vec2
}
class StraightLineChase
class Predator
<<abstract>> Predator
class Element
<<interface>> Element

Level --> LevelState : current
Level *-- Pond
LevelState <|.. InProgress
LevelState <|.. Won
LevelState <|.. Lost
Lost --> LoseReason
InProgress --> TurnEngine : runs
InProgress --> EndRules : asks
TurnEngine ..> TurnAction : reads
TurnEngine ..> Pond : changes
Pond *-- Area
Pond ..> ElementOrder : sorts with
Area --> AreaType
Pond o-- Element
Pond *-- Ripple
Ripple --> RippleSpread
RippleSpread <|.. CircularSpread
Predator --> ChaseStrategy
ChaseStrategy <|.. StraightLineChase
```

Notes:

- `TurnEngine.runTurn` always calls the five steps in the order of section 3 of the GDD:
  throw, ripples spread, objects react, frog moves, predators act. Faded ripples are
  removed at the end of the turn.
- `throwStep` takes the object from the bag with `take(kind, target)`, adds it to the
  pond and starts a ripple there. It is refused if the bag has none of that kind or
  `Pond.isFree` says the spot is not free open water (the frog included).
- `objectsReact` asks every ripple whether it `passes` each element, gives each ripple's
  push one push distance away from its source, adds them, caps the total at one push
  distance (`pushStep`), and calls `Element.reactTo` once per element.
- `frogMoves` calls `Frog.move`; a move that happens publishes `FROG_MOVED` and lets the
  frog collect every `Pickup` it touches.
- `runTurn` skips `predatorsAct` on the turn the frog reaches the far bank
  (`EndRules.hasWon`). `predatorsAct` calls `Predator.act` for every predator, with the
  turn number, and publishes `FROG_HURT` with the damage when a predator bites.
- `StraightLineChase.nextPosition` steps from `from` straight towards `target`, at most
  `maxStep` far. A predator aims at the point just outside the frog, on its own side.
- Every `LevelState` answers `isOver` and `isWon`, so no other class needs to check
  whether the state is a `Won`. Only the game over screen still checks for `Lost`,
  because it needs the `Lost` state's reason.
- A `Pond` always has a frog: its constructor refuses `null`.
- `Pond.elementsInOrder` returns elements top to bottom, then left to right
  (`ElementOrder`), so the result is always the same for the same input.
- `Pond.WIDTH` is 1 and `Pond.HEIGHT` is 2/3: the play area's fixed 3:2 shape.
- `Pond.isFree` places a new thrown object: no overlap with anything, the frog included.
  `Pond.isClearFor` moves an existing element: it ignores the mover itself and anything
  that is not solid, and allows just touching.
- `Ripple.passes` is true only in the turn the ring first reaches the element's nearest
  edge (`RippleSpread.ringCrosses`, comparing `previousRadius` and `radius`), only if
  `Pond.reedBetween` finds no reed clump on the line from the source, and only once per
  element: the element is then recorded in `alreadyPassed`. It is never true for
  `origin`, the thrown object that started the ripple.
- `EndRules.evaluate` returns `Won` if the frog is on the far bank, otherwise `Lost` with
  the first reason that applies (health, then energy, then the turn limit), otherwise
  the level's current state. Checking the win first means the last energy, or the last
  turn, can still win.

## 4. Loading levels, events and the controller

The model never imports JavaFX. The view learns about changes by listening for events,
and changes the game only through the `GameController`.

```mermaid
classDiagram
direction TB

class LevelLoader {
  -factory: ElementFactory
  +load(path: String, rank: Rank) Level
  +load(reader: Reader, rank: Rank) Level
}
class ElementFactory {
  +register(name: String, defaultSize: double, creator: Creator)
  +knows(typeName: String) boolean
  +defaultSize(typeName: String) double
  +create(typeName: String, position: Vec2, size: double) Element
}
class Creator {
  <<interface>>
  +create(position: Vec2, size: double) Element
}
class LevelFormatException {
  -lineNumber: int
  +getLineNumber() int
}
class Balance {
  <<utility>>
  every tunable number, as constants
}
class PondListener {
  <<interface>>
  +onEvent(event: GameEvent)
}
class GameEvent {
  -type: EventType
  -subject: Element
  -amount: double
}
class EventType {
  <<enumeration>>
  OBJECT_THROWN
  OBJECT_PUSHED
  TURTLE_WOKE
  FROG_MOVED
  FROG_HURT
  FOOD_EATEN
  ICON_GATHERED
  PREDATOR_MOVED
  RANK_GAINED
  LEVEL_WON
  LEVEL_LOST
}
class GameController {
  -session: GameSession
  -level: Level
  -listeners: List~PondListener~
  +startLevel(index: int)
  +submit(action: TurnAction)
  +reset()
  +hasNextLevel() boolean
  +nextLevel()
  +addListener(listener: PondListener)
  +getLevel() Level
  +getSession() GameSession
  +getXpGained() int
}
class Level
class GameSession
class TurnAction
class Element
<<interface>> Element

LevelLoader --> ElementFactory
ElementFactory o-- Creator
LevelLoader ..> LevelFormatException : throws
LevelLoader ..> Level : builds
ElementFactory ..> Element : creates
GameSession ..> LevelLoader : uses
Level o-- PondListener : notifies
PondListener ..> GameEvent
GameEvent --> EventType
GameController --> GameSession
GameController --> Level
GameController o-- PondListener : attaches to each level
GameController ..> TurnAction : plays
```

Notes:

- `ElementFactory.create` turns a type name from the level file (`log`, `lilypad`,
  `fly`, `snake`) into the right `Element` subclass through its registered `Creator`,
  usually a constructor reference such as `LilyPad::new`. Adding a type is one
  `register` line. An unknown name becomes a `LevelFormatException`, whose message
  starts with the line number. Icon lines (`icon <kind> x y`) name their kind first, so
  `LevelLoader` reads them itself.
- `LevelLoader.load` takes the frog's `Rank`; `GameSession` passes its progress's rank.
- `GameController` is the only class the view calls to change the game. `submit`
  completes a won level at once, so `getXpGained` and any new rank are known when the
  turn ends. `reset` reloads the current level file and keeps the XP. The listeners it
  holds are attached again to every level it loads, so the view keeps hearing events
  after a reset.
- The model only knows the `PondListener` interface, never the view. Tests attach their
  own listener to check which events a turn produced.
- `Balance` holds every tunable number (sizes, costs, ripple strength, food, XP,
  predators) as named constants, so the balancing session changes one file. `Rank`
  holds its own table.

## 5. The screens

`FxApp` is the JavaFX application. It owns the controller and the level screen and
switches between screens. Each simple screen is built by a static `create` method that
gets the `FxApp`, so its buttons can call `showTitle`, `startGame` and so on. Every
screen class is package-private in `ripplepond.view`.

```mermaid
classDiagram
direction TB

class Launcher {
  +main(args: String[])$
}
class FxApp {
  -controller: GameController
  -levelView: FxLevelView
  +start(stage: Stage)
  +showTitle()
  +showHowToPlay()
  +showGallery()
  +startGame()
  +showLevel()
  +retryLevel()
  +hasNextLevel() boolean
  +playNextLevel()
  +showLevelComplete()
  +showGameOver()
  +quit()
  -levelFinished()
}
class TitleScreen {
  ~create(app: FxApp) Parent$
}
class HowToPlayScreen {
  ~create(app: FxApp) Parent$
}
class GalleryScreen {
  ~create(app: FxApp) Parent$
}
class LevelCompleteScreen {
  ~create(app: FxApp, summary: LevelSummary) Parent$
}
class GameOverScreen {
  ~create(app: FxApp, summary: LossSummary) Parent$
}
class LevelSummary {
  ~of(controller: GameController) LevelSummary$
  ~newRank() Optional~Rank~
  ~lines() List~String~
}
class LossSummary {
  ~of(controller: GameController) LossSummary$
  ~explain(reason: LoseReason) String$
  ~lines() List~String~
}
class FxLevelView
class GameController

Launcher ..> FxApp : launches
FxApp --> GameController
FxApp *-- FxLevelView
FxApp ..> TitleScreen : shows
FxApp ..> HowToPlayScreen : shows
FxApp ..> GalleryScreen : shows
FxApp ..> LevelCompleteScreen : shows
FxApp ..> GameOverScreen : shows
LevelCompleteScreen ..> LevelSummary
GameOverScreen ..> LossSummary
LevelSummary ..> GameController : reads
LossSummary ..> GameController : reads
```

Notes:

- `FxLevelView` calls back `levelFinished` after a turn that wins or loses the level;
  `levelFinished` asks `getState().isWon()` and shows the level complete screen, or the
  game over screen for a `Lost` level.
- `LevelSummary` and `LossSummary` work out the texts of the two end screens with no
  JavaFX, so they are unit tested. `LossSummary.explain` turns a `LoseReason` into a
  sentence.
- `GalleryScreen` shows every picture in the game, for checking the art.
- JavaFX is the only interface; the console version was dropped.

## 6. The level screen: its parts and the player's input

`FxLevelView` was one class of 1,108 lines. It is now a coordinator of about 250 lines
that builds the screen from parts which each do one job, keeps them in step, and
listens to the level's events to start messages and effects.

```mermaid
classDiagram
direction TB

class FxLevelView {
  +refresh()
  +afterTurn()
  +say(text: String)
  +onEvent(event: GameEvent)
  ~startWaves()
  ~stopWaves()
  -syncLevel(level: Level)
  -redraw()
}
class TurnFeedback {
  <<interface>>
  +say(text: String)
  +refresh()
  +afterTurn()
}
class PondListener {
  <<interface>>
  +onEvent(event: GameEvent)
}
class FxInputHandler {
  -controller: GameController
  -view: TurnFeedback
  ~chooseThrow(kind: ThrowableKind)
  ~chooseMove(mode: MoveMode)
  ~clickPlayArea(point: Vec2)
  ~endTurn()
  ~reset()
  ~pending() Pending
}
class LevelHud {
  ~node() Node
  ~update(level: Level, session: GameSession)
  ~xpText(rank: Rank, xp: int) String$
  ~fraction(value: double, max: double) double$
}
class ControlPanel {
  -throwCards: List~ThrowCard~
  -moveCards: List~MoveCard~
  ~node() Node
  ~update(level: Level)
  ~swimLockedNote() String$
}
class PanelCard {
  <<abstract>>
  #button: Button
  ~node() Node
  #setSelected(selected: boolean)
  #setAvailable(available: boolean)
}
class ThrowCard {
  -kind: ThrowableKind
  ~show(left: int, selected: boolean)
  ~countText(left: int) String$
}
class MoveCard {
  -mode: MoveMode
  -unlocked: Predicate~Frog~
  ~show(frog: Frog, selected: boolean)
  ~caption(mode: MoveMode, frog: Frog) String$
}
class MessageBar {
  ~node() Node
  ~say(text: String)
  ~clear()
}
class MessageLog {
  ~add(text: String) boolean
  ~clear()
  ~newest() String
  ~previous() String
}
class RiverRenderer
class GameController

TurnFeedback <|.. FxLevelView
PondListener <|.. FxLevelView
FxLevelView *-- FxInputHandler
FxLevelView *-- LevelHud
FxLevelView *-- ControlPanel
FxLevelView *-- MessageBar
FxLevelView *-- RiverRenderer
FxInputHandler --> TurnFeedback : answers through
FxInputHandler --> GameController : plays turns with
ControlPanel --> FxInputHandler : passes clicks to
ControlPanel *-- ThrowCard
ControlPanel *-- MoveCard
PanelCard <|-- ThrowCard
PanelCard <|-- MoveCard
MessageBar *-- MessageLog
```

Notes:

- Dependency Inversion: `FxInputHandler` depends on the three-method `TurnFeedback`
  interface, not on `FxLevelView`. The game passes the level screen; the tests pass a
  stand-in that records what it was told, so the input handler is tested without a
  window.
- `FxInputHandler` turns clicks into one `TurnAction` per turn: at most one throw and one
  move. It explains a choice that cannot work (an empty bag, a spot out of reach), and
  drops a move that is no longer possible when End turn is pressed. The model still
  makes the final decision.
- Each part keeps the work that needs no JavaFX in plain methods, which are unit tested:
  `LevelHud.xpText` and `fraction`, `MoveCard.caption`, `ThrowCard.countText`, and
  `MessageLog`, which keeps the last two messages.
- `PanelCard` holds what the side panel's cards share: a button that can be highlighted
  as the current choice or greyed out. `MoveCard` is told by a `Predicate<Frog>` whether
  the frog may use its way of moving (swimming needs rank 3), which is a small Strategy.
- `FxLevelView` empties the message bar, the effects and the motions whenever a new
  level is loaded, so nothing carries over from the last level.

## 7. Drawing the river

`RiverRenderer` draws one frame, back to front: water and banks, ripples, the frog's
reach and target, the elements and the frog on their layers, splashes and sparkles, the
chosen move's label, then the hurt flash, a low-health warning and the banner. It only
reads the model, the input handler and the motion tracker.

```mermaid
classDiagram
direction TB

class RiverRenderer {
  ~draw(g: GraphicsContext, map: PixelMapping, level: Level, time: double, hover: Vec2)
}
class MotionTracker {
  ~reset(pond: Pond, turn: int)
  ~motionOf(element: Element, isFrog: boolean, now: double) Motion
  ~expectHop(distance: double)
  ~noteTurn(turn: int, now: double)
  ~ageOf(element: Element, now: double) double
  ~turnFrog(dt: double)
  ~hopSeconds(distance: double) double$
  ~drop(age: double) double$
}
class Motion {
  ~x(now: double) double
  ~y(now: double) double
  ~lift(now: double) double
}
class Scenery {
  ~rebuild(pond: Pond, levelIndex: int)
  ~drawWater(g, x, y, width, height, time)
  ~drawBanks(g, map, pond, won: boolean, time)
  ~scatter(pond: Pond, levelIndex: int) List~Decor~$
}
class Looks {
  ~of(element: Element) ElementLook$
}
class ElementVisitor~R~ {
  <<interface>>
}
class ElementLook {
  <<abstract>>
  -sprite: String
  -layer: Layer
  -scale: double
  ~isDangerous() boolean
  ~pose(m: Moment) Pose
  ~drawUnder(g, x, y, m: Moment)
}
class Pose {
  <<record>>
  dx: double
  dy: double
  rotation: double
  stretch: double
}
class Layer {
  <<enumeration>>
  UNDERWATER
  SURFACE
  PICKUPS
  FROG
  AIR
  ~isAboveFrog() boolean
}
class FloatingLook
class ReedLook
class TurtleLook
class PickupLook
class FlyLook
class SnakeLook
class BirdLook
class FishLook
class FrogLook
class Banner {
  ~show(text: String, now: double)
  ~draw(g, x, y, width, height, now)
}
class HurtFlash {
  ~hit(now: double)
  ~shake(g, now)
  ~drawOnFrog(g, x, y, size, now)
  ~drawOnRiver(g, x, y, width, height, now)
}
class Particles {
  ~splash(x, y, scale, delay)
  ~sparkles(x, y, count, delay)
  ~update(dt: double)
}
class PixelMapping {
  ~toPixels(point: Vec2) Point
  ~toFraction(x: double, y: double) Vec2
  ~scale() double
}

RiverRenderer --> MotionTracker
RiverRenderer --> Scenery
RiverRenderer --> Particles
RiverRenderer --> HurtFlash
RiverRenderer --> Banner
RiverRenderer ..> Looks : asks each element's look
RiverRenderer ..> PixelMapping
MotionTracker *-- Motion
ElementVisitor <|.. Looks : R = ElementLook
Looks ..> ElementLook : returns
ElementLook --> Layer
ElementLook ..> Pose : works out
ElementLook <|-- FloatingLook
ElementLook <|-- ReedLook
ElementLook <|-- TurtleLook
ElementLook <|-- PickupLook
PickupLook <|-- FlyLook
ElementLook <|-- SnakeLook
ElementLook <|-- BirdLook
ElementLook <|-- FishLook
ElementLook <|-- FrogLook
```

Notes:

- `Looks` is the visitor of section 1, used for real: `Looks.of(element)` calls
  `element.accept`, and the element calls back the method for its own class, which
  returns its look. The view never asks what class an element is. The look classes are
  nested in `Looks`; kinds that look alike share one (`FloatingLook` for lily pads and
  thrown objects, `PickupLook` for minnows, breadcrumbs and icons).
- An `ElementLook` says which picture an element uses, on which `Layer` it is drawn, how
  much bigger than its real size it is drawn, and how it moves on the spot. `pose` turns
  a `Moment` (the clock, the element's own phase, its size in pixels, how far it still
  has to drop in, and the direction to the frog) into a `Pose`: a shift, a turn and a
  stretch. `drawUnder` draws its shadow, glow or sleeping "z"s. Poses are plain numbers
  and are unit tested.
- The model moves things at once. `MotionTracker` remembers where each element is drawn
  and starts a `Motion` when the model puts it somewhere new: other elements glide, and
  the frog hops when it was told to move. It also turns the frog, notes when a new
  element appears so it drops in, and notes when a turn starts so the ripples grow. It
  has no JavaFX and is unit tested.
- `Scenery` draws the water, the banks and the frog's family. `scatter` places the
  flowers, grass, rocks and bushes the same way every time for a level, never in the
  water and never over the frog or its family.
- `Banner` ("Level 2", "RANK UP!") and `HurtFlash` (the shake and red flash) each keep
  their own start time; their timing is unit tested. `Particles` holds the splashes,
  sparkles, bubbles and confetti, drawn by `ParticleRenderer`.
- `PixelMapping` is the only place where play-area widths become pixels and back. It
  uses one scale factor for both axes, so the river keeps its 3:2 shape and a bigger
  window cannot change a distance in the game.

## Design patterns and where to find them

| Pattern | Classes | What it buys |
| --- | --- | --- |
| Template method | `AbstractElement.reactTo` calling `onRipple`; `Food.collect` calling `applyTo`; `AbstractMoveMode.isLegal` calling `allows`; `Predator.act` calling `getDamage` and `canEnter`; `TurnEngine.runTurn` calling its five steps | The fixed part is written once; each subclass fills in only its own step |
| Strategy | `MoveMode` (Walk, Hop, Swim); `RippleSpread` (CircularSpread); `ChaseStrategy` (StraightLineChase); the `Predicate<Frog>` that tells a `MoveCard` whether a move is unlocked | A rule can be swapped or added without touching the class that uses it |
| Factory | `ElementFactory` with its `Creator`s, used by `LevelLoader` | Level files name types as text; one place maps names to classes |
| Observer | `PondListener`, `GameEvent`, `Level.addListener` and `publish` | The model stays free of any view code; the JavaFX view and the tests listen the same way |
| State | `LevelState` (InProgress, Won, Lost), with `isOver` and `isWon` | A finished level cannot accept turns, and no caller needs to check which state class it has |
| Visitor | `ElementVisitor` and `Element.accept`; `Looks`, the visitor that gives each element its `ElementLook` | Each kind of element is handled in its own method with no `instanceof`, and the compiler makes every visitor handle every kind; the model stays free of pictures |

Two design principles are also visible in the view:

| Principle | Classes | What it buys |
| --- | --- | --- |
| Dependency Inversion | `FxInputHandler` depends on the `TurnFeedback` interface, which `FxLevelView` implements | The input handler works, and is tested, without a window |
| Single Responsibility | `FxLevelView` coordinates `LevelHud`, `ControlPanel`, `MessageBar` and `RiverRenderer`; `RiverRenderer` uses `MotionTracker`, `Scenery`, `Banner` and `HurtFlash` | Each class has one reason to change, and the work that needs no JavaFX is unit tested |

## Where this differs from the GDD, and what is still open

- `ThrowableKind` uses the placeholder names twig, plank and log (GDD section 10).
- `StraightLineChase` is the simple rule proposed in the GDD. A smarter rule that goes
  around reed clumps would be a second `ChaseStrategy`, with no change to `Predator`.
- Four places in the model still check a class with `instanceof` instead of asking the
  object: `Pond.surfaceAt` (FloatingObject), `Pond.isInReed` (Reed), and `TurnEngine`
  collecting pickups (Pickup) and letting predators act (Predator). Each has a
  polymorphic fix, like the ones `blocksLine`, `isWon` and the visitor already made;
  they are left for a clean-up. In the view, only `FxApp` and `LossSummary` check for
  `Lost`, because the game over screen needs its reason.
- Undo is a stretch goal and is not modelled. If it is built, a turn's changes could be
  recorded as commands that can be reversed, without changing the classes above.
- Method lists show the operations that matter for the design. Getters, setters and
  constructors are left out.

Changed in version 4, to match the code:

- `ElementVisitor` added, with `Element.accept` in every concrete element (Visitor
  pattern).
- `LevelState.isWon` added; nothing checks for `Won` by class any more.
- The predators are written: `Predator.act` (a Template method), `getDamage` and
  `canEnter` in `Snake`, `Bird` and `Fish`, and `ChaseStrategy.nextPosition` takes
  points instead of the predator and the frog. `Pond.isInReed` added for the snake.
- The old section 4 is split into four: loading and the controller (4), the screens
  (5), the level screen's parts and input (6), and drawing the river (7).
  `GameController.getLevel` and `getSession` are listed.
- `FxApp` lists its real screen methods. `HowToPlayScreen`, `GalleryScreen`,
  `LevelSummary` and `LossSummary` added.
- `FxLevelView` is split into `LevelHud`, `ControlPanel` (with `PanelCard`,
  `ThrowCard` and `MoveCard`), `MessageBar` (with `MessageLog`), `RiverRenderer`,
  `MotionTracker`, `Scenery`, `Looks` and `ElementLook` (with `Pose` and `Layer`),
  `Banner` and `HurtFlash`. `FxInputHandler` depends on the new `TurnFeedback`
  interface. `FxLevelView.toPixels` and `toFraction` moved to `PixelMapping`.
- No class is marked `<<planned>>` any more. The patterns table gains Visitor and a
  table of design principles.

Changed in version 3, to match the code:

- `Element.reactTo(Ripple, Pond)` became `reactTo(Vec2 push, Level level)`, called once
  per element with the combined push (agreed on pull request #9). `onRipple` changed to
  match, and `TurnEngine.objectsReact` takes the `Level`.
- `Element.isSolid` and `Pond.isClearFor` added for blocked pushes.
- `Element.blocksLine` added and overridden by `Reed`, so `Pond.reedBetween` no longer
  checks for reeds by class. `Pond` refuses a missing frog. `runTurn` skips the
  predators on the turn the frog wins.
- `AbstractMoveMode` added between `MoveMode` and the three modes.
- `Frog.move` returns whether the frog moved; `spendEnergy` and `standOn` added.
- `ThrowBag.take` takes the throw target; `count` added.
- `EndRules.hasWon` added; `evaluate` returns the current state when the level goes on.
- `Pond.surfaceAt` returns an `Optional`; `addRipple` and `removeFadedRipples` added.
  `ElementOrder` added. `Area` stores top and bottom instead of a `Rect`. `AreaType` is
  listed top to bottom.
- `LevelLoader.load` takes a `Rank` and can read from any `Reader`. `ElementFactory`
  gained `register`, `knows`, `defaultSize` and its `Creator`.
- `GameSession.completeLevel` returns the XP. `GameController` gained `startLevel`,
  `hasNextLevel`, `addListener` and `getXpGained`.
- `Vec2` lists `minus`, `scale`, `normalised` and `dot`. `Launcher` and `Balance` added.
- Classes not written yet are marked `<<planned>>`.

Changed in version 2, to match Draft 3 of the GDD:

- Reed clumps are a `Reed` element instead of an area type; `AreaType` lost `REEDS`.
- `Ripple.reaches` became `passes`, which is true once per element, when the ring passes
  it. `Pond.reedBetween` supports the reed shadow rule.
- `LoseReason` lost `NO_MOVES`: a level is lost only on health, energy or the turn limit.
- `Pond.WIDTH` and `HEIGHT` fix the play area's 3:2 shape; `Element.getRadius` added.
- The console classes (`ConsoleApp`, `ConsoleView`, `CommandParser`) are removed. The
  title, level complete and game over screens are added.
- `Level` is now listed in the GDD as a shared class, not an interface, so the two
  documents agree.
