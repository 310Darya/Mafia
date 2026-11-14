package com.mafia.engine;

import com.mafia.model.GameEvent;
import com.mafia.model.Player;
import com.mafia.phase.GamePhase;
import com.mafia.role.NightContext;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Контекст игровой партии, предоставляющий фазам (состояниям)
 * доступ к игрокам, журналу событий и переключению фаз.
 */
public interface GameContext {

    int getDayNumber();

    void incrementDay();

    List<Player> getPlayers();

    List<Player> getAlivePlayers();

    Player getPlayerById(int id);

    void addEvent(GameEvent event);

    void addEvents(List<GameEvent> events);

    void setPhase(GamePhase nextPhase);

    NightContext getNightContext();

    void resetNightContext();

    NightResolver getNightResolver();

    Random getRandom();

    Map<Integer, Integer> getCurrentVotes();

    void clearVotes();

    Set<Integer> getVoteCandidates();

    void setVoteCandidates(Set<Integer> candidates);

    boolean isRevote();

    void setRevote(boolean revote);

    GameWinner checkWinner();
}
