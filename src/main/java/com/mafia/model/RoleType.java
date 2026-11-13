package com.mafia.model;

/** доступные роли**/
public enum RoleType {
    CIVILIAN("Мирный житель", false),
    MAFIA("Мафия", true),
    COMMISSAR("Комиссар", false),
    DOCTOR("Доктор", false),
    MISTRESS("Любовница", false);

    private final String title;
    private final boolean isMafiaTeam;

    RoleType(String title, boolean isMafiaTeam) {
        this.title = title;
        this.isMafiaTeam = isMafiaTeam;
    }

    public String getTitle() {
        return title;
    }

    public boolean isMafiaTeam() {
        return isMafiaTeam;
    }
}
