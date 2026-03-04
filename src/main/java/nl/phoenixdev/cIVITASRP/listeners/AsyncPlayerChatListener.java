package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class AsyncPlayerChatListener implements Listener {

    private final CIVITASRP plugin;

    public AsyncPlayerChatListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();

        if (plugin.getBroadcastMode().contains(player.getUniqueId())) {
            event.setCancelled(true);
            plugin.getBroadcastMode().remove(player.getUniqueId());

            if (message.equalsIgnoreCase("cancel")) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtil.send(player, ChatColor.GRAY + "Omroepbericht geannuleerd."));
                return;
            }

            String broadcast = ChatColor.DARK_GRAY + "[" + ChatColor.BLUE + "POLITIE" + ChatColor.DARK_GRAY + "] "
                    + ChatColor.YELLOW + "📢 " + ChatColor.WHITE + message;

            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.broadcastMessage(broadcast);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 1.2f);
                }
            });
            return;
        }

        if (plugin.getAnnounceMode().contains(player.getUniqueId())) {
            event.setCancelled(true);
            plugin.getAnnounceMode().remove(player.getUniqueId());

            if (message.equalsIgnoreCase("cancel")) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtil.send(player, ChatColor.GRAY + "Aankondiging geannuleerd."));
                return;
            }

            String announce = ChatColor.DARK_GRAY + "[" + ChatColor.GOLD + "🎉 EVENT" + ChatColor.DARK_GRAY + "] "
                    + ChatColor.YELLOW + message;

            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.broadcastMessage(announce);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.playSound(online.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                    MessageUtil.sendActionBar(online, "&6🎉 Nieuw event: " + message);
                }
            });
        }
    }
}
