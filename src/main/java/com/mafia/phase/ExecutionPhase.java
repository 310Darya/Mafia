package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.engine.GameWinner;
import com.mafia.model.GameEvent;
import com.mafia.model.Player;

/**
 * Фаза «Казнь». Приводит в исполнение решение дневного голосования,
 * проверяет победу и переводит игру в следующую ночь.
 */
public class ExecutionPhase implements GamePhase {
    private final Player victim;

    public ExecutionPhase(Player victim) {
        this.victim = victim;
    }

    @Override
    public String getName() {
        return "Казнь";
    }

    @Override
    public void nextPhase(GameContext context) {
        if (victim != null) {
            victim.kill();
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "По итогам голосования город казнил игрока " + victim.getName()
                            + " (роль: " + victim.getRole().getType().getTitle() + ")."
            ));
        } else {
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Днем никто не был казнен."
            ));
        }

        GameWinner winner = context.checkWinner();
        if (winner != GameWinner.IN_PROGRESS) {
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Партия завершена! Результат: " + winner.getDescription()
            ));
            context.setPhase(new GameOverPhase());
            return;
        }

        context.incrementDay();
        context.addEvent(GameEvent.publicEvent(
                context.getDayNumber(), "Ночь",
                "Наступает ночь №" + context.getDayNumber() + ". Город засыпает."
        ));
        context.setPhase(new NightPhase());
    }
}
