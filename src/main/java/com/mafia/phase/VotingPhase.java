package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Фаза «Голосование». Игроки голосуют против кандидатов.
 * При равенстве голосов назначается повторное голосование между лидерами.
 */
public class VotingPhase implements GamePhase {

    @Override
    public String getName() {
        return "Голосование";
    }

    @Override
    public void vote(GameContext context, int voterId, int targetId) {
        Player voter = context.getPlayerById(voterId);
        if (!voter.isAlive()) {
            throw new InvalidGameActionException("Мертвый игрок не может голосовать.");
        }
        Player target = context.getPlayerById(targetId);
        if (!target.isAlive()) {
            throw new InvalidGameActionException("Нельзя голосовать против выбывшего игрока.");
        }
        if (!context.getVoteCandidates().contains(targetId)) {
            throw new InvalidGameActionException("Этот игрок не входит в список кандидатов на текущем голосовании.");
        }
        context.getCurrentVotes().put(voterId, targetId);
        context.addEvent(GameEvent.publicEvent(
                context.getDayNumber(), getName(),
                voter.getName() + " голосует против " + target.getName() + "."
        ));
    }

    @Override
    public void nextPhase(GameContext context) {
        Map<Integer, Integer> votes = context.getCurrentVotes();
        if (votes.isEmpty()) {
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Никто не проголосовал. Казнь отменяется."
            ));
            context.setPhase(new ExecutionPhase(null));
            return;
        }

        Map<Integer, Integer> tally = new HashMap<>();
        for (Integer targetId : votes.values()) {
            tally.put(targetId, tally.getOrDefault(targetId, 0) + 1);
        }

        int maxVotes = tally.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<Integer> leaders = tally.entrySet().stream()
                .filter(e -> e.getValue() == maxVotes)
                .map(Map.Entry::getKey)
                .toList();

        if (leaders.size() == 1) {
            Player victim = context.getPlayerById(leaders.get(0));
            context.setPhase(new ExecutionPhase(victim));
            return;
        }

        if (!context.isRevote()) {
            Set<Integer> leaderSet = leaders.stream().collect(Collectors.toSet());
            context.clearVotes();
            context.setRevote(true);
            context.setVoteCandidates(leaderSet);
            String names = leaders.stream()
                    .map(id -> context.getPlayerById(id).getName())
                    .collect(Collectors.joining(", "));
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Равенство голосов! Назначается повторное голосование между: " + names + "."
            ));
        } else {
            context.addEvent(GameEvent.publicEvent(
                    context.getDayNumber(), getName(),
                    "Повторное голосование снова завершилось ничьей. Никто не будет казнен."
            ));
            context.setPhase(new ExecutionPhase(null));
        }
    }
}
