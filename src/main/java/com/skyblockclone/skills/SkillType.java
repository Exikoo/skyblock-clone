package com.skyblockclone.skills;

/**
 * The three skills trained by breaking blocks.
 */
public enum SkillType {

    MINING("Mining"),
    FORAGING("Foraging"),
    FARMING("Farming");

    private final String display;

    SkillType(String display) {
        this.display = display;
    }

    public String display() {
        return display;
    }
}
