package com.mafia.engine;

import com.mafia.model.GameEvent;
import com.mafia.model.Player;
import com.mafia.model.RoleType;
import com.mafia.role.NightContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Разрешает ночные действия в строгом порядке приоритетов:
 * 1. Блокировка любовницей.
 * 2. Защита доктора (если он не заблокирован).
 * 3. Выстрел мафии (если стреляющий не заблокирован и цель не защищена доктором).
 * 4. Проверка комиссара (если комиссар не заблокирован).
 */
public class NightResolver {

    /**
     * Обрабатывает все накопленные за ночь действия и формирует список событий утра.
     *
     * @param dayNumber номер текущего дня
     * @param players   список всех игроков партии
     * @param context   контекст ночных действий
     * @param random    генератор случайных чисел с заданным зерном
     * @return список событий, произошедших за ночь
     */
    public List<GameEvent> resolve(int dayNumber, List<Player> players, NightContext context, Random random) {
        List<GameEvent> events = new ArrayList<>();
        Player blockedPlayer = context.getMistressTarget();

        if (blockedPlayer != null) {
            events.add(GameEvent.privateEvent(
                    dayNumber, "Ночь",
                    "Вы провели ночь в компании любовницы и не смогли выполнить свое действие.",
                    Set.of(blockedPlayer.getId())
            ));
        }

        // 1. Определяем цель лечения доктора
        Player healedPlayer = null;
        Player doctor = findAliveByRole(players, RoleType.DOCTOR);
        if (doctor != null && context.getDoctorTarget() != null) {
            boolean isDoctorBlocked = blockedPlayer != null && blockedPlayer.getId() == doctor.getId();
            if (!isDoctorBlocked) {
                healedPlayer = context.getDoctorTarget();
            }
        }

        // 2. Определяем жертву мафии (учитываем только голоса незаблокированных мафиози)
        Player mafiaVictim = chooseMafiaVictim(context, blockedPlayer, random);

        if (mafiaVictim != null) {
            if (healedPlayer != null && healedPlayer.getId() == mafiaVictim.getId()) {
                events.add(GameEvent.publicEvent(
                        dayNumber, "Утро",
                        "Ночью на игрока " + mafiaVictim.getName() + " было совершено покушение, но доктор спас ему жизнь!"
                ));
            } else {
                mafiaVictim.kill();
                events.add(GameEvent.publicEvent(
                        dayNumber, "Утро",
                        "Этой ночью был убит игрок " + mafiaVictim.getName() + "."
                ));
            }
        } else {
            events.add(GameEvent.publicEvent(
                    dayNumber, "Утро",
                    "Ночь прошла спокойно, никто не погиб."
            ));
        }

        // 3. Обрабатываем проверку комиссара
        Player commissar = findAliveByRole(players, RoleType.COMMISSAR);
        Player checkedTarget = context.getCommissarTarget();
        if (commissar != null && checkedTarget != null) {
            boolean isCommissarBlocked = blockedPlayer != null && blockedPlayer.getId() == commissar.getId();
            if (!isCommissarBlocked) {
                boolean isMafia = checkedTarget.getRole().getType().isMafiaTeam();
                commissar.getKnowledge().recordCommissarCheck(checkedTarget.getId(), isMafia);
                String resultText = isMafia ? "является МАФИЕЙ!" : "мирный житель.";
                events.add(GameEvent.privateEvent(
                        dayNumber, "Ночь",
                        "Результат проверки: игрок " + checkedTarget.getName() + " — " + resultText,
                        Set.of(commissar.getId())
                ));
            }
        }

        return events;
    }

    private Player chooseMafiaVictim(NightContext context, Player blockedPlayer, Random random) {
        Map<Player, Integer> voteCounts = new HashMap<>();
        for (Map.Entry<Integer, Player> entry : context.getMafiaVotes().entrySet()) {
            int mafiaId = entry.getKey();
            if (blockedPlayer != null && blockedPlayer.getId() == mafiaId) {
                continue;
            }
            Player target = entry.getValue();
            voteCounts.put(target, voteCounts.getOrDefault(target, 0) + 1);
        }

        if (voteCounts.isEmpty()) {
            return null;
        }

        int maxVotes = voteCounts.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<Player> topTargets = voteCounts.entrySet().stream()
                .filter(e -> e.getValue() == maxVotes)
                .map(Map.Entry::getKey)
                .toList();

        return topTargets.get(random.nextInt(topTargets.size()));
    }

    private Player findAliveByRole(List<Player> players, RoleType roleType) {
        return players.stream()
                .filter(p -> p.isAlive() && p.getRole().getType() == roleType)
                .findFirst()
                .orElse(null);
    }
}
