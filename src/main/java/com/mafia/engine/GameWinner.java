package com.mafia.engine;

/**
 * Возможные исходы партии в «Мафию».
 */
public enum GameWinner {
    IN_PROGRESS("Игра продолжается"),
    CIVILIANS("Победа мирных жителей"),
    MAFIA("Победа мафии");

    private final String description;

    GameWinner(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
