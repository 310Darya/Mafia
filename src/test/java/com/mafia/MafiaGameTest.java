package com.mafia;

import com.mafia.engine.GameWinner;
import com.mafia.engine.MafiaGame;
import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MafiaGameTest {

    private MafiaGame createGame(long seed) {
        return new MafiaGame(
                List.of("Игрок1", "Игрок2", "Игрок3", "Игрок4", "Игрок5", "Игрок6"),
                List.of(RoleType.MAFIA, RoleType.COMMISSAR, RoleType.DOCTOR, RoleType.MISTRESS, RoleType.CIVILIAN, RoleType.CIVILIAN),
                seed
        );
    }

    private Player byRole(MafiaGame game, RoleType type) {
        return game.getPlayers().stream().filter(p -> p.getRole().getType() == type).findFirst().orElseThrow();
    }

    @Test
    void testInitFailsOnSizeMismatch() {
        assertThrows(InvalidGameActionException.class, () -> new MafiaGame(List.of("А", "Б", "В", "Г"), List.of(RoleType.MAFIA), 1L));
    }

    @Test
    void testInitFailsOnLessThanFourPlayers() {
        assertThrows(InvalidGameActionException.class, () -> new MafiaGame(List.of("А", "Б", "В"), List.of(RoleType.MAFIA, RoleType.CIVILIAN, RoleType.CIVILIAN), 1L));
    }

    @Test
    void testInitialState() {
        MafiaGame game = createGame(10L);
        assertEquals("Ночь", game.getCurrentPhase().getName());
        assertEquals(1, game.getDayNumber());
        assertEquals(GameWinner.IN_PROGRESS, game.checkWinner());
    }

    @Test
    void testMafiaKnowsTeammates() {
        MafiaGame game = new MafiaGame(List.of("А", "Б", "В", "Г", "Д", "Е"),
                List.of(RoleType.MAFIA, RoleType.MAFIA, RoleType.CIVILIAN, RoleType.CIVILIAN, RoleType.CIVILIAN, RoleType.CIVILIAN), 77L);
        var m = game.getPlayers().stream().filter(p -> p.getRole().getType() == RoleType.MAFIA).toList();
        assertTrue(m.get(0).getKnowledge().getKnownRoles().containsKey(m.get(1).getId()));
    }

    @Test
    void testMafiaCannotShootTeammate() {
        MafiaGame game = new MafiaGame(List.of("А", "Б", "В", "Г", "Д", "Е"),
                List.of(RoleType.MAFIA, RoleType.MAFIA, RoleType.CIVILIAN, RoleType.CIVILIAN, RoleType.CIVILIAN, RoleType.CIVILIAN), 77L);
        var m = game.getPlayers().stream().filter(p -> p.getRole().getType() == RoleType.MAFIA).toList();
        assertThrows(InvalidGameActionException.class, () -> game.performNightAction(m.get(0).getId(), m.get(1).getId()));
    }

    @Test
    void testCivilianNoNightAction() {
        MafiaGame game = createGame(10L);
        assertThrows(InvalidGameActionException.class, () -> game.performNightAction(byRole(game, RoleType.CIVILIAN).getId(), byRole(game, RoleType.MAFIA).getId()));
    }

    @Test
    void testCommissarCannotCheckSelf() {
        MafiaGame game = createGame(10L);
        Player c = byRole(game, RoleType.COMMISSAR);
        assertThrows(InvalidGameActionException.class, () -> game.performNightAction(c.getId(), c.getId()));
    }

    @Test
    void testMistressCannotVisitSelf() {
        MafiaGame game = createGame(10L);
        Player m = byRole(game, RoleType.MISTRESS);
        assertThrows(InvalidGameActionException.class, () -> game.performNightAction(m.getId(), m.getId()));
    }

    @Test
    void testDoctorCannotHealSameTwiceInARow() {
        MafiaGame game = createGame(10L);
        Player doc = byRole(game, RoleType.DOCTOR);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(doc.getId(), civ.getId());
        for (int i = 0; i < 5; i++) game.nextPhase();
        assertThrows(InvalidGameActionException.class, () -> game.performNightAction(doc.getId(), civ.getId()));
    }

    @Test
    void testDoctorSavesVictim() {
        MafiaGame game = createGame(10L);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(byRole(game, RoleType.MAFIA).getId(), civ.getId());
        game.performNightAction(byRole(game, RoleType.DOCTOR).getId(), civ.getId());
        game.nextPhase();
        assertTrue(civ.isAlive());
    }

    @Test
    void testMafiaKillsUnprotected() {
        MafiaGame game = createGame(10L);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(byRole(game, RoleType.MAFIA).getId(), civ.getId());
        game.nextPhase();
        assertFalse(civ.isAlive());
    }

    @Test
    void testMistressBlocksMafia() {
        MafiaGame game = createGame(10L);
        Player mafia = byRole(game, RoleType.MAFIA);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(mafia.getId(), civ.getId());
        game.performNightAction(byRole(game, RoleType.MISTRESS).getId(), mafia.getId());
        game.nextPhase();
        assertTrue(civ.isAlive());
    }

    @Test
    void testMistressBlocksDoctor() {
        MafiaGame game = createGame(10L);
        Player doc = byRole(game, RoleType.DOCTOR);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(byRole(game, RoleType.MAFIA).getId(), civ.getId());
        game.performNightAction(doc.getId(), civ.getId());
        game.performNightAction(byRole(game, RoleType.MISTRESS).getId(), doc.getId());
        game.nextPhase();
        assertFalse(civ.isAlive());
    }

    @Test
    void testCommissarPrivateKnowledgeAndLog() {
        MafiaGame game = createGame(10L);
        Player com = byRole(game, RoleType.COMMISSAR);
        Player mafia = byRole(game, RoleType.MAFIA);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(com.getId(), mafia.getId());
        game.nextPhase();
        assertEquals(Boolean.TRUE, com.getKnowledge().getCheckedMafiaStatus().get(mafia.getId()));
        assertTrue(game.getEventLogForPlayer(com.getId()).stream().anyMatch(e -> e.description().contains("Результат проверки")));
        assertFalse(game.getEventLogForPlayer(civ.getId()).stream().anyMatch(e -> e.description().contains("Результат проверки")));
    }

    @Test
    void testSpeakForbiddenAtNight() {
        MafiaGame game = createGame(10L);
        assertThrows(InvalidGameActionException.class, () -> game.speak(byRole(game, RoleType.CIVILIAN).getId(), "Текст"));
    }

    @Test
    void testVoteForbiddenDuringDiscussion() {
        MafiaGame game = createGame(10L);
        game.nextPhase();
        game.nextPhase();
        assertThrows(InvalidGameActionException.class, () -> game.vote(game.getPlayers().get(0).getId(), game.getPlayers().get(1).getId()));
    }

    @Test
    void testVotingExecutesAndCiviliansWin() {
        MafiaGame game = createGame(10L);
        Player mafia = byRole(game, RoleType.MAFIA);
        game.nextPhase();
        game.nextPhase();
        game.nextPhase();
        game.getAlivePlayers().stream().filter(p -> p.getId() != mafia.getId()).forEach(v -> game.vote(v.getId(), mafia.getId()));
        game.nextPhase();
        game.nextPhase();
        assertFalse(mafia.isAlive());
        assertEquals(GameWinner.CIVILIANS, game.checkWinner());
    }

    @Test
    void testTieVoteTriggersRevoteAndCancelsOnSecondTie() {
        MafiaGame game = createGame(10L);
        game.nextPhase();
        game.nextPhase();
        game.nextPhase();
        var a = game.getAlivePlayers();
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 3; i++) game.vote(a.get(i).getId(), a.get(0).getId());
            for (int i = 3; i < 6; i++) game.vote(a.get(i).getId(), a.get(1).getId());
            game.nextPhase();
        }
        game.nextPhase();
        assertTrue(a.get(0).isAlive() && a.get(1).isAlive());
        assertEquals(2, game.getDayNumber());
    }

    @Test
    void testDeadCannotSpeakOrVote() {
        MafiaGame game = createGame(10L);
        Player victim = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(byRole(game, RoleType.MAFIA).getId(), victim.getId());
        game.nextPhase();
        game.nextPhase();
        assertThrows(InvalidGameActionException.class, () -> game.speak(victim.getId(), "Ау"));
        game.nextPhase();
        assertThrows(InvalidGameActionException.class, () -> game.vote(victim.getId(), byRole(game, RoleType.MAFIA).getId()));
    }

    @Test
    void testMafiaWinsOnParity() {
        MafiaGame game = new MafiaGame(List.of("М1", "П1", "П2", "П3"),
                List.of(RoleType.MAFIA, RoleType.CIVILIAN, RoleType.CIVILIAN, RoleType.CIVILIAN), 5L);
        Player civ = byRole(game, RoleType.CIVILIAN);
        game.performNightAction(byRole(game, RoleType.MAFIA).getId(), civ.getId());
        game.nextPhase();
        game.nextPhase();
        game.nextPhase();
        Player nextCiv = game.getAlivePlayers().stream().filter(p -> !p.getRole().getType().isMafiaTeam()).findFirst().orElseThrow();
        game.getAlivePlayers().forEach(v -> game.vote(v.getId(), nextCiv.getId()));
        game.nextPhase();
        game.nextPhase();
        assertEquals(GameWinner.MAFIA, game.checkWinner());
    }

    @Test
    void testNextPhaseAfterGameOverThrows() {
        MafiaGame game = createGame(10L);
        Player mafia = byRole(game, RoleType.MAFIA);
        game.nextPhase();
        game.nextPhase();
        game.nextPhase();
        game.getAlivePlayers().forEach(v -> game.vote(v.getId(), mafia.getId()));
        game.nextPhase();
        game.nextPhase();
        assertThrows(InvalidGameActionException.class, game::nextPhase);
    }

    @Test
    void testDeterministicSeededSimulation() {
        assertEquals(runSim(999L), runSim(999L));
    }

    private List<GameEvent> runSim(long seed) {
        MafiaGame game = createGame(seed);
        Random rnd = new Random(seed + 50);
        while (game.checkWinner() == GameWinner.IN_PROGRESS && game.getDayNumber() <= 20) {
            if ("Ночь".equals(game.getCurrentPhase().getName())) {
                for (Player a : game.getAlivePlayers()) {
                    if (!a.getRole().hasNightAction()) continue;
                    var t = game.getAlivePlayers().stream()
                            .filter(p -> a.getRole().getType() != RoleType.MAFIA || !p.getRole().getType().isMafiaTeam())
                            .filter(p -> (a.getRole().getType() != RoleType.COMMISSAR && a.getRole().getType() != RoleType.MISTRESS) || p.getId() != a.getId())
                            .toList();
                    if (!t.isEmpty()) {
                        try {
                            game.performNightAction(a.getId(), t.get(rnd.nextInt(t.size())).getId());
                        } catch (InvalidGameActionException ignored) {
                        }
                    }
                }
                game.nextPhase();
            } else if ("Обсуждение".equals(game.getCurrentPhase().getName())) {
                game.speak(game.getAlivePlayers().get(0).getId(), "Ход");
                game.nextPhase();
            } else if ("Голосование".equals(game.getCurrentPhase().getName())) {
                var c = List.copyOf(game.getVoteCandidates());
                game.getAlivePlayers().forEach(v -> game.vote(v.getId(), c.get(rnd.nextInt(c.size()))));
                game.nextPhase();
            } else {
                game.nextPhase();
            }
        }
        return game.getFullEventLog();
    }
}