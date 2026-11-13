package com.mafia.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Знания игрока о других участниках партии
 */
public class PlayerKnowledge {
    private final Map<Integer, RoleType> knownRoles = new HashMap<>();
    private final Map<Integer, Boolean> checkedMafiaStatus = new HashMap<>();
    private final Set<Integer> blockedPlayersHistory = new HashSet<>();

    /**
     * Запись точно известной игроку роли другого участника (или свою).
     */
    public void recordKnownRole(int targetId, RoleType role) {
        knownRoles.put(targetId, role);
    }

    /**
     * Запись результата ночной проверки комиссара.
     */
    public void recordCommissarCheck(int targetId, boolean isMafia) {
        checkedMafiaStatus.put(targetId, isMafia);
    }

    /**
     * Фиксирует игрока, заблокированного любовницей.
     */
    public void recordBlockedPlayer(int targetId) {
        blockedPlayersHistory.add(targetId);
    }

    /**
     * Возвращает карту известных ролей.
     */
    public Map<Integer, RoleType> getKnownRoles() {
        return Collections.unmodifiableMap(knownRoles);
    }

    /**
     * Возвращает карту проверенных комиссаром статусов мафии.
     */
    public Map<Integer, Boolean> getCheckedMafiaStatus() {
        return Collections.unmodifiableMap(checkedMafiaStatus);
    }

    /**
     * Возвращает множество идентификаторов заблокированных игроков.
     */
    public Set<Integer> getBlockedPlayersHistory() {
        return Collections.unmodifiableSet(blockedPlayersHistory);
    }
}
