package com.skyblockclone;

import com.skyblockclone.collections.CollectionManager;
import com.skyblockclone.commands.BalanceCommand;
import com.skyblockclone.commands.CollectionCommand;
import com.skyblockclone.commands.IslandCommand;
import com.skyblockclone.commands.MenuCommand;
import com.skyblockclone.commands.PayCommand;
import com.skyblockclone.commands.SellCommand;
import com.skyblockclone.commands.SkillsCommand;
import com.skyblockclone.economy.EconomyManager;
import com.skyblockclone.island.IslandManager;
import com.skyblockclone.island.IslandRegistry;
import com.skyblockclone.listeners.BlockListener;
import com.skyblockclone.listeners.ConnectionListener;
import com.skyblockclone.listeners.WorldListener;
import com.skyblockclone.player.DataManager;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.ui.ChatListener;
import com.skyblockclone.ui.MenuListener;
import com.skyblockclone.ui.ScoreboardManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin entry point. Wires up managers, commands and event listeners.
 */
public final class SkyblockClone extends JavaPlugin {

    private IslandRegistry islandRegistry;
    private IslandManager islandManager;
    private DataManager dataManager;
    private SkillManager skillManager;
    private CollectionManager collectionManager;
    private EconomyManager economyManager;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        islandRegistry = new IslandRegistry(this);
        islandRegistry.load();

        islandManager = new IslandManager(this);
        dataManager = new DataManager(this);
        economyManager = new EconomyManager(this);
        skillManager = new SkillManager(this);
        collectionManager = new CollectionManager(this);
        scoreboardManager = new ScoreboardManager(this);
        scoreboardManager.start();

        bindCommand("island", new IslandCommand(this));
        bindCommand("menu", new MenuCommand(this));
        bindCommand("collection", new CollectionCommand(this));
        bindCommand("skills", new SkillsCommand(this));
        bindCommand("sell", new SellCommand(this));
        bindCommand("balance", new BalanceCommand(this));
        bindCommand("pay", new PayCommand(this));

        getServer().getPluginManager().registerEvents(new ConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new WorldListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        long autosaveTicks = 20L * 60L * 5L; // every 5 minutes
        getServer().getScheduler().runTaskTimer(this, dataManager::saveAll, autosaveTicks, autosaveTicks);

        getLogger().info("SkyBlockClone has been enabled.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAll();
        }
        if (islandRegistry != null) {
            islandRegistry.save();
        }
        getLogger().info("SkyBlockClone has been disabled.");
    }

    private void bindCommand(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command '" + name + "' is missing from plugin.yml");
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }

    public IslandRegistry getIslandRegistry() {
        return islandRegistry;
    }

    public IslandManager getIslandManager() {
        return islandManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public SkillManager getSkillManager() {
        return skillManager;
    }

    public CollectionManager getCollectionManager() {
        return collectionManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }
}
