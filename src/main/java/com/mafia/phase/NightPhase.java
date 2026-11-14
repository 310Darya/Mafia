package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;

import java.util.List;

/**
 * Фаза «Ночь». Активные роли совершают свои ночные действия.
 */
public class NightPhase implements GamePhase {

    @Override
    public String getName() {
        return "Ночь";
    }

    @Override
    public void performNightAction(GameContext context, int actorId, Integer targetId) {
        Player actor = context.getPlayerById(actorId);
        if (!actor.isAlive()) {
            throw new InvalidGameActionException("Мертвый игрок не может ходить ночью.");
        }
        Player target = (targetId != null) ? context.getPlayerById(targetId) : null;
        actor.getRole().performNightAction(actor, target, context.getNightContext());
    }

    @Override
    public void nextPhase(GameContext context) {
        List<GameEvent> nightResults = context.getNightResolver().resolve(
                context.getDayNumber(),
                context.getPlayers(),
                context.getNightContext(),
                context.getRandom()
        );
        context.addEvents(nightResults);
        context.resetNightContext();
        context.setPhase(new MorningPhase());
    }
}
