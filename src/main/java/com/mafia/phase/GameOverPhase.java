package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.model.InvalidGameActionException;

/**
 * Финальное состояние партии после победы одной из сторон.
 */
public class GameOverPhase implements GamePhase {

    @Override
    public String getName() {
        return "Игра окончена";
    }

    @Override
    public void nextPhase(GameContext context) {
        throw new InvalidGameActionException("Партия уже завершена, переход к следующей фазе невозможен.");
    }
}
