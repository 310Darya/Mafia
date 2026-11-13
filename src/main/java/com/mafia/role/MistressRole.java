package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Роль любовницы. Ночью блокирует ночное действие выбранного игрока.
 */
public class MistressRole implements Role {
    private Integer lastVisitedPlayerId = null;

    @Override
    public RoleType getType() {
        return RoleType.MISTRESS;
    }

    @Override
    public void performNightAction(Player actor, Player target, NightContext context) {
        validateAlive(actor, target);
        if (actor.getId() == target.getId()) {
            throw new InvalidGameActionException("Любовница не может выбрать саму себя.");
        }
        if (lastVisitedPlayerId != null && lastVisitedPlayerId == target.getId()) {
            throw new InvalidGameActionException("Любовница не может посещать одного игрока две ночи подряд.");
        }
        lastVisitedPlayerId = target.getId();
        context.setMistressTarget(target);
    }
}
