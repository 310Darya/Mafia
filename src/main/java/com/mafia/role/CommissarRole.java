package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Роль комиссара. Ночью проверяет принадлежность выбранного игрока к мафии.
 */
public class CommissarRole implements Role {

    @Override
    public RoleType getType() {
        return RoleType.COMMISSAR;
    }

    @Override
    public void performNightAction(Player actor, Player target, NightContext context) {
        validateAlive(actor, target);
        if (actor.getId() == target.getId()) {
            throw new InvalidGameActionException("Комиссар не может проверять самого себя.");
        }
        context.setCommissarAction(actor, target);
    }
}
