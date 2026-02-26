package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DivineAnchorBlessing implements Blessing {

    @Override
    public String getId() { return "divineanchor"; }

    @Override
    public String getName() { return "Divine Anchor"; }

    @Override
    public String getDescription() { return "Permanent Resistance II and Slow Falling."; }

    @Override
    public Material getIcon() { return Material.ANCHOR; }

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
        PotionEffect res = player.getPotionEffect(PotionEffectType.RESISTANCE);
        if (res != null && res.getAmplifier() == 1) player.removePotionEffect(PotionEffectType.RESISTANCE);
        player.removePotionEffect(PotionEffectType.SLOW_FALLING);
    }

    private void applyEffects(Player player) {
        if (!player.hasPotionEffect(PotionEffectType.RESISTANCE) ||
                player.getPotionEffect(PotionEffectType.RESISTANCE).getDuration() < 100) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 1, false, false, true));
        }
        if (!player.hasPotionEffect(PotionEffectType.SLOW_FALLING) ||
                player.getPotionEffect(PotionEffectType.SLOW_FALLING).getDuration() < 100) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, Integer.MAX_VALUE, 0, false, false, true));
        }
    }
}
