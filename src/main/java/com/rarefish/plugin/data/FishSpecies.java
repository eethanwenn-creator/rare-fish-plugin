package com.rarefish.plugin.data;

public class FishSpecies {

    private final String id;
    private final String displayName;
    private final Rarity rarity;
    private final double weight;
    private final double value;

    public FishSpecies(String id, String displayName, Rarity rarity, double weight, double value) {
        this.id = id;
        this.displayName = displayName;
        this.rarity = rarity;
        this.weight = weight;
        this.value = value;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public Rarity rarity() {
        return rarity;
    }

    public double weight() {
        return weight;
    }

    public double value() {
        return value;
    }
}
