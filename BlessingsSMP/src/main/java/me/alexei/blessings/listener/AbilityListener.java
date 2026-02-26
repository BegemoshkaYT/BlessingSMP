package me.alexei.blessings.listener;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

public class AbilityListener implements Listener {

    private final BlessingsPlugin plugin;

    public AbilityListener(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        for (Blessing blessing : plugin.getBlessingManager().getBlessings(player)) {
            blessing.onInteract(player, event);
        }
    }
}
