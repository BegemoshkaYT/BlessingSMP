package me.alexei.blessings.listener;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class MovementListener implements Listener {

    private final BlessingsPlugin plugin;

    public MovementListener(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        for (Blessing blessing : plugin.getBlessingManager().getBlessings(player)) {
            blessing.onMove(player, event);
        }
    }

    @EventHandler
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        for (Blessing blessing : plugin.getBlessingManager().getBlessings(player)) {
            blessing.onSneak(player, event);
        }
    }
}
