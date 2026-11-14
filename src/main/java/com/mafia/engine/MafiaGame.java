package com.mafia.engine;


import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;
import com.mafia.phase.GamePhase;
import com.mafia.phase.NightPhase;
import com.mafia.role.CivilianRole;
import com.mafia.role.CommissarRole;
import com.mafia.role.DoctorRole;
import com.mafia.role.MafiaRole;
import com.mafia.role.MistressRole;
import com.mafia.role.NightContext;
import com.mafia.role.Role;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Главный управляющий класс партии в «Мафию».
 * Реализует контекст игры, управляет текущим состоянием (фазой) и журналом событий.
 */
public class MafiaGame implements GameContext {
    private final List<Player> players = new ArrayList<>();
    private final List<GameEvent> eventLog = new ArrayList<>();
    private final Random random;
    private final NightResolver nightResolver;

    private GamePhase currentPhase;
    private NightContext nightContext;
    private int dayNumber;

    private final Map<Integer, Integer> currentVotes = new HashMap<>();
    private Set<Integer> voteCandidates = new HashSet<>();
    private boolean revote = false;

    /**
     * Создает новую партию с заданным списком имен игроков, набором ролей и зерном случайности.
     *
     * @param playerNames имена участников партии
     * @param roles       список типов ролей (размер должен совпадать с количеством игроков)
     * @param seed        зерно генератора случайных чисел для воспроизводимости партии
     */
    public MafiaGame(List<String> playerNames, List<RoleType> roles, long seed) {
        if (playerNames == null || roles == null || playerNames.size() != roles.size()) {
            throw new InvalidGameActionException("Количество имен игроков должно совпадать с количеством ролей.");
        }
        if (playerNames.size() < 4) {
            throw new InvalidGameActionException("Для начала партии требуется минимум 4 игрока.");
        }

        this.random = new Random(seed);
        this.nightResolver = new NightResolver();
        this.nightContext = new NightContext();
        this.dayNumber = 1;

        List<RoleType> shuffledRoles = new ArrayList<>(roles);
        Collections.shuffle(shuffledRoles, this.random);

        for (int i = 0; i < playerNames.size(); i++) {
            int id = i + 1;
            Role roleInstance = createRoleInstance(shuffledRoles.get(i));
            players.add(new Player(id, playerNames.get(i), roleInstance));
        }

        shareMafiaKnowledge();

        this.currentPhase = new NightPhase();
        addEvent(GameEvent.publicEvent(
                dayNumber, currentPhase.getName(),
                "Партия началась! Наступает ночь №1. Город засыпает."
        ));
    }

    private Role createRoleInstance(RoleType type) {
        return switch (type) {
            case CIVILIAN -> new CivilianRole();
            case MAFIA -> new MafiaRole();
            case COMMISSAR -> new CommissarRole();
            case DOCTOR -> new DoctorRole();
            case MISTRESS -> new MistressRole();
        };
    }

    private void shareMafiaKnowledge() {
        List<Player> mafiaMembers = players.stream()
                .filter(p -> p.getRole().getType().isMafiaTeam())
                .toList();
        Set<Integer> mafiaIds = mafiaMembers.stream()
                .map(Player::getId)
                .collect(Collectors.toSet());

        for (Player member : mafiaMembers) {
            for (Player teammate : mafiaMembers) {
                member.getKnowledge().recordKnownRole(teammate.getId(), teammate.getRole().getType());
            }
        }

        if (!mafiaIds.isEmpty()) {
            String names = mafiaMembers.stream().map(Player::getName).collect(Collectors.joining(", "));
            addEvent(GameEvent.privateEvent(
                    1, "Знакомство",
                    "Члены мафии знают друг друга: " + names + ".",
                    mafiaIds
            ));
        }
    }

    /**
     * Выполняет ночное действие от имени указанного игрока.
     */
    public void performNightAction(int actorId, Integer targetId) {
        currentPhase.performNightAction(this, actorId, targetId);
    }

    /**
     * Публикует реплику игрока в фазе дневного обсуждения.
     */
    public void speak(int actorId, String message) {
        currentPhase.speak(this, actorId, message);
    }

    /**
     * Регистрирует голос игрока против кандидата в фазе голосования.
     */
    public void vote(int voterId, int targetId) {
        currentPhase.vote(this, voterId, targetId);
    }

    /**
     * Завершает текущую фазу и переводит игру в следующее состояние.
     */
    public void nextPhase() {
        currentPhase.nextPhase(this);
    }

    /**
     * Возвращает текущую фазу партии.
     */
    public GamePhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Возвращает полный журнал всех событий партии.
     */
    public List<GameEvent> getFullEventLog() {
        return Collections.unmodifiableList(eventLog);
    }

    /**
     * Возвращает журнал партии глазами конкретного игрока (только доступные ему события).
     *
     * @param playerId идентификатор игрока
     * @return отфильтрованный список событий
     */
    public List<GameEvent> getEventLogForPlayer(int playerId) {
        getPlayerById(playerId);
        return eventLog.stream()
                .filter(event -> event.isVisibleTo(playerId))
                .toList();
    }

    @Override
    public int getDayNumber() {
        return dayNumber;
    }

    @Override
    public void incrementDay() {
        this.dayNumber++;
    }

    @Override
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    @Override
    public List<Player> getAlivePlayers() {
        return players.stream()
                .filter(Player::isAlive)
                .toList();
    }

    @Override
    public Player getPlayerById(int id) {
        return players.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow(() -> new InvalidGameActionException("Игрок с ID " + id + " не найден."));
    }

    @Override
    public void addEvent(GameEvent event) {
        eventLog.add(event);
    }

    @Override
    public void addEvents(List<GameEvent> events) {
        eventLog.addAll(events);
    }

    @Override
    public void setPhase(GamePhase nextPhase) {
        this.currentPhase = nextPhase;
    }

    @Override
    public NightContext getNightContext() {
        return nightContext;
    }

    @Override
    public void resetNightContext() {
        this.nightContext = new NightContext();
    }

    @Override
    public NightResolver getNightResolver() {
        return nightResolver;
    }

    @Override
    public Random getRandom() {
        return random;
    }

    @Override
    public Map<Integer, Integer> getCurrentVotes() {
        return currentVotes;
    }

    @Override
    public void clearVotes() {
        currentVotes.clear();
    }

    @Override
    public Set<Integer> getVoteCandidates() {
        return Collections.unmodifiableSet(voteCandidates);
    }

    @Override
    public void setVoteCandidates(Set<Integer> candidates) {
        this.voteCandidates = new HashSet<>(candidates);
    }

    @Override
    public boolean isRevote() {
        return revote;
    }

    @Override
    public void setRevote(boolean revote) {
        this.revote = revote;
    }

    @Override
    public GameWinner checkWinner() {
        long aliveMafia = players.stream()
                .filter(p -> p.isAlive() && p.getRole().getType().isMafiaTeam())
                .count();
        long aliveTown = players.stream()
                .filter(p -> p.isAlive() && !p.getRole().getType().isMafiaTeam())
                .count();

        if (aliveMafia == 0) {
            return GameWinner.CIVILIANS;
        }
        if (aliveMafia >= aliveTown) {
            return GameWinner.MAFIA;
        }
        return GameWinner.IN_PROGRESS;
    }
}
