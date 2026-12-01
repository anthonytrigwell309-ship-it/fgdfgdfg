package net.yourserver.snowwars.managers;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

/**
 * Builds a completely unbreakable bedrock arena high in the sky whenever an
 * event starts, and wipes it back to air the moment the event stops. Also
 * holds the per-event block manipulation used by a couple of events
 * (ARENA_SHRINK, LAVA_RISING).
 */
public class ArenaManager {

    private static final int BASE_Y = 220;      // high in the sky, clear of normal builds
    private static final int RADIUS = 14;        // half-width of the square floor
    private static final int WALL_HEIGHT = 6;

    private World world;
    private boolean active;
    private int shrinkRadius;      // current safe-zone radius for ARENA_SHRINK
    private int lavaStep;          // current rise height for LAVA_RISING

    /** Builds the floor, surrounding bedrock walls, and resets per-event state. */
    public void build(World world) {
        this.world = world;
        this.active = true;
        this.shrinkRadius = RADIUS;
        this.lavaStep = 0;

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                world.getBlockAt(x, BASE_Y, z).setType(Material.BEDROCK);
                // clear out anything left from a previous lava/arena run
                for (int y = BASE_Y - WALL_HEIGHT; y < BASE_Y; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
                for (int y = BASE_Y + 1; y <= BASE_Y + WALL_HEIGHT; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }
        // perimeter walls, unbreakable
        for (int y = BASE_Y; y <= BASE_Y + WALL_HEIGHT; y++) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                world.getBlockAt(x, y, -RADIUS).setType(Material.BEDROCK);
                world.getBlockAt(x, y, RADIUS).setType(Material.BEDROCK);
            }
            for (int z = -RADIUS; z <= RADIUS; z++) {
                world.getBlockAt(-RADIUS, y, z).setType(Material.BEDROCK);
                world.getBlockAt(RADIUS, y, z).setType(Material.BEDROCK);
            }
        }
    }

    /** Wipes the whole arena back to air so it truly "disappears" after the event. */
    public void clear() {
        if (!active || world == null) return;
        for (int x = -RADIUS - 1; x <= RADIUS + 1; x++) {
            for (int z = -RADIUS - 1; z <= RADIUS + 1; z++) {
                for (int y = BASE_Y - WALL_HEIGHT; y <= BASE_Y + WALL_HEIGHT + 1; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public Location getSpawnPoint() {
        return new Location(world, 0.5, BASE_Y + 1, 0.5);
    }

    /** ARENA_SHRINK: eats away the outer ring of the floor, forcing players toward the middle. */
    public boolean shrinkRing() {
        if (!active || shrinkRadius <= 2) return false;
        int r = shrinkRadius;
        for (int x = -r; x <= r; x++) {
            world.getBlockAt(x, BASE_Y, -r).setType(Material.AIR);
            world.getBlockAt(x, BASE_Y, r).setType(Material.AIR);
        }
        for (int z = -r; z <= r; z++) {
            world.getBlockAt(-r, BASE_Y, z).setType(Material.AIR);
            world.getBlockAt(r, BASE_Y, z).setType(Material.AIR);
        }
        shrinkRadius--;
        return true;
    }

    /** LAVA_RISING: fills one more layer of lava below the floor each call, inside the bedrock box. */
    public void raiseLavaStep() {
        if (!active) return;
        int maxStep = WALL_HEIGHT - 2;
        if (lavaStep >= maxStep) return;
        int y = BASE_Y - WALL_HEIGHT + lavaStep + 1;
        for (int x = -RADIUS + 1; x <= RADIUS - 1; x++) {
            for (int z = -RADIUS + 1; z <= RADIUS - 1; z++) {
                world.getBlockAt(x, y, z).setType(Material.LAVA);
            }
        }
        lavaStep++;
    }
}
