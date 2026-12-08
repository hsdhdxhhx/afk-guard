package io.github.hsdhdxhhx.afkguard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class AFKGuardPlugin extends JavaPlugin {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private AfkManager afkManager;
    private BukkitTask checkTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.afkManager = new AfkManager(this);
        this.afkManager.loadConfig();

        for (Player player : Bukkit.getOnlinePlayers()) {
            this.afkManager.handleJoin(player);
        }

        Bukkit.getPluginManager().registerEvents(new ActivityListener(this.afkManager), this);
        Bukkit.getPluginManager().registerEvents(new ProtectionListener(this.afkManager), this);

        PluginCommand afkCmd = getCommand("afk");
        if (afkCmd != null) {
            afkCmd.setExecutor(new AfkCommand(this, this.afkManager));
        }

        PluginCommand adminCmd = getCommand("afkguard");
        if (adminCmd != null) {
            AfkGuardCommand executor = new AfkGuardCommand(this);
            adminCmd.setExecutor(executor);
            adminCmd.setTabCompleter(executor);
        }

        this.checkTask = Bukkit.getScheduler().runTaskTimer(this, this.afkManager::tick, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (this.checkTask != null) {
            this.checkTask.cancel();
            this.checkTask = null;
        }
        if (this.afkManager != null) {
            this.afkManager.shutdown();
        }
    }

    public void reloadPluginConfig() {
        reloadConfig();
        this.afkManager.loadConfig();
    }

    public Component parseMessage(String path, String fallback) {
        String raw = getConfig().getString(path, fallback);
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        return MINI_MESSAGE.deserialize(raw);
    }
}
