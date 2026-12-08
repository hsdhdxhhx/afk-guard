package io.github.hsdhdxhhx.afkguard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AfkManager {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final AFKGuardPlugin plugin;
    private final Map<UUID, Long> lastActivity = new ConcurrentHashMap<>();
    private final Map<UUID, Long> afkSince = new ConcurrentHashMap<>();

    private long afkTimeoutMillis;
    private long kickAfterMillis;
    private boolean preventDamageWhileAfk;
    private boolean preventMobTargetWhileAfk;
    private boolean tabPrefixEnabled;
    private String tabPrefixRaw;
    private String broadcastEnterRaw;
    private String broadcastLeaveRaw;
    private String kickReasonRaw;

    public AfkManager(AFKGuardPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        FileConfiguration config = this.plugin.getConfig();
        long timeoutSeconds = Math.max(1L, config.getLong("afk-timeout-seconds", 300L));
        long kickSeconds = Math.max(0L, config.getLong("kick-after-seconds", 0L));

        this.afkTimeoutMillis = timeoutSeconds * 1000L;
        this.kickAfterMillis = kickSeconds * 1000L;
        this.preventDamageWhileAfk = config.getBoolean("prevent-damage-while-afk", true);
        this.preventMobTargetWhileAfk = config.getBoolean("prevent-mob-target-while-afk", true);
        this.tabPrefixEnabled = config.getBoolean("tab-list-prefix.enabled", true);
        this.tabPrefixRaw = config.getString("tab-list-prefix.prefix", "<gray>[AFK] </gray>");
        this.broadcastEnterRaw = config.getString("messages.broadcast-afk-enter", "<gray><player> is now AFK.</gray>");
        this.broadcastLeaveRaw = config.getString("messages.broadcast-afk-leave", "<gray><player> is no longer AFK.</gray>");
        this.kickReasonRaw = config.getString("messages.kick-reason", "<red>You have been kicked for being AFK too long.</red>");

        for (UUID uuid : this.afkSince.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                updateTabName(player, true);
            }
        }
    }

    public void handleJoin(Player player) {
        UUID uuid = player.getUniqueId();
        this.lastActivity.put(uuid, System.currentTimeMillis());
        this.afkSince.remove(uuid);
    }

    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        this.lastActivity.remove(uuid);
        this.afkSince.remove(uuid);
    }

    public void recordActivity(Player player) {
        UUID uuid = player.getUniqueId();
        this.lastActivity.put(uuid, System.currentTimeMillis());

        if (this.afkSince.containsKey(uuid)) {
            if (Bukkit.isPrimaryThread()) {
                setAfk(player, false);
            } else {
                Bukkit.getScheduler().runTask(this.plugin, () -> {
                    if (player.isOnline()) {
                        setAfk(player, false);
                    }
                });
            }
        }
    }

    public boolean isAfk(Player player) {
        return this.afkSince.containsKey(player.getUniqueId());
    }

    public boolean isPreventDamageWhileAfk() {
        return this.preventDamageWhileAfk;
    }

    public boolean isPreventMobTargetWhileAfk() {
        return this.preventMobTargetWhileAfk;
    }

    public void toggleAfk(Player player) {
        setAfk(player, !isAfk(player));
    }

    public void setAfk(Player player, boolean afk) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        if (afk) {
            if (this.afkSince.putIfAbsent(uuid, now) != null) {
                return;
            }
            updateTabName(player, true);
            broadcastStatus(this.broadcastEnterRaw, player);
        } else {
            if (this.afkSince.remove(uuid) == null) {
                return;
            }
            this.lastActivity.put(uuid, now);
            updateTabName(player, false);
            broadcastStatus(this.broadcastLeaveRaw, player);
        }
    }

    public void tick() {
        long now = System.currentTimeMillis();

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            Long afkStart = this.afkSince.get(uuid);

            if (afkStart == null) {
                long last = this.lastActivity.computeIfAbsent(uuid, k -> now);
                if (now - last >= this.afkTimeoutMillis) {
                    setAfk(player, true);
                }
            } else if (this.kickAfterMillis > 0L && now - afkStart >= this.kickAfterMillis) {
                if (!player.hasPermission("afkguard.bypass.kick")) {
                    Component reason = MINI_MESSAGE.deserialize(this.kickReasonRaw);
                    this.afkSince.remove(uuid);
                    this.lastActivity.remove(uuid);
                    player.kick(reason);
                }
            }
        }
    }

    public void shutdown() {
        for (UUID uuid : this.afkSince.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.playerListName(null);
            }
        }
        this.afkSince.clear();
        this.lastActivity.clear();
    }

    private void updateTabName(Player player, boolean afk) {
        if (!afk || !this.tabPrefixEnabled) {
            player.playerListName(null);
            return;
        }
        Component prefix = MINI_MESSAGE.deserialize(this.tabPrefixRaw);
        player.playerListName(prefix.append(player.name()));
    }

    private void broadcastStatus(String rawTemplate, Player player) {
        if (rawTemplate == null || rawTemplate.isEmpty()) {
            return;
        }
        Component message = MINI_MESSAGE.deserialize(
                rawTemplate,
                Placeholder.unparsed("player", player.getName())
        );
        Bukkit.broadcast(message);
    }
}
