package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public class WindwalkerBlessing implements Blessing {

    @Override
    public String getId() { return "windwalker"; }

    @Override
    public String getName() { return "Windwalker"; }

    @Override
    public String getDescription() { return "Passive: No fall damage."; }

    @Override
    public Material getIcon() { return Material.FEATHER; }

    @Override
    public void onDamageTaken(Player player, EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
        }
    }
}
