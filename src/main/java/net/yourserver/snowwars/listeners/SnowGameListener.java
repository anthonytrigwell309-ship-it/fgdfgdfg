package net.yourserver.snowwars.listeners;

import net.yourserver.snowwars.managers.EventManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * "Snow Wars" minigame mechanics:
 *  - The floor is minecraft:snow (the thin layer block) stacked to 5 layers.
 *    Hitting it with any shovel removes ONE layer at a time instead of the
 *    whole stack, so digging out a 5-layer block takes 5 hits. Once the last
 *    layer is gone the block disappears and whoever is standing on it falls
 *    through — that's how you "get people off the snow".
 *  - Snowballs never run out, and they knock players back hard (like a
 *    Knockback II stick) instead of the weak vanilla nudge.
 *  - When the SUDDEN_DEATH event is active, any hit between two participants
 *    is a one-shot kill.
 */
public class SnowGameListener implements Listener {

    private static final double KNOCKBACK_MULTIPLIER = 2.6; // tuned to feel like Knockback II

    private final EventManager eventManager;

    public SnowGameListener(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @EventHandler
    public void onSnowDig(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.SNOW) return; // Material.SNOW = the thin layer block

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!isShovel(tool.getType())) return;

        Snow snow = (Snow) block.getBlockData();
        int layers = snow.getLayers();

        if (layers > snow.getMinimumLayers()) {
            // Peel off exactly one layer instead of letting vanilla clear them all at once
            event.setCancelled(true);
            snow.setLayers(layers - 1);
            block.setBlockData(snow);
        }
        // else: this was the last layer, let the vanilla break happen -> air -> anyone standing on it
        // falls through on the next physics tick.
    }

    private boolean isShovel(Material material) {
        return switch (material) {
            case WOODEN_SHOVEL, STONE_SHOVEL, IRON_SHOVEL, GOLDEN_SHOVEL, DIAMOND_SHOVEL, NETHERITE_SHOVEL -> true;
            default -> false;
        };
    }

    /** Give the player back a snowball the instant they throw one, so they never run dry. */
    @EventHandler
    public void onSnowballThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(snowball.getShooter() instanceof Player player)) return;

        ItemStack refill = new ItemStack(Material.SNOWBALL, 1);
        player.getInventory().addItem(refill);
    }

    /** Boost the knockback on snowball hits so it actually shoves people off the snow. */
    @EventHandler
    public void onSnowballHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(event.getHitEntity() instanceof LivingEntity target)) return;
        if (!(snowball.getShooter() instanceof Player shooter)) return;

        Vector direction = target.getLocation().toVector()
                .subtract(shooter.getLocation().toVector())
                .normalize();
        direction.setY(Math.max(direction.getY(), 0.35)); // guarantee some upward pop
        target.setVelocity(direction.multiply(KNOCKBACK_MULTIPLIER));
    }

    /** SUDDEN_DEATH event: any hit between two event participants is a one-shot kill. */
    @EventHandler
    public void onSuddenDeathHit(EntityDamageByEntityEvent event) {
        if (eventManager.getActiveEvent() != EventManager.GameEvent.SUDDEN_DEATH) return;
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!eventManager.isParticipant(victim) || !eventManager.isParticipant(attacker)) return;
        event.setDamage(9999.0);
    }
}
