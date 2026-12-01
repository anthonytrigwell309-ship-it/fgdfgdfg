package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.ChristmasManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChristmasCommand implements CommandExecutor {

    private final ChristmasManager manager;

    public ChristmasCommand(ChristmasManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /christmas <add|remove>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "add" -> {
                manager.build(player.getLocation());
                player.sendMessage(ChatColor.GREEN + "Christmas countdown kiosk placed! It'll switch to "
                        + "New Year's after the 25th, then vanish until next December on its own.");
            }
            case "remove" -> {
                manager.remove();
                player.sendMessage(ChatColor.GREEN + "Countdown kiosk removed.");
            }
            default -> player.sendMessage(ChatColor.YELLOW + "Usage: /christmas <add|remove>");
        }
        return true;
    }
}
