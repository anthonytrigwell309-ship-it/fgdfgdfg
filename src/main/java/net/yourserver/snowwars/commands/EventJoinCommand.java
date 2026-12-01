package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.EventManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EventJoinCommand implements CommandExecutor {

    private final EventManager eventManager;

    public EventJoinCommand(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (eventManager.getActiveEvent() == null) {
            player.sendMessage(ChatColor.RED + "There's no event running right now.");
            return true;
        }

        if (!eventManager.join(player)) {
            player.sendMessage(ChatColor.YELLOW + "You're already in the event.");
        }
        return true;
    }
}
