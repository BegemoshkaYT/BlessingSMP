package me.alexei.blessings.manager;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import me.alexei.blessings.blessing.BlessingRegistry;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Manages multiple blessings per player (unlimited blessings mode).
 * UUID → Set<BlessingId>
 */
public class BlessingManager {

    private final BlessingsPlugin plugin;
    // UUID → list of equipped blessing IDs
    private final Map<UUID, Set<String>> playerBlessings = new HashMap<>();
    private File dataFile;
    private YamlConfiguration dataConfig;
    private BukkitTask passiveTask;

    public BlessingManager(BlessingsPlugin plugin) {
        this.plugin = plugin;
        loadData();
    }

    // --- Data persistence ---

    private void loadData() {
        dataFile = new File(plugin.getDataFolder(), "blessings_data.yml");
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } catch (IOException e) { plugin.getLogger().warning("Could not create blessings_data.yml"); }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        for (String uuidStr : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                List<String> ids = dataConfig.getStringList(uuidStr);
                Set<String> valid = new LinkedHashSet<>();
                for (String id : ids) {
                    if (BlessingRegistry.getById(id) != null) valid.add(id.toLowerCase());
                }
                if (!valid.isEmpty()) playerBlessings.put(uuid, valid);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveData() {
        for (Map.Entry<UUID, Set<String>> entry : playerBlessings.entrySet()) {
            dataConfig.set(entry.getKey().toString(), new ArrayList<>(entry.getValue()));
        }
        try { dataConfig.save(dataFile); } catch (IOException e) { plugin.getLogger().warning("Could not save blessings_data.yml"); }
    }

    // --- Equip / Unequip ---

    public boolean hasBlessing(Player player, String blessingId) {
        Set<String> blessings = playerBlessings.get(player.getUniqueId());
        return blessings != null && blessings.contains(blessingId.toLowerCase());
    }

    public boolean hasBlessing(Player player, Blessing blessing) {
        return hasBlessing(player, blessing.getId());
    }

    public void equipBlessing(Player player, String blessingId) {
        Blessing blessing = BlessingRegistry.getById(blessingId);
        if (blessing == null) return;

        Set<String> blessings = playerBlessings.computeIfAbsent(player.getUniqueId(), k -> new LinkedHashSet<>());
        if (!blessings.contains(blessingId.toLowerCase())) {
            blessings.add(blessingId.toLowerCase());
            blessing.onEquip(player);
        }
    }

    public void unequipBlessing(Player player, String blessingId) {
        Blessing blessing = BlessingRegistry.getById(blessingId);
        Set<String> blessings = playerBlessings.get(player.getUniqueId());
        if (blessings != null && blessings.remove(blessingId.toLowerCase())) {
            if (blessing != null) blessing.onUnequip(player);
        }
    }

    public void unequipAll(Player player) {
        Set<String> blessings = playerBlessings.get(player.getUniqueId());
        if (blessings == null) return;
        for (String id : new HashSet<>(blessings)) {
            Blessing b = BlessingRegistry.getById(id);
            if (b != null) b.onUnequip(player);
        }
        blessings.clear();
    }

    /**
     * Get all active blessings for a player.
     */
    public Set<Blessing> getBlessings(Player player) {
        Set<String> ids = playerBlessings.get(player.getUniqueId());
        if (ids == null || ids.isEmpty()) return Collections.emptySet();
        Set<Blessing> result = new LinkedHashSet<>();
        for (String id : ids) {
            Blessing b = BlessingRegistry.getById(id);
            if (b != null) result.add(b);
        }
        return result;
    }

    public Set<String> getBlessingIds(Player player) {
        Set<String> ids = playerBlessings.get(player.getUniqueId());
        return ids != null ? Collections.unmodifiableSet(ids) : Collections.emptySet();
    }

    // --- Passive tick task ---

    public void startPassiveTask() {
        passiveTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                for (Blessing blessing : getBlessings(player)) {
                    try {
                        blessing.onPassiveTick(player);
                    } catch (Exception e) {
                        plugin.getLogger().warning("Error in passive tick for " + blessing.getId() + ": " + e.getMessage());
                    }
                }
            }
        }, 20L, 20L);
    }

    // --- Admin helpers ---

    public void setPlayerBlessingIds(UUID uuid, Set<String> ids) {
        playerBlessings.put(uuid, new LinkedHashSet<>(ids));
    }
}
