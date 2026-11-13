package com.mafia.model;

import java.util.Set;

/**
 * Событие игровой партии (с контролем видимости)
 *
 * @param dayNumber   номер игрового дня
 * @param phaseName   название фазы, в которой произошло событие
 * @param description  описание события
 * @param observers   набор ID игроков, которым видно это событие
 */
public record GameEvent(int dayNumber, String phaseName, String description, Set<Integer> observers) {

    /**
     * Проверяет, доступно ли данное событие указанному игроку.
     *
      playerId идентификатор игрока, true, если игрок может видеть событие в своем журнале
     */
    public boolean isVisibleTo(int playerId) {
        return observers == null || observers.isEmpty() || observers.contains(playerId);
    }

    /**
     * Создает публичное событие, видимое всем участникам партии.
     */
    public static GameEvent publicEvent(int dayNumber, String phaseName, String description) {
        return new GameEvent(dayNumber, phaseName, description, Set.of());
    }

    /**
     * Создает приватное событие, видимое только указанным игрокам.
     */
    public static GameEvent privateEvent(int dayNumber, String phaseName, String description, Set<Integer> observers) {
        return new GameEvent(dayNumber, phaseName, description, Set.copyOf(observers));
    }
}
