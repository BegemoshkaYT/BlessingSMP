package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WrathBlessing implements Blessing {

    // stacks per player
    private final Map<UUID, Integer> stacks = new HashMap<>();
    // last hit timestamp
    private final Map<UUID, Long> lastHit = new HashMap<>();

    private static final int MAX_STACKS = 10;
    private static final double DAMAGE_PER_STACK = 0.05; // 5%
    private static final long RESET_TIMEOUT_MS = 60_000L; // 60 seconds

    @Override
    public String getId() { return "wrath"; }

    @Override
    public String getName() { return "Wrath"; }

    @Override
    public String getDescription() { return "Consecutive hits stack +5% damage (max 50%). Resets on being hit or 60s idle."; }

    @Override
    public Material getIcon() { return Material.BLAZE_POWDER; }

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        // Check timeout
        long last = lastHit.getOrDefault(uuid, 0L);
        if (now - last > RESET_TIMEOUT_MS) {
            stacks.put(uuid, 0);
        }

        int current = stacks.getOrDefault(uuid, 0);
        if (current < MAX_STACKS) {
            stacks.put(uuid, current + 1);
        }
        lastHit.put(uuid, now);

        // Apply bonus damage
        int s = stacks.getOrDefault(uuid, 0);
        if (s > 0) {
            double bonus = s * DAMAGE_PER_STACK;
            event.setDamage(event.getDamage() * (1.0 + bonus));
        }
    }

    @Override
    public void onDamageTaken(Player player, EntityDamageEvent event) {
        // Reset stacks when player is hit
        stacks.put(player.getUniqueId(), 0);
        lastHit.remove(player.getUniqueId());
    }

    @Override
    public void onUnequip(Player player) {
        stacks.remove(player.getUniqueId());
        lastHit.remove(player.getUniqueId());
    }

    public int getStacks(Player player) {
        return stacks.getOrDefault(player.getUniqueId(), 0);
    }
}
