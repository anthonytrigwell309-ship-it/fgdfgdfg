package net.yourserver.snowwars.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MediaKitCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        // Give the full netherite CPvP loadout first...
        KitsCommand.giveFullNetheriteCpvpKit(player);

        // ...then add the streamer/content-creator tools on top.
        player.getInventory().addItem(
                named(Material.COMPASS, ChatColor.GOLD + "Hub Compass"),
                named(Material.NAME_TAG, ChatColor.AQUA + "Rename Tag"),
                named(Material.CLOCK, ChatColor.YELLOW + "Server Time"),
                named(Material.FIREWORK_ROCKET, ChatColor.LIGHT_PURPLE + "Hype Firework"),
                named(Material.FILLED_MAP, ChatColor.GREEN + "World Map"));

        player.sendMessage(ChatColor.GREEN + "You received the Media Kit — full netherite CPvP gear plus streamer tools!");
        return true;
    }

    private ItemStack named(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }
}
