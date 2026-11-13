package com.mafia.role;

import com.mafia.model.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Контекст ночных действий текущего раунда.
 * Накапливает выборы всех активных ролей до фазы разрешения конфликтов.
 */
public class NightContext {
    private Player mistressTarget;
    private Player doctorTarget;
    private Player commissarTarget;
    private Player commissarActor;
    private final Map<Integer, Player> mafiaVotes = new HashMap<>();

    public void setMistressTarget(Player target) {
        this.mistressTarget = target;
    }

    public Player getMistressTarget() {
        return mistressTarget;
    }

    public void setDoctorTarget(Player target) {
        this.doctorTarget = target;
    }

    public Player getDoctorTarget() {
        return doctorTarget;
    }

    public void setCommissarAction(Player actor, Player target) {
        this.commissarActor = actor;
        this.commissarTarget = target;
    }

    public Player getCommissarActor() {
        return commissarActor;
    }

    public Player getCommissarTarget() {
        return commissarTarget;
    }

    public void addMafiaVote(int mafiaId, Player target) {
        mafiaVotes.put(mafiaId, target);
    }

    public Map<Integer, Player> getMafiaVotes() {
        return mafiaVotes;
    }
}
