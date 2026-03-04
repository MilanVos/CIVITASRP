package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {

    private final CIVITASRP plugin;

    public PlayerMoveListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMove(PlayerMoveEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        boolean posChanged = event.getFrom().getBlockX() != event.getTo().getBlockX()
                || event.getFrom().getBlockY() != event.getTo().getBlockY()
                || event.getFrom().getBlockZ() != event.getTo().getBlockZ();

        if (!posChanged) return;

        if (plugin.getFrozenPlayers().contains(uuid)) {
            event.setTo(event.getFrom());
            MessageUtil.sendActionBar(player, "&c⛓ Je bent vastgezet door de politie!");
            return;
        }

        if (plugin.getDownedPlayers().contains(uuid)) {
            event.setTo(event.getFrom());
        }
    }
}
