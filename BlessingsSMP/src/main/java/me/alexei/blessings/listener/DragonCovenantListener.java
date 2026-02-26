package me.alexei.blessings.listener;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.DragonCovenantBlessing;
import me.alexei.blessings.manager.BlessingManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ListIterator;

public class DragonCovenantListener implements Listener {

    private final BlessingsPlugin plugin;

    public DragonCovenantListener(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * On player death, find any Dragon Covenant item in drops and replace it
     * with the base form (in case it was in a transformed state stored on item).
     * Also revert the player's Dragon Covenant blessing form.
     */
    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        BlessingManager bm = plugin.getBlessingManager();

        // Revert Dragon Covenant form for this player
        DragonCovenantBlessing dc = getDragonCovenantBlessing(bm, player);
        if (dc != null) {
            dc.setForm(player, null); // revert to base
        }

        // Replace any Dragon Covenant items in drops with base form item
        ListIterator<ItemStack> it = event.getDrops().listIterator();
        while (it.hasNext()) {
            ItemStack drop = it.next();
            if (DragonCovenantBlessing.isDragonCovenantItem(drop)) {
                it.set(DragonCovenantBlessing.createDragonCovenantItem());
            }
        }
    }

    private DragonCovenantBlessing getDragonCovenantBlessing(BlessingManager bm, Player player) {
        for (me.alexei.blessings.blessing.Blessing b : bm.getBlessings(player)) {
            if (b instanceof DragonCovenantBlessing dc) return dc;
        }
        return null;
    }
}
