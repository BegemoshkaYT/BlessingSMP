package me.alexei.blessings.gui;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import me.alexei.blessings.blessing.BlessingRegistry;
import me.alexei.blessings.blessing.DragonCovenantBlessing;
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

import java.util.ArrayList;
import java.util.List;

public class DragonCovenantGUI implements Listener {

    private final Player player;
    private final DragonCovenantBlessing dragonBlessing;
    private Inventory inventory;
    private final List<Blessing> blessingList;
    private static final int GUI_SIZE = 45;

    public DragonCovenantGUI(Player player, DragonCovenantBlessing dragonBlessing) {
        this.player = player;
        this.dragonBlessing = dragonBlessing;
        this.blessingList = BlessingRegistry.getAllList();
    }

    public void open() {
        inventory = Bukkit.createInventory(null, GUI_SIZE,
                Component.text("Dragon's Covenant - Transform", NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        populate();
        player.openInventory(inventory);
        Bukkit.getPluginManager().registerEvents(this, BlessingsPlugin.getInstance());
    }

    private void populate() {
        // Fill with black glass
        ItemStack border = makePane(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < GUI_SIZE; i++) inventory.setItem(i, border);

        String currentForm = dragonBlessing.getCurrentForm(player);

        // Place blessing options
        int slot = 10;
        for (Blessing blessing : blessingList) {
            if (blessing.getId().equals(dragonBlessing.getId())) continue; // skip dragon itself
            if (slot >= 35) break;

            boolean isActive = blessing.getId().equalsIgnoreCase(currentForm);
            inventory.setItem(slot, makeBlessingItem(blessing, isActive));
            slot++;
            if (slot % 9 == 8) slot += 2;
        }

        // Revert button at slot 40
        ItemStack revert = new ItemStack(Material.DRAGON_EGG);
        ItemMeta rm = revert.getItemMeta();
        rm.displayName(Component.text("Revert to Dragon's Covenant", NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false).decorate(TextDecoration.BOLD));
        List<Component> rl = new ArrayList<>();
        rl.add(Component.text("Remove current form and", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        rl.add(Component.text("return to base Dragon's Covenant.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        rm.lore(rl);
        revert.setItemMeta(rm);
        inventory.setItem(40, revert);
    }

    private ItemStack makeBlessingItem(Blessing blessing, boolean active) {
        ItemStack item = new ItemStack(blessing.getIcon());
        ItemMeta meta = item.getItemMeta();
        NamedTextColor color = active ? NamedTextColor.GREEN : NamedTextColor.YELLOW;
        meta.displayName(Component.text(blessing.getName(), color)
                .decoration(TextDecoration.ITALIC, false).decorate(TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text(blessing.getDescription(), NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        if (active) {
            lore.add(Component.text("✔ Active Form", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        } else {
            lore.add(Component.text("Click to transform", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack makePane(Material mat, String name) {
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

        // Revert button
        if (slot == 40) {
            dragonBlessing.setForm(player, null);
            player.closeInventory();
            return;
        }

        int index = slotToIndex(slot);
        // Build filtered list (excluding dragon itself)
        List<Blessing> filtered = new ArrayList<>();
        for (Blessing b : blessingList) {
            if (!b.getId().equals(dragonBlessing.getId())) filtered.add(b);
        }
        if (index < 0 || index >= filtered.size()) return;

        Blessing chosen = filtered.get(index);
        dragonBlessing.setForm(player, chosen.getId());
        player.closeInventory();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player closer)) return;
        if (!closer.getUniqueId().equals(player.getUniqueId())) return;
        if (event.getInventory() != inventory) return;
        InventoryClickEvent.getHandlerList().unregister(this);
        InventoryCloseEvent.getHandlerList().unregister(this);
    }

    private int slotToIndex(int slot) {
        int row = slot / 9;
        int col = slot % 9;
        if (col == 0 || col == 8) return -1;
        if (row == 0 || row == 4) return -1;
        return (row - 1) * 7 + (col - 1);
    }
}
