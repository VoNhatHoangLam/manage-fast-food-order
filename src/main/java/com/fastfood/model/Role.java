package com.fastfood.model;

public enum Role {
    CUSTOMER("/"),
    STAFF("/staff"),
    ADMIN("/admin");

    private final String homePath;

    Role(String homePath) {
        this.homePath = homePath;
    }

    public String homePath() {
        return homePath;
    }
}
