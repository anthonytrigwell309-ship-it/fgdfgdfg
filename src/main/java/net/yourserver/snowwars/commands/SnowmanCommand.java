package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.SnowmanManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SnowmanCommand implements CommandExecutor {

    private final SnowmanManager snowmanManager;

    public SnowmanCommand(SnowmanManager snowmanManager) {
        this.snowmanManager = snowmanManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /snowman <add|remove>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "add" -> {
                snowmanManager.build(player.getLocation());
                player.sendMessage(ChatColor.AQUA + "☃ Snowman placed! (" + snowmanManager.count() + " total)");
            }
            case "remove" -> {
                boolean removed = snowmanManager.removeNearest(player.getLocation(), 15.0);
                if (removed) {
                    player.sendMessage(ChatColor.AQUA + "Nearest snowman removed.");
                } else {
                    player.sendMessage(ChatColor.RED + "No snowman within range.");
                }
            }
            default -> player.sendMessage(ChatColor.YELLOW + "Usage: /snowman <add|remove>");
        }
        return true;
    }
}
