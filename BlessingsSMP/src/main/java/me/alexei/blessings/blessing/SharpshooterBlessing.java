package me.alexei.blessings.blessing;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import java.util.Random;

public class SharpshooterBlessing implements Blessing {

    private static final double PROC_CHANCE = 0.10; // 10%
    private final Random random = new Random();

    @Override
    public String getId() { return "sharpshooter"; }

    @Override
    public String getName() { return "Sharpshooter's Blessing"; }

    @Override
    public String getDescription() { return "Every arrow has 10% chance to deal double damage."; }

    @Override
    public Material getIcon() { return Material.ARROW; }

    // Note: This is handled in CombatListener via projectile damage detection
    // We expose the logic here for use in the listener
    public boolean shouldDouble() {
        return random.nextDouble() < PROC_CHANCE;
    }
}
