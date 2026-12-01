package net.yourserver.snowwars.managers;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * "Bots" are real mobs (Zombies, so they get proper melee AI for free) that
 * are named like players, geared up for PvP, and driven by a repeating task
 * that makes them roam (an RTP-style random teleport) and hunt the nearest
 * real player.
 *
 * IMPORTANT HONESTY NOTE: these are NOT indistinguishable from real players
 * - they still render as a zombie model and won't show up in the real tab
 * list / player-head UI the way an actual player does. Getting a mob that
 * LOOKS exactly like a player (correct skin, correct hitbox, shows in the
 * tab list like a real connection) requires either the Citizens2 plugin
 * or raw NMS fake-player packets, which is a much bigger, version-fragile
 * undertaking outside a single plugin file. This gives you the gameplay
 * (roaming, PvP, leaderboard, inflated player count) without that.
 */
public class BotManager {

    private static final String[] NAME_POOL = {
            "Frosty_Steve", "SnowySasha", "IceKnight99", "PixelHunter", "_Yeti_",
            "ArcticAlex", "BlizzardBob", "TundraTina", "GlacierGus", "WinterWolf"
    };

    private final JavaPlugin plugin;
    private final Map<UUID, Zombie> bots = new HashMap<>();
    private final Map<String, Integer> leaderboard = new LinkedHashMap<>();
    private final Random random = new Random();
    private BukkitTask aiTask;

    public BotManager(JavaPlugin plugin) {
        this.plugin = plugin;
        startAiLoop();
    }

    /** Spawns one bot at the given world's spawn point. Returns the name it was given. */
    public String addBot(World world) {
        String name = pickUnusedName();
        Location spawn = world.getSpawnLocation();

        Zombie bot = world.spawn(spawn, Zombie.class, z -> {
            z.setCustomName(ChatColor.AQUA + name);
            z.setCustomNameVisible(true);
            z.setShouldBurnInDay(false); // don't let it burn up and despawn in daylight
            z.setRemoveWhenFarAway(false);
            z.setAdult();
        });

        equip(bot);
        bots.put(bot.getUniqueId(), bot);
        leaderboard.putIfAbsent(name, 0);
        return name;
    }

    /** Removes one bot (the most recently added). Returns true if one was removed. */
    public boolean removeOne() {
        if (bots.isEmpty()) return false;
        UUID anyId = bots.keySet().iterator().next();
        Zombie bot = bots.remove(anyId);
        if (bot != null && !bot.isDead()) bot.remove();
        return true;
    }

    /** Removes every bot currently tracked. Returns how many were removed. */
    public int removeAll() {
        int count = bots.size();
        for (Zombie bot : bots.values()) {
            if (!bot.isDead()) bot.remove();
        }
        bots.clear();
        return count;
    }

    public int botCount() {
        return bots.size();
    }

    public Map<String, Integer> getLeaderboard() {
        return leaderboard;
    }

    /** Call when a real player gets a kill, so they appear on the same leaderboard as the bots. */
    public void recordPlayerKill(Player player) {
        leaderboard.merge(player.getName(), 1, Integer::sum);
    }

    private void equip(Zombie bot) {
        bot.setBaby(false);
        EntityEquipment eq = bot.getEquipment();
        if (eq == null) return;

        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 5);
        sword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);
        eq.setItemInMainHand(sword);

        eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
        eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
        eq.setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
        eq.setBoots(new ItemStack(Material.NETHERITE_BOOTS));

        eq.setItemInMainHandDropChance(0f);
        eq.setHelmetDropChance(0f);
        eq.setChestplateDropChance(0f);
        eq.setLeggingsDropChance(0f);
        eq.setBootsDropChance(0f);

        bot.setCanPickupItems(false);
    }

    private String pickUnusedName() {
        List<String> inUse = new ArrayList<>();
        for (Zombie z : bots.values()) inUse.add(ChatColor.stripColor(z.getCustomName()));

        for (String candidate : NAME_POOL) {
            if (!inUse.contains(candidate)) return candidate;
        }
        return "Bot_" + (bots.size() + 1); // pool exhausted, fall back to a numbered name
    }

    /** Runs once per second: makes idle bots hunt the nearest player, and occasionally RTPs a bot
     *  to a random spot near spawn so they look like they're roaming rather than standing still,
     *  and nudges the leaderboard so bots look active over time. */
    private void startAiLoop() {
        aiTask = new BukkitRunnable() {
            @Override
            public void run() {
                Iterator<Map.Entry<UUID, Zombie>> it = bots.entrySet().iterator();
                while (it.hasNext()) {
                    Zombie bot = it.next().getValue();
                    if (bot.isDead() || !bot.isValid()) {
                        it.remove();
                        continue;
                    }

                    huntNearestPlayer(bot);

                    if (random.nextInt(30) == 0) { // roughly every 30 seconds on average
                        randomTeleportNear(bot);
                    }
                    if (random.nextInt(45) == 0) { // bots slowly rack up leaderboard kills too
                        String name = ChatColor.stripColor(bot.getCustomName());
                        leaderboard.merge(name, 1, Integer::sum);
                    }
                }
            }
        }.runTaskTimer(plugin, 40L, 20L);
    }

    private void huntNearestPlayer(Zombie bot) {
        Player nearest = null;
        double closest = 48 * 48; // only chase within 48 blocks
        for (Player p : bot.getWorld().getPlayers()) {
            double dist = p.getLocation().distanceSquared(bot.getLocation());
            if (dist < closest) {
                closest = dist;
                nearest = p;
            }
        }
        if (nearest != null) {
            ((Mob) bot).setTarget(nearest); // vanilla zombie AI takes it from here (pathing + attacking)
        }
    }

    private void randomTeleportNear(Zombie bot) {
        Location spawn = bot.getWorld().getSpawnLocation();
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = 10 + random.nextDouble() * 40;
        Location dest = spawn.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
        dest.setY(bot.getWorld().getHighestBlockYAt(dest) + 1);
        bot.teleport(dest);
    }

    public void shutdown() {
        if (aiTask != null) aiTask.cancel();
        removeAll();
    }
}
