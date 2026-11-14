package com.mafia.phase;

import com.mafia.engine.GameContext;
import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Фаза «Обсуждение». Живые игроки высказывают свои подозрения перед голосованием.
 */
public class DiscussionPhase implements GamePhase {

    @Override
    public String getName() {
        return "Обсуждение";
    }

    @Override
    public void speak(GameContext context, int actorId, String message) {
        Player speaker = context.getPlayerById(actorId);
        if (!speaker.isAlive()) {
            throw new InvalidGameActionException("Мертвый игрок не может участвовать в обсуждении.");
        }
        if (message == null || message.isBlank()) {
            throw new InvalidGameActionException("Сообщение в обсуждении не может быть пустым.");
        }
        context.addEvent(GameEvent.publicEvent(
                context.getDayNumber(), getName(),
                speaker.getName() + " говорит: «" + message + "»"
        ));
    }

    @Override
    public void nextPhase(GameContext context) {
        Set<Integer> aliveIds = context.getAlivePlayers().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
        context.clearVotes();
        context.setRevote(false);
        context.setVoteCandidates(aliveIds);
        context.addEvent(GameEvent.publicEvent(
                context.getDayNumber(), getName(),
                "Обсуждение завершено. Начинается дневное голосование."
        ));
        context.setPhase(new VotingPhase());
    }
}
