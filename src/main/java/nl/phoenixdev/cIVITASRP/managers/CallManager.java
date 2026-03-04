package nl.phoenixdev.cIVITASRP.managers;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.Call;
import org.bukkit.Location;

import java.util.List;
import java.util.UUID;

public class CallManager {

    private final CIVITASRP plugin;

    public CallManager(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    public Call createCall(UUID playerUuid, String playerName, String message, Location location) {
        String world = location.getWorld() != null ? location.getWorld().getName() : "world";
        return plugin.getDatabaseManager().createCall(
                playerUuid, playerName, message,
                world, location.getX(), location.getY(), location.getZ()
        );
    }

    public void claimCall(int callId, UUID claimedBy) {
        plugin.getDatabaseManager().claimCall(callId, claimedBy);
        plugin.getPlayerManager().addReputation(claimedBy, 3);
    }

    public void closeCall(int callId) {
        plugin.getDatabaseManager().closeCall(callId);
    }

    public List<Call> getActiveCalls() {
        return plugin.getDatabaseManager().getActiveCalls();
    }
}
