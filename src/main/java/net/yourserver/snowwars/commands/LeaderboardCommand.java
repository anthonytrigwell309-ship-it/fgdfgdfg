package net.yourserver.snowwars.commands;

import net.yourserver.snowwars.managers.BotManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LeaderboardCommand implements CommandExecutor {

    private final BotManager botManager;

    public LeaderboardCommand(BotManager botManager) {
        this.botManager = botManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Map<String, Integer> scores = botManager.getLeaderboard();

        if (scores.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No kills recorded yet.");
            return true;
        }

        List<Map.Entry<String, Integer>> top = scores.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(10)
                .collect(Collectors.toList());

        sender.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "=== Top Kills ===");
        int rank = 1;
        for (Map.Entry<String, Integer> entry : top) {
            sender.sendMessage(ChatColor.YELLOW + "" + rank + ". " + ChatColor.AQUA + entry.getKey()
                    + ChatColor.WHITE + " - " + entry.getValue() + " kills");
            rank++;
        }
        return true;
    }
}
