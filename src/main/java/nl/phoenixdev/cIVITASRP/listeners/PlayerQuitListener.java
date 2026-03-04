package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final CIVITASRP plugin;

    public PlayerQuitListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        plugin.getFrozenPlayers().remove(player.getUniqueId());
        plugin.getBroadcastMode().remove(player.getUniqueId());
        plugin.getAnnounceMode().remove(player.getUniqueId());
        plugin.getDownedPlayers().remove(player.getUniqueId());
        plugin.getDeathLocations().remove(player.getUniqueId());
        plugin.getPlayerManager().unloadPlayer(player.getUniqueId());
    }
}
