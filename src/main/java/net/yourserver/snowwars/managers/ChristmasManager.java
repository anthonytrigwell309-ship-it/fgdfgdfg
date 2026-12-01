package net.yourserver.snowwars.managers;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A block-built countdown kiosk: counts down to Christmas, then to New Year,
 * then disappears completely until it automatically rebuilds itself the
 * following December - all on its own, no command needed after the first
 * /christmas add.
 */
public class ChristmasManager {

    private final JavaPlugin plugin;
    private Location kioskLocation;      // remembered even while "disappeared", so it can rebuild
    private ArmorStand displayStand;
    private BukkitTask task;
    private boolean built;

    public ChristmasManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Places the quartz kiosk + floating countdown text at the given spot and remembers the spot. */
    public void build(Location base) {
        kioskLocation = base.getBlock().getLocation();
        placeBlocks(kioskLocation);
        spawnOrMoveStand(kioskLocation);
        built = true;
        refreshText();
    }

    /** Removes the kiosk blocks and the floating text, but keeps the saved location for next year. */
    public void remove() {
        if (displayStand != null) {
            displayStand.remove();
            displayStand = null;
        }
        if (kioskLocation != null) {
            clearBlocks(kioskLocation);
        }
        built = false;
    }

    public void startScheduler() {
        task = new BukkitRunnable() {
            @Override
            public void run() {
                checkDate();
            }
        }.runTaskTimer(plugin, 20L, 20L * 60L * 30L); // check immediately, then every 30 minutes
    }

    public void stopScheduler() {
        if (task != null) task.cancel();
    }

    private void checkDate() {
        if (kioskLocation == null) return; // nobody has run /christmas add yet

        LocalDate today = LocalDate.now();
        boolean shouldBeVisible = today.getMonthValue() == 12
                || (today.getMonthValue() == 1 && today.getDayOfMonth() == 1);

        if (shouldBeVisible && !built) {
            build(kioskLocation); // reappear automatically each December
        } else if (!shouldBeVisible && built) {
            remove(); // Jan 2nd onward: disappear until next December
        } else if (built) {
            refreshText(); // same day range, just update the number
        }
    }

    private void refreshText() {
        if (displayStand == null) return;
        LocalDate today = LocalDate.now();
        LocalDate christmas = LocalDate.of(today.getYear(), 12, 25);
        LocalDate newYear = LocalDate.of(today.getYear() + (today.getMonthValue() == 12 ? 1 : 0), 1, 1);

        String text;
        if (today.isBefore(christmas)) {
            long days = ChronoUnit.DAYS.between(today, christmas);
            text = ChatColor.GREEN + "" + ChatColor.BOLD + days + " day" + (days == 1 ? "" : "s")
                    + " until Christmas! \uD83C\uDF84";
        } else if (today.isEqual(christmas)) {
            text = ChatColor.RED + "" + ChatColor.BOLD + "\uD83C\uDF84 Merry Christmas! \uD83C\uDF84";
        } else if (today.isBefore(newYear)) {
            long days = ChronoUnit.DAYS.between(today, newYear);
            text = ChatColor.AQUA + "" + ChatColor.BOLD + days + " day" + (days == 1 ? "" : "s")
                    + " until New Year! \uD83C\uDF86";
        } else {
            text = ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "\uD83C\uDF89 Happy New Year! \uD83C\uDF89";
        }
        displayStand.setCustomName(text);
    }

    /** A little quartz-and-lantern pillar: the "built from Minecraft blocks" part. */
    private void placeBlocks(Location base) {
        base.getBlock().setType(Material.QUARTZ_BLOCK);
        base.clone().add(0, 1, 0).getBlock().setType(Material.QUARTZ_PILLAR);
        base.clone().add(0, 2, 0).getBlock().setType(Material.QUARTZ_PILLAR);
        base.clone().add(0, 3, 0).getBlock().setType(Material.SEA_LANTERN); // glowing star/topper
    }

    private void clearBlocks(Location base) {
        base.getBlock().setType(Material.AIR);
        base.clone().add(0, 1, 0).getBlock().setType(Material.AIR);
        base.clone().add(0, 2, 0).getBlock().setType(Material.AIR);
        base.clone().add(0, 3, 0).getBlock().setType(Material.AIR);
    }

    private void spawnOrMoveStand(Location base) {
        Location nameLoc = base.clone().add(0.5, 4.2, 0.5);
        if (displayStand != null && !displayStand.isDead()) {
            displayStand.teleport(nameLoc);
            return;
        }
        displayStand = base.getWorld().spawn(nameLoc, ArmorStand.class, stand -> {
            stand.setMarker(true);
            stand.setInvisible(true);
            stand.setGravity(false);
            stand.setCustomNameVisible(true);
            stand.setInvulnerable(true);
        });
    }
}
