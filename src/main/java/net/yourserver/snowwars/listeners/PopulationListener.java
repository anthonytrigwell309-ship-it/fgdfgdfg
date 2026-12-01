package net.yourserver.snowwars.listeners;

import net.yourserver.snowwars.managers.BotManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.server.ServerListPingEvent;

/**
 * Two jobs:
 *  1. When a real player gets a kill, add it to the shared bot/player leaderboard.
 *  2. When the server gets pinged from the multiplayer server list, report the
 *     real online count PLUS the bot count, so a near-empty server doesn't show
 *     "1/300" - and because real players are added on top of the bot baseline,
 *     the number naturally climbs as more people actually join.
 */
public class PopulationListener implements Listener {

    private final BotManager botManager;

    public PopulationListener(BotManager botManager) {
        this.botManager = botManager;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            botManager.recordPlayerKill(killer);
        }
    }

    @SuppressWarnings("deprecation") // setNumPlayers is deprecated-for-removal but still functional on Paper/Spigot
    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        int realPlayers = Bukkit.getOnlinePlayers().size();
        int displayedCount = realPlayers + botManager.botCount();
        event.setNumPlayers(Math.min(displayedCount, event.getMaxPlayers()));
    }
}
