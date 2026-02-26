package me.alexei.blessings.listener;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final BlessingsPlugin plugin;

    public PlayerConnectionListener(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Re-apply permanent effects shortly after join
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!event.getPlayer().isOnline()) return;
            for (Blessing blessing : plugin.getBlessingManager().getBlessings(event.getPlayer())) {
                blessing.onEquip(event.getPlayer());
            }
        }, 20L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getBlessingManager().saveData();
    }
}
