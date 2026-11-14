package com.mafia.ui;

import com.mafia.engine.GameWinner;
import com.mafia.engine.MafiaGame;
import com.mafia.model.GameEvent;
import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Консольный интерфейс для демонстрации работы движка «Мафии».
 * Отделен от игровой механики и отвечает исключительно за ввод-вывод.
 */
public class ConsoleApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Вы можете начать игру «МАФИЯ»");
        System.out.println("Выберите режим запуска:");
        System.out.println("1 — Автоматический демонстрационный прогон партии");
        System.out.println("2 — Ручное пошаговое управление партией из консоли");
        System.out.print("Ваш выбор: ");

        String choice = scanner.nextLine().trim();
        if ("2".equals(choice)) {
            runInteractiveGame(scanner);
        } else {
            runSeededDemo(42L);
        }
    }

    /**
     * Демонстрационная партия
     */
    public static void runSeededDemo(long seed) {
        List<String> names = List.of("Алиса", "Борис", "Виктор", "Галина", "Дмитрий", "Елена");
        List<RoleType> roles = List.of(
                RoleType.MAFIA,
                RoleType.COMMISSAR,
                RoleType.DOCTOR,
                RoleType.MISTRESS,
                RoleType.CIVILIAN,
                RoleType.CIVILIAN
        );

        MafiaGame game = new MafiaGame(names, roles, seed);
        Random botRandom = new Random(seed + 100);

        System.out.println("\n--- Состав игроков (seed = " + seed + ") ---");
        for (Player p : game.getPlayers()) {
            System.out.printf("ID %d: %s — %s%n", p.getId(), p.getName(), p.getRole().getType().getTitle());
        }

        while (game.checkWinner() == GameWinner.IN_PROGRESS && game.getDayNumber() <= 15) {
            String phaseName = game.getCurrentPhase().getName();
            switch (phaseName) {
                case "Ночь" -> {
                    performDemoNightActions(game, botRandom);
                    game.nextPhase();
                }
                case "Утро" -> game.nextPhase();
                case "Обсуждение" -> {
                    List<Player> alive = game.getAlivePlayers();
                    if (!alive.isEmpty()) {
                        Player speaker = alive.get(botRandom.nextInt(alive.size()));
                        Player suspect = alive.get(botRandom.nextInt(alive.size()));
                        game.speak(speaker.getId(), "Я подозреваю игрока " + suspect.getName() + "!");
                    }
                    game.nextPhase();
                }
                case "Голосование" -> {
                    List<Player> alive = game.getAlivePlayers();
                    List<Integer> candidates = List.copyOf(game.getVoteCandidates());
                    for (Player voter : alive) {
                        int targetId = candidates.get(botRandom.nextInt(candidates.size()));
                        game.vote(voter.getId(), targetId);
                    }
                    game.nextPhase();
                }
                case "Казнь" -> game.nextPhase();
            }
        }

        System.out.println("\n=== ПОЛНЫЙ ЖУРНАЛ ПАРТИИ (ДЛЯ ВЕДУЩЕГО) ===");
        for (GameEvent event : game.getFullEventLog()) {
            System.out.printf("[День %d | %s] %s%n", event.dayNumber(), event.phaseName(), event.description());
        }

        Player commissar = game.getPlayers().stream()
                .filter(p -> p.getRole().getType() == RoleType.COMMISSAR)
                .findFirst()
                .orElse(game.getPlayers().get(0));

        System.out.println("\n=== ЖУРНАЛ ГЛАЗАМИ ИГРОКА: " + commissar.getName()
                + " (" + commissar.getRole().getType().getTitle() + ") ===");
        for (GameEvent event : game.getEventLogForPlayer(commissar.getId())) {
            System.out.printf("[День %d | %s] %s%n", event.dayNumber(), event.phaseName(), event.description());
        }
    }

    private static void performDemoNightActions(MafiaGame game, Random random) {
        List<Player> alive = game.getAlivePlayers();
        for (Player actor : alive) {
            if (!actor.getRole().hasNightAction()) {
                continue;
            }
            List<Player> possibleTargets = alive.stream()
                    .filter(target -> {
                        if (actor.getRole().getType() == RoleType.MAFIA) {
                            return !target.getRole().getType().isMafiaTeam();
                        }
                        if (actor.getRole().getType() == RoleType.COMMISSAR
                                || actor.getRole().getType() == RoleType.MISTRESS) {
                            return target.getId() != actor.getId();
                        }
                        return true;
                    })
                    .toList();

            if (!possibleTargets.isEmpty()) {
                Player target = possibleTargets.get(random.nextInt(possibleTargets.size()));
                try {
                    game.performNightAction(actor.getId(), target.getId());
                } catch (InvalidGameActionException ignored) {
                }
            }
        }
    }

    private static void runInteractiveGame(Scanner scanner) {
        List<String> names = List.of("Игрок 1", "Игрок 2", "Игрок 3", "Игрок 4", "Игрок 5");
        List<RoleType> roles = List.of(
                RoleType.MAFIA,
                RoleType.COMMISSAR,
                RoleType.DOCTOR,
                RoleType.MISTRESS,
                RoleType.CIVILIAN
        );
        MafiaGame game = new MafiaGame(names, roles, System.currentTimeMillis());

        System.out.println("\nРоли розданы! Список участников:");
        for (Player p : game.getPlayers()) {
            System.out.printf("ID %d: %s (%s)%n", p.getId(), p.getName(), p.getRole().getType().getTitle());
        }

        int printedEvents = 0;
        while (game.checkWinner() == GameWinner.IN_PROGRESS) {
            List<GameEvent> log = game.getFullEventLog();
            while (printedEvents < log.size()) {
                GameEvent e = log.get(printedEvents++);
                System.out.printf("[День %d | %s] %s%n", e.dayNumber(), e.phaseName(), e.description());
            }

            System.out.println("\nТекущая фаза: " + game.getCurrentPhase().getName());
            System.out.println("Команды: act <actorId> <targetId> | speak <id> <текст> | vote <voterId> <targetId> | next");
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            try {
                String[] parts = line.split("\\s+", 3);
                switch (parts[0].toLowerCase()) {
                    case "act" -> game.performNightAction(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    case "speak" -> game.speak(Integer.parseInt(parts[1]), parts[2]);
                    case "vote" -> game.vote(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    case "next" -> game.nextPhase();
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (Exception ex) {
                System.out.println("Ошибка хода: " + ex.getMessage());
            }
        }

        List<GameEvent> log = game.getFullEventLog();
        while (printedEvents < log.size()) {
            GameEvent e = log.get(printedEvents++);
            System.out.printf("[День %d | %s] %s%n", e.dayNumber(), e.phaseName(), e.description());
        }
    }
}
