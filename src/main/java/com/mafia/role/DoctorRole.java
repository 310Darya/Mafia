package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Роль доктора. Ночью лечит выбранного игрока, спасая его от покушения мафии.
 * По правилам не может лечить одного и того же игрока две ночи подряд.
 */
public class DoctorRole implements Role {
    private Integer lastHealedPlayerId = null;

    @Override
    public RoleType getType() {
        return RoleType.DOCTOR;
    }

    @Override
    public void performNightAction(Player actor, Player target, NightContext context) {
        validateAlive(actor, target);
        if (lastHealedPlayerId != null && lastHealedPlayerId == target.getId()) {
            throw new InvalidGameActionException("Доктор не может лечить одного и того же игрока две ночи подряд.");
        }
        lastHealedPlayerId = target.getId();
        context.setDoctorTarget(target);
    }
}
