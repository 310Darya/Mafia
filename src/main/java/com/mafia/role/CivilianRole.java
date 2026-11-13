package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Роль мирного жителя. Ночью спит и не совершает активных действий.
 */
public class CivilianRole implements Role {

    @Override
    public RoleType getType() {
        return RoleType.CIVILIAN;
    }

    @Override
    public boolean hasNightAction() {
        return false;
    }

    @Override
    public void performNightAction(Player actor, Player target, NightContext context) {
        throw new InvalidGameActionException("Мирный житель не может совершать ночные действия.");
    }
}
