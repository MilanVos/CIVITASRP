package nl.phoenixdev.cIVITASRP.managers;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerManager {

    private final CIVITASRP plugin;
    private final Map<UUID, RPPlayer> cache = new HashMap<>();

    public PlayerManager(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    public RPPlayer loadPlayer(UUID uuid, String name) {
        RPPlayer player = plugin.getDatabaseManager().loadPlayer(uuid, name);
        player.setName(name);
        cache.put(uuid, player);
        return player;
    }

    public RPPlayer getPlayer(UUID uuid) {
        return cache.get(uuid);
    }

    public void unloadPlayer(UUID uuid) {
        RPPlayer player = cache.remove(uuid);
        if (player != null) {
            plugin.getDatabaseManager().savePlayer(player);
        }
    }

    public void saveAll() {
        for (RPPlayer player : cache.values()) {
            plugin.getDatabaseManager().savePlayer(player);
        }
    }

    public void setRole(UUID uuid, Role role) {
        RPPlayer player = cache.get(uuid);
        if (player != null) {
            player.setRole(role);
            plugin.getDatabaseManager().savePlayer(player);
        }
    }

    public void setStatus(UUID uuid, PlayerStatus status) {
        RPPlayer player = cache.get(uuid);
        if (player != null) {
            player.setStatus(status);
            plugin.getDatabaseManager().savePlayer(player);
        }
    }

    public void addReputation(UUID uuid, int amount) {
        RPPlayer player = cache.get(uuid);
        if (player != null) {
            player.addReputation(amount);
            plugin.getDatabaseManager().savePlayer(player);
        }
    }

    public Collection<RPPlayer> getAll() {
        return cache.values();
    }
}
