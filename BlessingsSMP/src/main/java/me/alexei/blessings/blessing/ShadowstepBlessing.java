package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.manager.CooldownManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ShadowstepBlessing implements Blessing {

    private final Set<UUID> sneaking = new HashSet<>();

    private static final int TELEPORT_DISTANCE = 7;
    private static final int COOLDOWN_SECONDS = 60;

    @Override
    public String getId() { return "shadowstep"; }

    @Override
    public String getName() { return "Shadowstep"; }

    @Override
    public String getDescription() { return "Sneak + Right Click to teleport forward 7 blocks. 60s cooldown."; }

    @Override
    public Material getIcon() { return Material.ENDER_EYE; }

    @Override
    public boolean hasActiveAbility() { return true; }

    @Override
    public int getCooldown() { return COOLDOWN_SECONDS; }

    @Override
    public void onSneak(Player player, PlayerToggleSneakEvent event) {
        if (event.isSneaking()) {
            sneaking.add(player.getUniqueId());
        } else {
            sneaking.remove(player.getUniqueId());
        }
    }

    @Override
    public void onInteract(Player player, PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!sneaking.contains(player.getUniqueId())) return;

        CooldownManager cm = BlessingsPlugin.getInstance().getCooldownManager();
        if (cm.isOnCooldown(player, getCooldownKey())) return;

        // Find teleport destination
        Location dest = findTeleportDestination(player);
        if (dest == null) {
            player.sendActionBar(net.kyori.adventure.text.Component.text(
                    "§cNo clear path ahead!", net.kyori.adventure.text.format.NamedTextColor.RED));
            return;
        }

        // Spawn particles at origin
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 20, 0.3, 0.5, 0.3, 0.1);

        player.teleport(dest);

        // Spawn particles at destination
        player.getWorld().spawnParticle(Particle.PORTAL, dest, 20, 0.3, 0.5, 0.3, 0.1);
        player.getWorld().playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);

        cm.setCooldown(player, getCooldownKey(), COOLDOWN_SECONDS);
    }

    private Location findTeleportDestination(Player player) {
        Location loc = player.getLocation();
        Vector dir = loc.getDirection().normalize();
        dir.setY(0);
        if (dir.lengthSquared() == 0) return null;
        dir.normalize();

        for (int i = TELEPORT_DISTANCE; i >= 1; i--) {
            Location check = loc.clone().add(dir.clone().multiply(i));
            check.setY(loc.getY());
            // Find safe Y
            Location safe = findSafeY(check);
            if (safe != null) return safe;
        }
        return null;
    }

    private Location findSafeY(Location loc) {
        Location check = loc.clone();
        // Check from current Y up/down
        for (int dy = 0; dy >= -3; dy--) {
            Location test = check.clone().add(0, dy, 0);
            Block feet = test.getBlock();
            Block head = test.clone().add(0, 1, 0).getBlock();
            Block ground = test.clone().add(0, -1, 0).getBlock();
            if (feet.isPassable() && head.isPassable() && !ground.isPassable()) {
                return test.add(0.5, 0, 0.5);
            }
        }
        for (int dy = 1; dy <= 2; dy++) {
            Location test = check.clone().add(0, dy, 0);
            Block feet = test.getBlock();
            Block head = test.clone().add(0, 1, 0).getBlock();
            Block ground = test.clone().add(0, -1, 0).getBlock();
            if (feet.isPassable() && head.isPassable() && !ground.isPassable()) {
                return test.add(0.5, 0, 0.5);
            }
        }
        return null;
    }

    @Override
    public void onUnequip(Player player) {
        sneaking.remove(player.getUniqueId());
    }
}
