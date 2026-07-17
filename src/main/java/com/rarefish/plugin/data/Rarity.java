package com.rarefish.plugin.data;

public enum Rarity {
    COMMON("&f"),
    UNCOMMON("&a"),
    RARE("&b"),
    EPIC("&5"),
    LEGENDARY("&6"),
    MYTHIC("&d");

    private final String color;

    Rarity(String color) {
        this.color = color;
    }

    public String color() {
        return color;
    }
}
