package me.alexei.blessings;

import me.alexei.blessings.command.BlessingsCommand;
import me.alexei.blessings.listener.*;
import me.alexei.blessings.manager.BlessingManager;
import me.alexei.blessings.manager.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;

public class BlessingsPlugin extends JavaPlugin {

    private static BlessingsPlugin instance;
    private BlessingManager blessingManager;
    private CooldownManager cooldownManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.cooldownManager = new CooldownManager(this);
        this.blessingManager = new BlessingManager(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new MovementListener(this), this);
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new DragonCovenantListener(this), this);

        // Register commands
        BlessingsCommand cmd = new BlessingsCommand(this);
        getCommand("blessings").setExecutor(cmd);
        getCommand("blessings").setTabCompleter(cmd);
        getCommand("blessing").setExecutor(cmd);
        getCommand("blessing").setTabCompleter(cmd);

        // Start cooldown display task
        cooldownManager.startActionBarTask();

        // Start passive reapplication task (for Eternal Flame, Divine Anchor, Last Stand)
        blessingManager.startPassiveTask();

        getLogger().info("BlessingsSMP enabled! Multiple blessings mode active.");
    }

    @Override
    public void onDisable() {
        if (blessingManager != null) {
            blessingManager.saveData();
        }
        getLogger().info("BlessingsSMP disabled.");
    }

    public static BlessingsPlugin getInstance() {
        return instance;
    }

    public BlessingManager getBlessingManager() {
        return blessingManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }
}
