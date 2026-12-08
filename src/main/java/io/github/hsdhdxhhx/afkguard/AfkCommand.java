package io.github.hsdhdxhhx.afkguard;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class AfkCommand implements CommandExecutor {

    private final AFKGuardPlugin plugin;
    private final AfkManager afkManager;

    public AfkCommand(AFKGuardPlugin plugin, AfkManager afkManager) {
        this.plugin = plugin;
        this.afkManager = afkManager;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(this.plugin.parseMessage(
                    "messages.players-only",
                    "<red>This command can only be used by players.</red>"
            ));
            return true;
        }

        if (!player.hasPermission("afkguard.afk")) {
            player.sendMessage(this.plugin.parseMessage(
                    "messages.no-permission",
                    "<red>You do not have permission to use this command.</red>"
            ));
            return true;
        }

        this.afkManager.toggleAfk(player);
        return true;
    }
}
