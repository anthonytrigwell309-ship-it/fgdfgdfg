package net.yourserver.snowwars.managers;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Handles custom events started with /gameevent <name> start and stopped
 * with /gameevent <name> stop. Players opt in either by typing /eventjoin
 * or by clicking the [CLICK TO JOIN] link that gets broadcast in chat.
 * Starting an event builds a disposable bedrock arena (ArenaManager) and
 * teleports joiners into it; stopping the event sends everyone home and
 * wipes the arena.
 */
public class EventManager {

    public enum GameEvent {
        CHAOS, METEOR_SHOWER, FREEZE_TAG, LOW_GRAVITY, INVISIBLE_RUSH,
        GIANT_STRENGTH, BLINDNESS_CHAOS, BOUNCE_HOUSE, FIRE_FLOOR,
        FIREWORK_BARRAGE, RANDOM_TELEPORT, SNOW_GOLEM_SQUAD,
        LAVA_RISING, POISON_CLOUD, ARENA_SHRINK, TELEPORT_SWAP,
        SUDDEN_DEATH, COMET_RAIN
    }

    private static final PotionEffectType[] MANAGED_EFFECTS = {
            PotionEffectType.SPEED, PotionEffectType.JUMP, PotionEffectType.SLOW,
            PotionEffectType.SLOW_DIGGING, PotionEffectType.SLOW_FALLING,
            PotionEffectType.INVISIBILITY, PotionEffectType.INCREASE_DAMAGE,
            PotionEffectType.BLINDNESS, PotionEffectType.FIRE_RESISTANCE,
            PotionEffectType.POISON
    };

    private final JavaPlugin plugin;
    private final ArenaManager arenaManager;
    private final Set<Player> participants = new HashSet<>();
    private final Map<Player, Location> returnLocations = new HashMap<>();
    private GameEvent activeEvent;
    private BukkitTask tickTask;
    private int ticks;

    public EventManager(JavaPlugin plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    public GameEvent getActiveEvent() {
        return activeEvent;
    }

    public boolean isParticipant(Player player) {
        return participants.contains(player);
    }

    public boolean startEvent(GameEvent event, World world) {
        if (activeEvent != null) return false;
        activeEvent = event;
        participants.clear();
        returnLocations.clear();
        ticks = 0;
        arenaManager.build(world); // fresh, unbreakable sky arena for this event only
        broadcastJoinPrompt(event);
        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                ticks++;
                tickEvent();
            }
        }.runTaskTimer(plugin, 0L, 20L); // once per second
        return true;
    }

    public boolean stopEvent(GameEvent event) {
        if (activeEvent != event) return false;
        if (tickTask != null) tickTask.cancel();

        for (Player p : participants) {
            for (PotionEffectType type : MANAGED_EFFECTS) p.removePotionEffect(type);
            Location back = returnLocations.get(p);
            if (back != null) p.teleport(back); // send everyone home before the arena vanishes
        }

        arenaManager.clear(); // the arena disappears completely
        Bukkit.broadcastMessage(ChatColor.RED + "The " + ChatColor.BOLD + event.name()
                + ChatColor.RESET + ChatColor.RED + " event has ended! The arena has vanished.");

        participants.clear();
        returnLocations.clear();
        activeEvent = null;
        return true;
    }

    /** Called from /eventjoin and from the clickable chat link. */
    public boolean join(Player player) {
        if (activeEvent == null) return false;
        if (participants.add(player)) {
            returnLocations.put(player, player.getLocation());
            player.teleport(arenaManager.getSpawnPoint());
            player.sendMessage(ChatColor.GREEN + "You joined the " + activeEvent.name()
                    + " event and were teleported to the arena!");
            applyJoinEffect(player);
            return true;
        }
        return false;
    }

    private void applyJoinEffect(Player player) {
        switch (activeEvent) {
            case CHAOS -> { give(player, PotionEffectType.SPEED, 1); give(player, PotionEffectType.JUMP, 1); }
            case FREEZE_TAG -> give(player, PotionEffectType.SLOW, 0);
            case LOW_GRAVITY -> { give(player, PotionEffectType.SLOW_FALLING, 0); give(player, PotionEffectType.JUMP, 3); }
            case INVISIBLE_RUSH -> { give(player, PotionEffectType.INVISIBILITY, 0); give(player, PotionEffectType.SPEED, 1); }
            case GIANT_STRENGTH -> { give(player, PotionEffectType.INCREASE_DAMAGE, 2); give(player, PotionEffectType.SLOW, 0); }
            case BLINDNESS_CHAOS -> { give(player, PotionEffectType.BLINDNESS, 0); give(player, PotionEffectType.SPEED, 0); }
            case BOUNCE_HOUSE -> { give(player, PotionEffectType.JUMP, 4); give(player, PotionEffectType.SLOW_FALLING, 0); }
            case FIRE_FLOOR -> give(player, PotionEffectType.FIRE_RESISTANCE, 0);
            case SNOW_GOLEM_SQUAD -> spawnAllyGolem(player);
            case SUDDEN_DEATH -> give(player, PotionEffectType.SPEED, 0); // damage rule lives in SnowGameListener
            case LAVA_RISING -> give(player, PotionEffectType.FIRE_RESISTANCE, 0); // survivable if you fall behind
            case ARENA_SHRINK, RANDOM_TELEPORT, TELEPORT_SWAP, COMET_RAIN, POISON_CLOUD, METEOR_SHOWER, FIREWORK_BARRAGE -> {
                // purely tick-driven, nothing to apply on join
            }
        }
    }

    private void give(Player player, PotionEffectType type, int amplifier) {
        player.addPotionEffect(new PotionEffect(type, 999999, amplifier, false, false));
    }

    private void spawnAllyGolem(Player player) {
        Location spawnAt = player.getLocation().add(1, 0, 1);
        Snowman golem = player.getWorld().spawn(spawnAt, Snowman.class);
        golem.setCustomName(ChatColor.AQUA + player.getName() + "'s Golem");
        golem.setCustomNameVisible(true);
    }

    private void tickEvent() {
        switch (activeEvent) {
            case METEOR_SHOWER -> {
                for (Player p : participants) {
                    Location loc = p.getLocation().add(jitter(5), 0, jitter(5));
                    loc.getWorld().strikeLightningEffect(loc); // visual/sound only, no damage
                }
            }
            case FIRE_FLOOR -> { for (Player p : participants) p.setFireTicks(60); }
            case FIREWORK_BARRAGE -> {
                for (Player p : participants) {
                    Location loc = p.getLocation().add(jitter(2), 3, jitter(2));
                    loc.getWorld().spawn(loc, Firework.class);
                }
            }
            case RANDOM_TELEPORT -> {
                if (ticks % 5 == 0) {
                    for (Player p : participants) {
                        p.teleport(p.getLocation().add(jitter(8), 0, jitter(8)));
                    }
                }
            }
            case LAVA_RISING -> {
                if (ticks % 8 == 0) arenaManager.raiseLavaStep(); // the floor really is becoming lava
            }
            case POISON_CLOUD -> {
                if (ticks % 6 == 0) {
                    for (Player p : participants) give(p, PotionEffectType.POISON, 0);
                }
            }
            case ARENA_SHRINK -> {
                if (ticks % 10 == 0) arenaManager.shrinkRing(); // safe zone closes in
            }
            case TELEPORT_SWAP -> {
                if (ticks % 7 == 0 && participants.size() >= 2) {
                    List<Player> list = new ArrayList<>(participants);
                    Collections.shuffle(list);
                    Location a = list.get(0).getLocation();
                    Location b = list.get(1).getLocation();
                    list.get(0).teleport(b);
                    list.get(1).teleport(a);
                }
            }
            case COMET_RAIN -> {
                if (ticks % 3 == 0) {
                    for (Player p : participants) {
                        Location loc = p.getLocation().add(jitter(4), 8, jitter(4));
                        FallingBlock comet = p.getWorld().spawnFallingBlock(loc, Material.MAGMA_BLOCK.createBlockData());
                        comet.setDropItem(false);
                        comet.setHurtEntities(false); // spectacle, not a damage source
                    }
                }
            }
            default -> {
                // potion-based and damage-rule events need no per-tick work
            }
        }
    }

    private double jitter(double range) {
        return (Math.random() * range * 2) - range;
    }

    private void broadcastJoinPrompt(GameEvent event) {
        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "EVENT STARTED: " + event.name()
                + ChatColor.RESET + ChatColor.GOLD + " - an arena has appeared!");

        TextComponent message = new TextComponent(ChatColor.YELLOW + "Click here to join, or type /eventjoin ");
        TextComponent link = new TextComponent(ChatColor.GREEN + "" + ChatColor.BOLD + "[CLICK TO JOIN]");
        link.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/eventjoin"));
        message.addExtra(link);

        for (Player p : Bukkit.getOnlinePlayers()) p.spigot().sendMessage(message);
    }
}
