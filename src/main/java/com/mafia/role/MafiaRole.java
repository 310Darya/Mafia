package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Роль мафии. Ночью голосует за убийство одного из мирных игроков.
 */
public class MafiaRole implements Role {

    @Override
    public RoleType getType() {
        return RoleType.MAFIA;
    }

    @Override
    public void performNightAction(Player actor, Player target, NightContext context) {
        validateAlive(actor, target);
        if (target.getRole().getType().isMafiaTeam()) {
            throw new InvalidGameActionException("Мафия не может стрелять в своего напарника.");
        }
        context.addMafiaVote(actor.getId(), target);
    }
}
