package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.BotManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BotsCommand implements CommandExecutor {

    private final BotManager botManager;

    public BotsCommand(BotManager botManager) {
        this.botManager = botManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /bots <add [count]|remove [count|all]|list>");
            return true;
        }

        World world = (sender instanceof Player p) ? p.getWorld() : Bukkit.getWorlds().get(0);

        switch (args[0].toLowerCase()) {
            case "add" -> {
                int count = parseCount(args, 1);
                for (int i = 0; i < count; i++) {
                    String name = botManager.addBot(world);
                    sender.sendMessage(ChatColor.GREEN + "Spawned bot " + ChatColor.AQUA + name
                            + ChatColor.GREEN + " at spawn.");
                }
            }
            case "remove" -> {
                if (args.length > 1 && args[1].equalsIgnoreCase("all")) {
                    int removed = botManager.removeAll();
                    sender.sendMessage(ChatColor.GREEN + "Removed " + removed + " bot(s).");
                } else {
                    int count = parseCount(args, 1);
                    int removed = 0;
                    for (int i = 0; i < count; i++) {
                        if (botManager.removeOne()) removed++;
                    }
                    sender.sendMessage(ChatColor.GREEN + "Removed " + removed + " bot(s).");
                }
            }
            case "list" -> sender.sendMessage(ChatColor.AQUA + "Active bots: " + botManager.botCount());
            default -> sender.sendMessage(ChatColor.YELLOW + "Usage: /bots <add [count]|remove [count|all]|list>");
        }
        return true;
    }

    private int parseCount(String[] args, int index) {
        if (args.length <= index) return 1;
        try {
            return Math.max(1, Integer.parseInt(args[index]));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
