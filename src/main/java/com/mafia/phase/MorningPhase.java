package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.engine.GameWinner;
import com.mafia.model.GameEvent;

/**
 * Фаза «Утро». Проверяет условия победы после ночных событий и открывает день.
 */
public class MorningPhase implements GamePhase {

    @Override
    public String getName() {
        return "Утро";
    }

    @Override
    public void nextPhase(GameContext context) {
        GameWinner winner = context.checkWinner();
        if (winner != GameWinner.IN_PROGRESS) {
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Партия завершена! Результат: " + winner.getDescription()
            ));
            context.setPhase(new GameOverPhase());
            return;
        }
        context.addEvent(GameEvent.publicEvent(
                context.getDayNumber(), getName(),
                "Город просыпается. Начинается дневное обсуждение."
        ));
        context.setPhase(new DiscussionPhase());
    }
}
