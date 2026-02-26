package me.alexei.blessings.gui;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import me.alexei.blessings.blessing.BlessingRegistry;
import me.alexei.blessings.manager.BlessingManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class BlessingsGUI implements Listener {

    private final BlessingsPlugin plugin;
    private final Player player;
    private Inventory inventory;
    private final List<Blessing> blessingList;
    private static final int GUI_SIZE = 54;
    private static final String TITLE = "✦ Blessings";

    // Track open GUIs: player UUID → GUI instance
    private static final Map<UUID, BlessingsGUI> openGUIs = new HashMap<>();

    public BlessingsGUI(BlessingsPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.blessingList = BlessingRegistry.getAllList();
    }

    public void open() {
        inventory = Bukkit.createInventory(null, GUI_SIZE, Component.text(TITLE, NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        populate();
        player.openInventory(inventory);
        openGUIs.put(player.getUniqueId(), this);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private void populate() {
        BlessingManager bm = plugin.getBlessingManager();
        Set<String> equipped = bm.getBlessingIds(player);

        // Fill border with gray glass
        ItemStack border = glassPane(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < GUI_SIZE; i++) inventory.setItem(i, border);

        // Place blessings starting at slot 10
        int slot = 10;
        for (Blessing blessing : blessingList) {
            if (slot >= 44) break;
            boolean isEquipped = equipped.contains(blessing.getId().toLowerCase());
            inventory.setItem(slot, createBlessingItem(blessing, isEquipped));
            // Skip border slots
            slot++;
            if (slot % 9 == 8) slot += 2; // skip right border and left border of next row
        }

        // Info item
        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta meta = info.getItemMeta();
        meta.displayName(Component.text("Your Blessings", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false).decorate(TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        if (equipped.isEmpty()) {
            lore.add(Component.text("No blessings equipped.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        } else {
            lore.add(Component.text("Equipped:", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            for (String id : equipped) {
                Blessing b = BlessingRegistry.getById(id);
                if (b != null) lore.add(Component.text("  • " + b.getName(), NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
            }
        }
        lore.add(Component.empty());
        lore.add(Component.text("Click a blessing to equip/unequip.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        info.setItemMeta(meta);
        inventory.setItem(4, info);
    }

    private ItemStack createBlessingItem(Blessing blessing, boolean equipped) {
        ItemStack item = new ItemStack(blessing.getIcon());
        ItemMeta meta = item.getItemMeta();
        NamedTextColor nameColor = equipped ? NamedTextColor.GREEN : NamedTextColor.YELLOW;
        meta.displayName(Component.text(blessing.getName(), nameColor)
                .decoration(TextDecoration.ITALIC, false)
                .decorate(TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        // Word-wrap description
        lore.add(Component.text(blessing.getDescription(), NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        if (blessing.hasActiveAbility() && blessing.getCooldown() > 0) {
            lore.add(Component.text("Cooldown: " + formatCooldown(blessing.getCooldown()), NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
        }
        if (equipped) {
            lore.add(Component.text("✔ Equipped", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Click to unequip", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        } else {
            lore.add(Component.text("Click to equip", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private String formatCooldown(int seconds) {
        if (seconds >= 60) return (seconds / 60) + "m " + (seconds % 60 != 0 ? seconds % 60 + "s" : "");
        return seconds + "s";
    }

    private ItemStack glassPane(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player clicker)) return;
        if (!clicker.getUniqueId().equals(player.getUniqueId())) return;
        if (event.getInventory() != inventory) return;

        event.setCancelled(true);

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= GUI_SIZE) return;

        // Determine which blessing was clicked
        // Blessings start at slot 10, skip border slots
        int blessingIndex = slotToIndex(slot);
        if (blessingIndex < 0 || blessingIndex >= blessingList.size()) return;

        Blessing blessing = blessingList.get(blessingIndex);
        BlessingManager bm = plugin.getBlessingManager();

        if (bm.hasBlessing(player, blessing)) {
            bm.unequipBlessing(player, blessing.getId());
        } else {
            bm.equipBlessing(player, blessing.getId());
        }

        // Refresh GUI
        populate();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player closer)) return;
        if (!closer.getUniqueId().equals(player.getUniqueId())) return;
        if (event.getInventory() != inventory) return;
        openGUIs.remove(player.getUniqueId());
        InventoryClickEvent.getHandlerList().unregister(this);
        InventoryCloseEvent.getHandlerList().unregister(this);
    }

    /**
     * Convert a GUI slot to a blessing list index.
     * Blessings start at slot 10 (row 1, col 1), skip col 0, col 8.
     */
    private int slotToIndex(int slot) {
        int row = slot / 9;
        int col = slot % 9;
        if (col == 0 || col == 8) return -1;
        if (row == 0 || row == 5) return -1;
        int index = (row - 1) * 7 + (col - 1);
        return index;
    }
}
