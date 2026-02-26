package me.alexei.blessings.command;

import me.alexei.blessings.BlessingsPlugin;
import me.alexei.blessings.blessing.Blessing;
import me.alexei.blessings.blessing.BlessingRegistry;
import me.alexei.blessings.blessing.DragonCovenantBlessing;
import me.alexei.blessings.gui.BlessingsGUI;
import me.alexei.blessings.manager.BlessingManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class BlessingsCommand implements CommandExecutor, TabCompleter {

    private final BlessingsPlugin plugin;

    public BlessingsCommand(BlessingsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            // Console: only allow admin sub-commands
            if (args.length >= 3 && args[0].equalsIgnoreCase("give")) {
                return handleGive(sender, args);
            }
            sender.sendMessage("This command must be run by a player.");
            return true;
        }

        // /blessings → open GUI
        if (args.length == 0) {
            new BlessingsGUI(plugin, player).open();
            return true;
        }

        // /blessings give <player> <blessing>
        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("blessings.admin")) {
                player.sendMessage(Component.text("You don't have permission to use this command.", NamedTextColor.RED));
                return true;
            }
            return handleGive(sender, args);
        }

        // /blessings remove <player> <blessing>
        if (args[0].equalsIgnoreCase("remove")) {
            if (!sender.hasPermission("blessings.admin")) {
                player.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
                return true;
            }
            return handleRemove(sender, args);
        }

        // /blessings list [player]
        if (args[0].equalsIgnoreCase("list")) {
            Player target = args.length >= 2 ? Bukkit.getPlayer(args[1]) : player;
            if (target == null) {
                sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                return true;
            }
            var ids = plugin.getBlessingManager().getBlessingIds(target);
            if (ids.isEmpty()) {
                sender.sendMessage(Component.text(target.getName() + " has no blessings.", NamedTextColor.YELLOW));
            } else {
                sender.sendMessage(Component.text(target.getName() + "'s blessings: " + String.join(", ", ids), NamedTextColor.GREEN));
            }
            return true;
        }

        // /blessings giveitem dragonscovenant - give the physical item
        if (args[0].equalsIgnoreCase("giveitem") && args.length >= 2 && args[1].equalsIgnoreCase("dragonscovenant")) {
            if (!sender.hasPermission("blessings.admin")) {
                player.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
                return true;
            }
            ItemStack dc = DragonCovenantBlessing.createDragonCovenantItem();
            player.getInventory().addItem(dc);
            player.sendMessage(Component.text("Dragon's Covenant item given.", NamedTextColor.GOLD));
            return true;
        }

        new BlessingsGUI(plugin, player).open();
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /blessings give <player> <blessing>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player '" + args[1] + "' not found or offline.", NamedTextColor.RED));
            return true;
        }
        String blessingId = args[2];
        Blessing blessing = BlessingRegistry.getById(blessingId);
        if (blessing == null) {
            sender.sendMessage(Component.text("Unknown blessing: " + blessingId, NamedTextColor.RED));
            return true;
        }
        plugin.getBlessingManager().equipBlessing(target, blessingId);
        sender.sendMessage(Component.text("Gave " + blessing.getName() + " to " + target.getName(), NamedTextColor.GREEN));
        target.sendMessage(Component.text("You received the blessing: ", NamedTextColor.GOLD)
                .append(Component.text(blessing.getName(), NamedTextColor.YELLOW)));
        return true;
    }

    private boolean handleRemove(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /blessings remove <player> <blessing>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
            return true;
        }
        plugin.getBlessingManager().unequipBlessing(target, args[2]);
        sender.sendMessage(Component.text("Removed blessing " + args[2] + " from " + target.getName(), NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            for (String sub : List.of("give", "remove", "list", "giveitem")) {
                if (sub.startsWith(args[0].toLowerCase())) completions.add(sub);
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("list")) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) completions.add(p.getName());
                }
            } else if (args[0].equalsIgnoreCase("giveitem")) {
                completions.add("dragonscovenant");
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove")) {
                for (Blessing b : BlessingRegistry.getAll()) {
                    if (b.getId().toLowerCase().startsWith(args[2].toLowerCase())) completions.add(b.getId());
                }
            }
        }
        return completions;
    }
}
