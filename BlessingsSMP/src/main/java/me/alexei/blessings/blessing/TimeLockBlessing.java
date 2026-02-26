package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.manager.CooldownManager;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TimeLockBlessing implements Blessing {

    private static final int FREEZE_TICKS = 60; // 3 seconds
    private static final int COOLDOWN_SECONDS = 300; // 5 minutes

    @Override
    public String getId() { return "timelock"; }

    @Override
    public String getName() { return "Time Lock"; }

    @Override
    public String getDescription() { return "On hit: freeze enemy for 3 seconds. 5 minute cooldown."; }

    @Override
    public Material getIcon() { return Material.CLOCK; }

    @Override
    public boolean hasActiveAbility() { return true; }

    @Override
    public int getCooldown() { return COOLDOWN_SECONDS; }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event) {
        CooldownManager cm = BlessingsPlugin.getInstance().getCooldownManager();
        if (cm.isOnCooldown(player, getCooldownKey())) return;

        Entity target = event.getEntity();
        if (!(target instanceof LivingEntity living)) return;

        // Apply slowness 255 + mining fatigue for freeze effect
        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, FREEZE_TICKS, 255, false, false, false));
        living.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, FREEZE_TICKS, 128, false, false, false));

        cm.setCooldown(player, getCooldownKey(), COOLDOWN_SECONDS);
    }
}
