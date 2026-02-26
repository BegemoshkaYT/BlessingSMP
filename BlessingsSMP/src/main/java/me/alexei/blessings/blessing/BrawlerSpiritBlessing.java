package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class BrawlerSpiritBlessing implements Blessing {

    private static final int STRENGTH_DURATION_TICKS = 300; // 15 seconds
    private static final int STRENGTH_LEVEL = 3; // Strength IV (0-indexed)

    @Override
    public String getId() { return "brawlerspirit"; }

    @Override
    public String getName() { return "Brawler's Spirit"; }

    @Override
    public String getDescription() { return "On kill: gain Strength IV for 15 seconds."; }

    @Override
    public Material getIcon() { return Material.GOLDEN_SWORD; }

    @Override
    public void onKill(Player player, PlayerDeathEvent event) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, STRENGTH_DURATION_TICKS, STRENGTH_LEVEL, false, true, true));
    }
}
