package com.mafia.model;

import com.mafia.role.Role;

/**
 * Модель участника партии в «Мафию».
 */
public class Player {
    private final int id;
    private final String name;
    private final Role role;
    private final PlayerKnowledge knowledge;
    private boolean alive;

    /**
     * Создает нового живого игрока с заданной ролью.
     *
     * @param id   уникальный идентификатор игрока
     * @param name имя игрока
     * @param role роль игрока в партии
     */
    public Player(int id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.knowledge = new PlayerKnowledge();
        this.alive = true;
        this.knowledge.recordKnownRole(id, role.getType());
    }

    /**
     * Возвращает идентификатор игрока.
     */
    public int getId() {
        return id;
    }

    /**
     * Возвращает имя игрока.
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает роль игрока.
     */
    public Role getRole() {
        return role;
    }

    /**
     * Возвращает объект индивидуальных знаний игрока.
     */
    public PlayerKnowledge getKnowledge() {
        return knowledge;
    }

    /**
     * Проверяет, жив ли игрок.
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Переводит игрока в статус выбывшего из игры.
     */
    public void kill() {
        this.alive = false;
    }
}
