package nl.phoenixdev.cIVITASRP;

import nl.phoenixdev.cIVITASRP.commands.*;
import nl.phoenixdev.cIVITASRP.database.DatabaseManager;
import nl.phoenixdev.cIVITASRP.listeners.*;
import nl.phoenixdev.cIVITASRP.managers.CallManager;
import nl.phoenixdev.cIVITASRP.managers.FineManager;
import nl.phoenixdev.cIVITASRP.managers.PlayerManager;
import nl.phoenixdev.cIVITASRP.util.ItemManager;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import nl.phoenixdev.cIVITASRP.util.ScoreboardUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CIVITASRP extends JavaPlugin {

    private static CIVITASRP instance;

    private DatabaseManager databaseManager;
    private PlayerManager playerManager;
    private FineManager fineManager;
    private CallManager callManager;
    private ScoreboardUtil scoreboardUtil;
    private ItemManager itemManager;

    private final Set<UUID> frozenPlayers = new HashSet<>();
    private final Set<UUID> broadcastMode = new HashSet<>();
    private final Set<UUID> announceMode = new HashSet<>();
    private final Set<UUID> downedPlayers = new HashSet<>();
    private final Map<UUID, Location> deathLocations = new HashMap<>();
    private final Set<UUID> phoneCallMode = new HashSet<>();

    @Override
    public void onEnable() {
        instance = this;

        databaseManager = new DatabaseManager(this);
        databaseManager.init();

        playerManager = new PlayerManager(this);
        fineManager = new FineManager(this);
        callManager = new CallManager(this);
        scoreboardUtil = new ScoreboardUtil(this);
        itemManager = new ItemManager(this);

        registerCommands();
        registerListeners();
        startTasks();

        getLogger().info("CIVITAS RP is geactiveerd!");
    }

    @Override
    public void onDisable() {
        if (playerManager != null) {
            playerManager.saveAll();
        }
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("CIVITAS RP is uitgeschakeld!");
    }

    private void registerCommands() {
        getCommand("help").setExecutor(new HelpCommand());
        getCommand("rol").setExecutor(new RolCommand());
        getCommand("nood").setExecutor(new NoodCommand(this));
        getCommand("status").setExecutor(new StatusCommand(this));
        getCommand("politie").setExecutor(new PolitieCommand());
        getCommand("ems").setExecutor(new EmsCommand());
        getCommand("civitas").setExecutor(new CivitasCommand());
        getCommand("gemeente").setExecutor(new GemeenteCommand());
    }

    private void registerListeners() {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PlayerJoinListener(this), this);
        pm.registerEvents(new PlayerQuitListener(this), this);
        pm.registerEvents(new PlayerDeathListener(this), this);
        pm.registerEvents(new ItemListener(this), this);
        pm.registerEvents(new InventoryClickListener(), this);
        pm.registerEvents(new PlayerMoveListener(this), this);
        pm.registerEvents(new AsyncPlayerChatListener(this), this);
    }

    private void startTasks() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                scoreboardUtil.update(player);
            }
        }, 20L, 40L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (UUID uuid : downedPlayers) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    MessageUtil.sendActionBar(player, "&c⚰ DOWN &8| &7Wacht op EMS om je te reanimeren...");
                }
            }
        }, 20L, 40L);
    }

    public static CIVITASRP getInstance() { return instance; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public PlayerManager getPlayerManager() { return playerManager; }
    public FineManager getFineManager() { return fineManager; }
    public CallManager getCallManager() { return callManager; }
    public ScoreboardUtil getScoreboardUtil() { return scoreboardUtil; }
    public Set<UUID> getFrozenPlayers() { return frozenPlayers; }
    public Set<UUID> getBroadcastMode() { return broadcastMode; }
    public Set<UUID> getAnnounceMode() { return announceMode; }
    public Set<UUID> getDownedPlayers() { return downedPlayers; }
    public Map<UUID, Location> getDeathLocations() { return deathLocations; }
    public Set<UUID> getPhoneCallMode() { return phoneCallMode; }
    public ItemManager getItemManager() { return itemManager; }
}
