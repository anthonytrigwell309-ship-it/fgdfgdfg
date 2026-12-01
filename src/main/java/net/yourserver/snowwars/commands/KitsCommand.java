package net.yourserver.snowwars.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class KitsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.AQUA + "Kits: " + ChatColor.WHITE + "/kits crystal, /kits cpvp");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "crystal" -> {
                giveDiamondCrystalKit(player);
                player.sendMessage(ChatColor.GREEN + "You received the Crystal PvP kit!");
            }
            case "cpvp" -> {
                giveFullNetheriteCpvpKit(player);
                player.sendMessage(ChatColor.GREEN + "You received the Full Netherite CPvP kit!");
            }
            default -> player.sendMessage(ChatColor.RED + "Unknown kit. Try /kits crystal or /kits cpvp");
        }
        return true;
    }

    private void giveDiamondCrystalKit(Player player) {
        player.getInventory().clear();

        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 5);
        sword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);

        ItemStack pickaxe = new ItemStack(Material.GOLDEN_PICKAXE, 1);
        pickaxe.addUnsafeEnchantment(Enchantment.DIG_SPEED, 5);

        for (Material mat : new Material[]{Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE,
                Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS}) {
            ItemStack piece = new ItemStack(mat);
            piece.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4);
            player.getInventory().addItem(piece);
        }

        player.getInventory().addItem(sword, pickaxe,
                new ItemStack(Material.OBSIDIAN, 16),
                new ItemStack(Material.END_CRYSTAL, 16),
                new ItemStack(Material.GOLDEN_APPLE, 6),
                new ItemStack(Material.TOTEM_OF_UNDYING, 1));
    }

    /** Mirrors the inventory from the screenshot: full netherite armor, two rows of totems, notch apples,
     *  obsidian, end crystals, ender pearls, shulker boxes, cobwebs, pickaxe and sword.
     *  Also used by /mediakit, which is why this is public and static. */
    public static void giveFullNetheriteCpvpKit(Player player) {
        player.getInventory().clear();

        for (Material mat : new Material[]{Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE,
                Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS}) {
            ItemStack piece = new ItemStack(mat);
            piece.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4);
            piece.addUnsafeEnchantment(Enchantment.DURABILITY, 3);
            player.getInventory().addItem(piece);
        }

        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 5);
        sword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);
        sword.addUnsafeEnchantment(Enchantment.DURABILITY, 3);

        ItemStack pickaxe = new ItemStack(Material.NETHERITE_PICKAXE);
        pickaxe.addUnsafeEnchantment(Enchantment.DIG_SPEED, 5);
        pickaxe.addUnsafeEnchantment(Enchantment.DURABILITY, 3);

        // two full rows of totems, like the screenshot
        player.getInventory().addItem(new ItemStack(Material.TOTEM_OF_UNDYING, 64));
        player.getInventory().addItem(new ItemStack(Material.TOTEM_OF_UNDYING, 64));

        player.getInventory().addItem(sword, pickaxe,
                new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 16),
                new ItemStack(Material.OBSIDIAN, 64),
                new ItemStack(Material.END_CRYSTAL, 64),
                new ItemStack(Material.ENDER_PEARL, 16),
                new ItemStack(Material.COBWEB, 64),
                new ItemStack(Material.SHULKER_BOX, 2));
    }
}
