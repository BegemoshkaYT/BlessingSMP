package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class LastStandBlessing implements Blessing {

    private static final double LOW_HP_THRESHOLD = 8.0; // 4 hearts
    private static final int STRENGTH_LEVEL = 2; // Strength III (0-indexed)
    private static final int STRENGTH_DURATION = 40; // refresh every tick check

    @Override
    public String getId() { return "laststand"; }

    @Override
    public String getName() { return "Last Stand"; }

    @Override
    public String getDescription() { return "Below 4 hearts: gain Strength III. Removed when above threshold."; }

    @Override
    public Material getIcon() { return Material.SHIELD; }

    @Override
    public void onPassiveTick(Player player) {
        if (player.getHealth() <= LOW_HP_THRESHOLD) {
            if (!player.hasPotionEffect(PotionEffectType.STRENGTH) ||
                    player.getPotionEffect(PotionEffectType.STRENGTH).getAmplifier() < STRENGTH_LEVEL) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, STRENGTH_LEVEL, false, false, true));
            }
        } else {
            PotionEffect effect = player.getPotionEffect(PotionEffectType.STRENGTH);
            if (effect != null && effect.getAmplifier() == STRENGTH_LEVEL) {
                player.removePotionEffect(PotionEffectType.STRENGTH);
            }
        }
    }

    @Override
    public void onUnequip(Player player) {
        PotionEffect effect = player.getPotionEffect(PotionEffectType.STRENGTH);
        if (effect != null && effect.getAmplifier() == STRENGTH_LEVEL) {
            player.removePotionEffect(PotionEffectType.STRENGTH);
        }
    }
}
