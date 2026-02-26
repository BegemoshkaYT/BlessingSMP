package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class EternalFlameBlessing implements Blessing {

    @Override
    public String getId() { return "eternalflame"; }

    @Override
    public String getName() { return "Eternal Flame"; }

    @Override
    public String getDescription() { return "Permanent Speed I and Fire Resistance."; }

    @Override
    public Material getIcon() { return Material.FIRE_CHARGE; }

    @Override
    public void onEquip(Player player) {
        applyEffects(player);
    }

    @Override
    public void onPassiveTick(Player player) {
        applyEffects(player);
    }

    @Override
    public void onUnequip(Player player) {
        player.removePotionEffect(PotionEffectType.SPEED);
        player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
    }

    private void applyEffects(Player player) {
        if (!player.hasPotionEffect(PotionEffectType.SPEED) ||
                player.getPotionEffect(PotionEffectType.SPEED).getDuration() < 100) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false, true));
        }
        if (!player.hasPotionEffect(PotionEffectType.FIRE_RESISTANCE) ||
                player.getPotionEffect(PotionEffectType.FIRE_RESISTANCE).getDuration() < 100) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false, true));
        }
    }
}
