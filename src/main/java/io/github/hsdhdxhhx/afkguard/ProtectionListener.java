package io.github.hsdhdxhhx.afkguard;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public final class ProtectionListener implements Listener {

    private final AfkManager afkManager;

    public ProtectionListener(AfkManager afkManager) {
        this.afkManager = afkManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!this.afkManager.isPreventDamageWhileAfk()) {
            return;
        }
        if (event.getEntity() instanceof Player player && this.afkManager.isAfk(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityTarget(EntityTargetLivingEntityEvent event) {
        if (!this.afkManager.isPreventMobTargetWhileAfk()) {
            return;
        }
        if (event.getTarget() instanceof Player player && this.afkManager.isAfk(player)) {
            event.setCancelled(true);
        }
    }
}
