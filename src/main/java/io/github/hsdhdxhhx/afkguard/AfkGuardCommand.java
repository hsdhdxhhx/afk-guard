package io.github.hsdhdxhhx.afkguard;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class AfkGuardCommand implements CommandExecutor, TabCompleter {

    private final AFKGuardPlugin plugin;

    public AfkGuardCommand(AFKGuardPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission("afkguard.admin")) {
            sender.sendMessage(this.plugin.parseMessage(
                    "messages.no-permission",
                    "<red>You do not have permission to use this command.</red>"
            ));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            this.plugin.reloadPluginConfig();
            sender.sendMessage(this.plugin.parseMessage(
                    "messages.reloaded",
                    "<green>AFKGuard configuration reloaded.</green>"
            ));
            return true;
        }

        sender.sendMessage(this.plugin.parseMessage(
                "messages.usage-admin",
                "<yellow>Usage: /afkguard reload</yellow>"
        ));
        return true;
    }

    @Override
    public List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        if (args.length == 1 && sender.hasPermission("afkguard.admin")) {
            String input = args[0].toLowerCase(Locale.ROOT);
            if ("reload".startsWith(input)) {
                return List.of("reload");
            }
        }
        return Collections.emptyList();
    }
}
