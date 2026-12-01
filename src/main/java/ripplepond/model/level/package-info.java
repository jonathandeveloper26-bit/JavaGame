/**
 * Levels: the pond a level is played in, the turns played on it, and the rules that
 * decide whether the frog has won or lost.
 * <p>
 * A {@link ripplepond.model.level.Level} holds the {@link ripplepond.model.level.Pond}
 * and its {@link ripplepond.model.level.Area}s (start bank, water and far bank), along
 * with the frog's throw bag and the turn limit. The current {@link ripplepond.model.level.LevelState}
 * ({@code InProgress}, {@code Won} or {@code Lost}) decides whether a turn may be played.
 * {@link ripplepond.model.level.TurnEngine} runs one turn in five steps: throw, ripples
 * spread, objects react, the frog moves and predators act. {@link ripplepond.model.level.EndRules}
 * then decides whether the level has been won or lost, and why.
 */
package ripplepond.model.level;