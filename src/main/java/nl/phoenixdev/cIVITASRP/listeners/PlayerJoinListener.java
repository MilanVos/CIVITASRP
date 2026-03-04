package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final CIVITASRP plugin;

    public PlayerJoinListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        plugin.getPlayerManager().loadPlayer(player.getUniqueId(), player.getName());

        Bukkit.getScheduler().runTask(plugin, () -> {
            plugin.getScoreboardUtil().setup(player);
            plugin.getItemManager().giveUniversalItems(player);
            var rp = plugin.getPlayerManager().getPlayer(player.getUniqueId());
            if (rp != null) plugin.getItemManager().giveRoleItems(player, rp.getRole());
            MessageUtil.send(player, ChatColor.AQUA + "Welkom op CIVITAS RP! Typ " + ChatColor.YELLOW + "/help " + ChatColor.AQUA + "voor commando's.");
            MessageUtil.send(player, ChatColor.GRAY + "Kies je rol met " + ChatColor.YELLOW + "/rol");
        });
    }
}
