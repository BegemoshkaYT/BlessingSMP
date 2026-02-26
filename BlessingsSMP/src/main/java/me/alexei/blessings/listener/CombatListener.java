package me.alexei.blessings.listener;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import me.alexei.blessings.blessing.SharpshooterBlessing;
import me.alexei.blessings.manager.BlessingManager;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class CombatListener implements Listener {

    private final BlessingsPlugin plugin;

    public CombatListener(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        BlessingManager bm = plugin.getBlessingManager();

        // --- Attacker is player (direct hit) ---
        if (event.getDamager() instanceof Player attacker) {
            for (Blessing blessing : bm.getBlessings(attacker)) {
                blessing.onHit(attacker, event);
            }
        }

        // --- Attacker is projectile shot by player ---
        if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            if (projectile instanceof Arrow) {
                // Sharpshooter special handling
                for (Blessing blessing : bm.getBlessings(shooter)) {
                    if (blessing instanceof SharpshooterBlessing ss) {
                        if (ss.shouldDouble()) {
                            event.setDamage(event.getDamage() * 2.0);
                            shooter.sendActionBar(net.kyori.adventure.text.Component.text(
                                    "✦ Double Damage!", net.kyori.adventure.text.format.NamedTextColor.GOLD));
                        }
                    }
                }
            }
        }

        // --- Victim is player (damage taken) ---
        if (event.getEntity() instanceof Player victim) {
            for (Blessing blessing : bm.getBlessings(victim)) {
                blessing.onDamageTaken(victim, event);
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent) return; // handled above

        if (event.getEntity() instanceof Player victim) {
            BlessingManager bm = plugin.getBlessingManager();
            for (Blessing blessing : bm.getBlessings(victim)) {
                blessing.onDamageTaken(victim, event);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killed = event.getEntity();
        Player killer = killed.getKiller();

        if (killer != null) {
            BlessingManager bm = plugin.getBlessingManager();
            for (Blessing blessing : bm.getBlessings(killer)) {
                blessing.onKill(killer, event);
            }
        }
    }
}
