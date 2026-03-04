package nl.phoenixdev.cIVITASRP.managers;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.gui.BoeteGUI;
import nl.phoenixdev.cIVITASRP.models.Fine;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class FineManager {

    private final CIVITASRP plugin;

    public FineManager(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    public Fine issueFine(UUID playerUuid, UUID issuedBy, int amount, String reason) {
        Fine fine = plugin.getDatabaseManager().createFine(playerUuid, issuedBy, amount, reason);
        if (fine != null) {
            Player target = Bukkit.getPlayer(playerUuid);
            if (target != null && target.isOnline()) {
                BoeteGUI.open(target, fine);
            }
        }
        return fine;
    }

    public void payFine(int fineId, UUID playerUuid) {
        plugin.getDatabaseManager().payFine(fineId);
        plugin.getPlayerManager().addReputation(playerUuid, 5);
    }

    public void refuseFine(UUID playerUuid) {
        plugin.getPlayerManager().setStatus(playerUuid, PlayerStatus.GEZOCHT);
        plugin.getPlayerManager().addReputation(playerUuid, -10);
    }

    public List<Fine> getUnpaidFines(UUID playerUuid) {
        return plugin.getDatabaseManager().getUnpaidFines(playerUuid);
    }

    public List<Fine> getAllFines(UUID playerUuid) {
        return plugin.getDatabaseManager().getAllFines(playerUuid);
    }

    public void clearFines(UUID playerUuid) {
        plugin.getDatabaseManager().clearFines(playerUuid);
        plugin.getPlayerManager().setStatus(playerUuid, PlayerStatus.NORMAAL);
    }
}
