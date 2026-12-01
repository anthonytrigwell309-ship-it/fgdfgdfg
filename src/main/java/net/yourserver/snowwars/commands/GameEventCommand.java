package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.EventManager;
import net.yourserver.snowwars.managers.EventManager.GameEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class GameEventCommand implements CommandExecutor {

    private final EventManager eventManager;

    public GameEventCommand(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /gameevent <event> <start|stop>");
            sender.sendMessage(ChatColor.GRAY + "Available: " + Arrays.toString(GameEvent.values()));
            return true;
        }

        GameEvent event;
        try {
            event = GameEvent.valueOf(args[0].toUpperCase());
        } catch (IllegalArgumentException e) {
            sender.sendMessage(ChatColor.RED + "Unknown event. Options: " + Arrays.toString(GameEvent.values()));
            return true;
        }

        switch (args[1].toLowerCase()) {
            case "start" -> {
                World world = (sender instanceof Player p) ? p.getWorld() : Bukkit.getWorlds().get(0);
                if (eventManager.startEvent(event, world)) {
                    sender.sendMessage(ChatColor.GREEN + "Started " + event.name() + "! Arena built.");
                } else {
                    sender.sendMessage(ChatColor.RED + "An event is already running.");
                }
            }
            case "stop" -> {
                if (eventManager.stopEvent(event)) {
                    sender.sendMessage(ChatColor.GREEN + "Stopped " + event.name() + ". Arena cleared.");
                } else {
                    sender.sendMessage(ChatColor.RED + "That event isn't currently running.");
                }
            }
            default -> sender.sendMessage(ChatColor.YELLOW + "Usage: /gameevent <event> <start|stop>");
        }
        return true;
    }
}
