package me.alexei.blessings.blessing;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.gui.DragonCovenantGUI;
import me.alexei.blessings.manager.BlessingManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.block.Action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Dragon's Covenant - Legendary blessing.
 * Can transform into any other blessing via GUI.
 * Reverts to base form on player death (item drop).
 * When active as another blessing, delegates all events to that blessing.
 */
public class DragonCovenantBlessing implements Blessing {

    public static final String ITEM_NBT_KEY = "dragon_covenant";
    public static final String FORM_NBT_KEY = "dragon_covenant_form";

    // Per-player current form (blessing ID they've transformed into, or null for base)
    private final Map<UUID, String> playerForms = new HashMap<>();

    @Override
    public String getId() { return "dragonscovenant"; }

    @Override
    public String getName() { return "Dragon's Covenant"; }

    @Override
    public String getDescription() { return "Legendary. Transform into any blessing. Reverts on death."; }

    @Override
    public Material getIcon() { return Material.DRAGON_EGG; }

    // --- Delegation helpers ---

    private Blessing getActiveForm(Player player) {
        String formId = playerForms.get(player.getUniqueId());
        if (formId == null) return null;
        return BlessingRegistry.getById(formId);
    }

    public void setForm(Player player, String blessingId) {
        if (blessingId == null || blessingId.equalsIgnoreCase(getId())) {
            playerForms.remove(player.getUniqueId());
            player.sendMessage(Component.text("Dragon's Covenant ", NamedTextColor.GOLD)
                    .append(Component.text("has reverted to its base form.", NamedTextColor.WHITE)));
        } else {
            playerForms.put(player.getUniqueId(), blessingId);
            Blessing b = BlessingRegistry.getById(blessingId);
            if (b != null) {
                player.sendMessage(Component.text("Dragon's Covenant ", NamedTextColor.GOLD)
                        .append(Component.text("transformed into ", NamedTextColor.WHITE))
                        .append(Component.text(b.getName(), NamedTextColor.YELLOW).decorate(TextDecoration.BOLD))
                        .append(Component.text("!", NamedTextColor.WHITE)));
                b.onEquip(player);
            }
        }
    }

    public String getCurrentForm(Player player) {
        return playerForms.get(player.getUniqueId());
    }

    // --- Event delegation ---

    @Override
    public void onHit(Player player, EntityDamageByEntityEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onHit(player, event);
    }

    @Override
    public void onDamageTaken(Player player, EntityDamageEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onDamageTaken(player, event);
    }

    @Override
    public void onKill(Player player, PlayerDeathEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onKill(player, event);
    }

    @Override
    public void onMove(Player player, PlayerMoveEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onMove(player, event);
    }

    @Override
    public void onSneak(Player player, PlayerToggleSneakEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onSneak(player, event);
    }

    @Override
    public void onInteract(Player player, PlayerInteractEvent event) {
        Blessing f = getActiveForm(player);
        if (f != null) {
            f.onInteract(player, event);
            return;
        }
        // Base form: open GUI on right click
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            // Check if holding the Dragon Covenant item
            ItemStack held = player.getInventory().getItemInMainHand();
            if (isDragonCovenantItem(held)) {
                event.setCancelled(true);
                new DragonCovenantGUI(player, this).open();
            }
        }
    }

    @Override
    public void onPassiveTick(Player player) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onPassiveTick(player);
    }

    @Override
    public void onEquip(Player player) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onEquip(player);
    }

    @Override
    public void onUnequip(Player player) {
        Blessing f = getActiveForm(player);
        if (f != null) f.onUnequip(player);
        playerForms.remove(player.getUniqueId());
    }

    @Override
    public boolean hasActiveAbility() {
        return true; // Always has the transform ability
    }

    // --- Static item creation ---

    public static ItemStack createDragonCovenantItem() {
        ItemStack item = new ItemStack(Material.DRAGON_EGG);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Dragon's Covenant", NamedTextColor.GOLD)
                    .decoration(TextDecoration.ITALIC, false)
                    .decorate(TextDecoration.BOLD));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("A legendary blessing forged", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("from the Dragon's Egg.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            lore.add(Component.text("Can transform into any blessing.", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Reverts on death.", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            lore.add(Component.text("Right-click to open transform menu", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);

            NamespacedKey key = new NamespacedKey(BlessingsPlugin.getInstance(), ITEM_NBT_KEY);
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isDragonCovenantItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        NamespacedKey key = new NamespacedKey(BlessingsPlugin.getInstance(), ITEM_NBT_KEY);
        return meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}
