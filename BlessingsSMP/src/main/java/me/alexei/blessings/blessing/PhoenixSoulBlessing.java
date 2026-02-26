package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.manager.CooldownManager;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PhoenixSoulBlessing implements Blessing {

    private static final int COOLDOWN_SECONDS = 300; // 5 minutes
    private static final double SAVE_HP = 4.0; // 2 hearts

    @Override
    public String getId() { return "phoenixsoul"; }

    @Override
    public String getName() { return "Phoenix Soul"; }

    @Override
    public String getDescription() { return "On lethal damage: survive with 2 hearts, totem effect. 5 min cooldown."; }

    @Override
    public Material getIcon() { return Material.TOTEM_OF_UNDYING; }

    @Override
    public boolean hasActiveAbility() { return true; }

    @Override
    public int getCooldown() { return COOLDOWN_SECONDS; }

    @Override
    public void onDamageTaken(Player player, EntityDamageEvent event) {
        if (player.getHealth() - event.getFinalDamage() > 0) return; // Not lethal

        CooldownManager cm = BlessingsPlugin.getInstance().getCooldownManager();
        if (cm.isOnCooldown(player, getCooldownKey())) return;

        event.setCancelled(true);
        player.setHealth(SAVE_HP);

        // Totem-like effects
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 900, 0, false, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 900, 1, false, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1, false, true, true));

        // Visual
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.1);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1f, 1f);

        cm.setCooldown(player, getCooldownKey(), COOLDOWN_SECONDS);
    }
}
