package me.alexei.blessings.manager;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class CooldownManager {

    private final BlessingsPlugin plugin;
    // Key: uuid + ":" + cooldownKey → expiry timestamp (ms)
    private final Map<String, Long> cooldowns = new HashMap<>();
    private BukkitTask actionBarTask;

    public CooldownManager(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    private String makeKey(Player player, String cooldownKey) {
        return player.getUniqueId() + ":" + cooldownKey;
    }

    public boolean isOnCooldown(Player player, String cooldownKey) {
        Long expiry = cooldowns.get(makeKey(player, cooldownKey));
        if (expiry == null) return false;
        if (System.currentTimeMillis() >= expiry) {
            cooldowns.remove(makeKey(player, cooldownKey));
            return false;
        }
        return true;
    }

    public void setCooldown(Player player, String cooldownKey, int seconds) {
        cooldowns.put(makeKey(player, cooldownKey), System.currentTimeMillis() + (seconds * 1000L));
    }

    public long getRemainingSeconds(Player player, String cooldownKey) {
        Long expiry = cooldowns.get(makeKey(player, cooldownKey));
        if (expiry == null) return 0;
        long remaining = (expiry - System.currentTimeMillis()) / 1000;
        return Math.max(0, remaining);
    }

    /**
     * Starts the action bar task that shows active cooldowns every second.
     */
    public void startActionBarTask() {
        actionBarTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                buildAndSendActionBar(player);
            }
        }, 20L, 20L);
    }

    private void buildAndSendActionBar(Player player) {
        BlessingManager bm = plugin.getBlessingManager();
        List<Component> parts = new ArrayList<>();

        for (Blessing blessing : bm.getBlessings(player)) {
            if (!blessing.hasActiveAbility() || blessing.getCooldown() == 0) continue;
            long remaining = getRemainingSeconds(player, blessing.getCooldownKey());
            if (remaining > 0) {
                parts.add(Component.text(blessing.getName() + ": ", NamedTextColor.YELLOW)
                        .append(Component.text(remaining + "s", NamedTextColor.RED)));
            }
        }

        if (parts.isEmpty()) return;

        Component bar = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) bar = bar.append(Component.text("  |  ", NamedTextColor.GRAY));
            bar = bar.append(parts.get(i));
        }
        player.sendActionBar(bar);
    }
}
