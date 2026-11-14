package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.model.InvalidGameActionException;

/**
 * Интерфейс паттерна «Состояние» (State), представляющий текущую фазу партии.
 */
public interface GamePhase {

    /**
     * Возвращает название текущей фазы.
     */
    String getName();

    /**
     * Регистрирует ночное действие игрока (разрешено только в фазе Ночи).
     */
    default void performNightAction(GameContext context, int actorId, Integer targetId) {
        throw new InvalidGameActionException("Ночные действия запрещены в фазе: " + getName());
    }

    /**
     * Фиксирует высказывание или подозрение игрока (разрешено только в фазе Обсуждения).
     */
    default void speak(GameContext context, int actorId, String message) {
        throw new InvalidGameActionException("Обсуждение запрещено в фазе: " + getName());
    }

    /**
     * Регистрирует голос игрока против кандидата (разрешено только в фазе Голосования).
     */
    default void vote(GameContext context, int voterId, int targetId) {
        throw new InvalidGameActionException("Голосование запрещено в фазе: " + getName());
    }

    /**
     * Завершает текущую фазу, применяет её итоги и переводит игру в следующую фазу.
     */
    void nextPhase(GameContext context);
}
