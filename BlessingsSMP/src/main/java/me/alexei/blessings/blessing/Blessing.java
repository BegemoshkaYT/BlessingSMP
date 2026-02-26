package me.alexei.blessings.blessing;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

/**
 * Interface representing a Blessing.
 * Only override the methods relevant to your blessing.
 */
public interface Blessing {

    /** Internal ID used for storage, e.g. "wrath" */
    String getId();

    /** Display name shown in GUI */
    String getName();

    /** Short description for GUI */
    String getDescription();

    /** Material used as icon in the GUI */
    org.bukkit.Material getIcon();

    // --- Event hooks ---

    /** Called when the player WITH this blessing hits another entity */
    default void onHit(Player player, EntityDamageByEntityEvent event) {}

    /** Called when the player WITH this blessing takes damage */
    default void onDamageTaken(Player player, EntityDamageEvent event) {}

    /** Called when the player WITH this blessing kills another entity */
    default void onKill(Player player, PlayerDeathEvent event) {}

    /** Called when the player WITH this blessing moves */
    default void onMove(Player player, PlayerMoveEvent event) {}

    /** Called when the player WITH this blessing toggles sneak */
    default void onSneak(Player player, PlayerToggleSneakEvent event) {}

    /** Called when the player WITH this blessing right-clicks */
    default void onInteract(Player player, PlayerInteractEvent event) {}

    /** Called periodically (every 20 ticks) for passive upkeep */
    default void onPassiveTick(Player player) {}

    /** Called when the blessing is equipped by a player */
    default void onEquip(Player player) {}

    /** Called when the blessing is unequipped from a player */
    default void onUnequip(Player player) {}

    // --- Active ability ---

    default boolean hasActiveAbility() { return false; }

    /** Cooldown in seconds. Return 0 for no cooldown. */
    default int getCooldown() { return 0; }

    /** The key used in the CooldownManager for this blessing's active ability */
    default String getCooldownKey() { return getId() + "_active"; }
}
