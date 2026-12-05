package com.skyblockclone.player;

import com.skyblockclone.skills.SkillType;
import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * In-memory profile of a player: coins, skill XP and collection counts.
 * Island ownership lives in {@code IslandRegistry} instead.
 */
public class PlayerData {

    private final UUID uuid;
    private String name;
    private long coins;
    private final Map<SkillType, Long> skillXp = new HashMap<>();
    private final Map<Material, Long> collections = new HashMap<>();
    private boolean dirty;

    public PlayerData(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.dirty = true;
    }

    public long getCoins() {
        return coins;
    }

    public void setCoins(long coins) {
        this.coins = Math.max(0, coins);
        this.dirty = true;
    }

    public void addCoins(long amount) {
        this.coins += amount;
        this.dirty = true;
    }

    /**
     * @return {@code true} if the wallet held enough coins and they were removed.
     */
    public boolean withdrawCoins(long amount) {
        if (amount < 0 || this.coins < amount) {
            return false;
        }
        this.coins -= amount;
        this.dirty = true;
        return true;
    }

    public long getSkillXp(SkillType skill) {
        return skillXp.getOrDefault(skill, 0L);
    }

    public void setSkillXp(SkillType skill, long xp) {
        skillXp.put(skill, Math.max(0, xp));
        this.dirty = true;
    }

    public Map<SkillType, Long> getSkillXpView() {
        return skillXp;
    }

    public long getCollection(Material material) {
        return collections.getOrDefault(material, 0L);
    }

    public void setCollection(Material material, long count) {
        collections.put(material, Math.max(0, count));
        this.dirty = true;
    }

    public Map<Material, Long> getCollectionsView() {
        return collections;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void clearDirty() {
        this.dirty = false;
    }
}
