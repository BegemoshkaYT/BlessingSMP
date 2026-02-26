package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.manager.CooldownManager;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public class SecondWindBlessing implements Blessing {

    private static final double TRIGGER_HP = 12.0; // 6 hearts
    private static final double HEAL_AMOUNT = 6.0;  // 3 hearts
    private static final int COOLDOWN_SECONDS = 180; // 3 minutes

    @Override
    public String getId() { return "secondwind"; }

    @Override
    public String getName() { return "Second Wind"; }

    @Override
    public String getDescription() { return "When dropping below 6 hearts: heal 3 hearts. 3 minute cooldown."; }

    @Override
    public Material getIcon() { return Material.GLISTERING_MELON_SLICE; }

    @Override
    public boolean hasActiveAbility() { return true; }

    @Override
    public int getCooldown() { return COOLDOWN_SECONDS; }

    @Override
    public void onDamageTaken(Player player, EntityDamageEvent event) {
        double healthAfter = player.getHealth() - event.getFinalDamage();
        if (player.getHealth() > TRIGGER_HP && healthAfter <= TRIGGER_HP) {
            CooldownManager cm = BlessingsPlugin.getInstance().getCooldownManager();
            if (cm.isOnCooldown(player, getCooldownKey())) return;

            double newHp = Math.min(player.getMaxHealth(), healthAfter + HEAL_AMOUNT);
            // Schedule heal after damage is applied
            BlessingsPlugin.getInstance().getServer().getScheduler().runTaskLater(
                    BlessingsPlugin.getInstance(), () -> {
                        if (player.isOnline() && player.getHealth() > 0) {
                            player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + HEAL_AMOUNT));
                            player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1, 0), 8, 0.5, 0.5, 0.5, 0);
                            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.5f);
                        }
                    }, 1L);

            cm.setCooldown(player, getCooldownKey(), COOLDOWN_SECONDS);
        }
    }
}
