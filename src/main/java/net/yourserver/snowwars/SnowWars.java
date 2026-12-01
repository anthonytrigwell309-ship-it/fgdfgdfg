package net.yourserver.snowwars;

import net.yourserver.snowwars.commands.*;
import net.yourserver.snowwars.listeners.PopulationListener;
import net.yourserver.snowwars.listeners.SnowGameListener;
import net.yourserver.snowwars.managers.ArenaManager;
import net.yourserver.snowwars.managers.BotManager;
import net.yourserver.snowwars.managers.ChristmasManager;
import net.yourserver.snowwars.managers.EventManager;
import net.yourserver.snowwars.managers.SnowmanManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SnowWars extends JavaPlugin {

    private SnowmanManager snowmanManager;
    private ArenaManager arenaManager;
    private EventManager eventManager;
    private ChristmasManager christmasManager;
    private BotManager botManager;

    @Override
    public void onEnable() {
        this.snowmanManager = new SnowmanManager();
        this.arenaManager = new ArenaManager();
        this.eventManager = new EventManager(this, arenaManager);
        this.christmasManager = new ChristmasManager(this);
        this.botManager = new BotManager(this);

        // Commands
        getCommand("snowman").setExecutor(new SnowmanCommand(snowmanManager));
        getCommand("kits").setExecutor(new KitsCommand());
        getCommand("mediakit").setExecutor(new MediaKitCommand());
        getCommand("gameevent").setExecutor(new GameEventCommand(eventManager));
        getCommand("eventjoin").setExecutor(new EventJoinCommand(eventManager));
        getCommand("christmas").setExecutor(new ChristmasCommand(christmasManager));
        getCommand("bots").setExecutor(new BotsCommand(botManager));
        getCommand("leaderboard").setExecutor(new LeaderboardCommand(botManager));

        // Listeners (shovel digging, infinite knockback snowballs, sudden-death damage rule,
        // leaderboard kill tracking, and the inflated server-list player count)
        getServer().getPluginManager().registerEvents(new SnowGameListener(eventManager), this);
        getServer().getPluginManager().registerEvents(new PopulationListener(botManager), this);

        christmasManager.startScheduler();

        getLogger().info("SnowWars enabled - run on a Flat world for the snow minigame.");
    }

    @Override
    public void onDisable() {
        christmasManager.stopScheduler();
        if (eventManager.getActiveEvent() != null) {
            eventManager.stopEvent(eventManager.getActiveEvent());
        }
        botManager.shutdown();
        getLogger().info("SnowWars disabled.");
    }

    public SnowmanManager getSnowmanManager() {
        return snowmanManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public ChristmasManager getChristmasManager() {
        return christmasManager;
    }

    public BotManager getBotManager() {
        return botManager;
    }
}
