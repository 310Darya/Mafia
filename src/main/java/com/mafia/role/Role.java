package com.mafia.role;

import com.mafia.model.InvalidGameActionException;
import com.mafia.model.Player;
import com.mafia.model.RoleType;

/**
 * Интерфейс игровой роли с поддержкой ночного действия.
 */
public interface Role {

    /**
     * Возвращает тип роли.
     */
    RoleType getType();

    /**
     * Проверяет, имеет ли роль активное действие ночью.
     */
    default boolean hasNightAction() {
        return true;
    }

    /**
     * Регистрирует ночное действие игрока в контексте текущей ночи.
     *
     * @param actor   игрок, совершающий действие
     * @param target  цель действия (может быть null для мирного жителя)
     * @param context контекст текущей ночи
     */
    void performNightAction(Player actor, Player target, NightContext context);

    /**
     * Базовая проверка, что и актер, и цель живы.
     */
    default void validateAlive(Player actor, Player target) {
        if (!actor.isAlive()) {
            throw new InvalidGameActionException("Мертвый игрок не может совершать ночное действие.");
        }
        if (target == null || !target.isAlive()) {
            throw new InvalidGameActionException("Цель ночного действия должна быть живым игроком.");
        }
    }
}
