package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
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
        event.setCancelled(true);
        Player player = event.getPlayer();
        String message = event.getMessage();

        if (plugin.getPhoneCallMode().contains(player.getUniqueId())) {
            plugin.getPhoneCallMode().remove(player.getUniqueId());

            if (message.equalsIgnoreCase("cancel")) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtil.send(player, ChatColor.GRAY + "Noodoproep geannuleerd."));
                return;
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                var call = plugin.getCallManager().createCall(
                        player.getUniqueId(), player.getName(), message, player.getLocation());
                if (call == null) {
                    MessageUtil.sendError(player, "Er ging iets mis bij het versturen van je melding.");
                    return;
                }
                MessageUtil.send(player, ChatColor.GREEN + "✅ Noodoproep #" + call.getId() + " verstuurd via telefoon!");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);

                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (online.getUniqueId().equals(player.getUniqueId())) continue;
                    RPPlayer rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
                    if (rpOnline == null) continue;
                    if (rpOnline.getRole() == Role.POLITIE || rpOnline.getRole() == Role.AMBULANCE || rpOnline.getRole() == Role.GEMEENTE) {
                        MessageUtil.send(online, ChatColor.RED + "📞 NOODOPROEP #" + call.getId() + " | " + player.getName() + ": " + message);
                        MessageUtil.sendActionBar(online, "&c📞 Noodoproep van " + player.getName() + "! Gebruik /politie of /ems");
                        online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
                    }
                }
            });
            return;
        }

        if (plugin.getBroadcastMode().contains(player.getUniqueId())) {
            plugin.getBroadcastMode().remove(player.getUniqueId());

            if (message.equalsIgnoreCase("cancel")) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtil.send(player, ChatColor.GRAY + "Omroepbericht geannuleerd."));
                return;
            }

            String broadcast = ChatColor.DARK_GRAY + "[" + ChatColor.BLUE + "📢 POLITIE OMROEP" + ChatColor.DARK_GRAY + "] "
                    + ChatColor.WHITE + message;

            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.broadcastMessage(broadcast);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 1.2f);
                }
            });
            return;
        }

        if (plugin.getAnnounceMode().contains(player.getUniqueId())) {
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
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            RPPlayer rpPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());

            String roleTag = buildRoleTag(rpPlayer);
            String nameColor = getNameColor(rpPlayer);
            String statusTag = buildStatusTag(rpPlayer);
            String downTag = plugin.getDownedPlayers().contains(player.getUniqueId())
                    ? ChatColor.RED + "[DOWN] " : "";

            String formatted = roleTag
                    + " " + statusTag + nameColor + player.getName()
                    + ChatColor.DARK_GRAY + " » "
                    + downTag + ChatColor.WHITE + message;

            for (Player recipient : Bukkit.getOnlinePlayers()) {
                recipient.sendMessage(formatted);
            }
        });
    }

    private String buildRoleTag(RPPlayer rp) {
        if (rp == null) {
            return ChatColor.DARK_GRAY + "[" + ChatColor.GRAY + "🧍 Burger" + ChatColor.DARK_GRAY + "]";
        }
        Role role = rp.getRole();
        String color = getRoleColor(role);
        return ChatColor.DARK_GRAY + "[" + color + role.getPrefix() + " " + role.getDisplayName() + ChatColor.DARK_GRAY + "]";
    }

    private String buildStatusTag(RPPlayer rp) {
        if (rp == null || rp.getStatus() == PlayerStatus.NORMAAL) return "";
        return rp.getStatus().getDisplay() + " ";
    }

    private String getNameColor(RPPlayer rp) {
        if (rp == null) return ChatColor.GRAY.toString();
        if (rp.getStatus() == PlayerStatus.GEZOCHT) return ChatColor.RED.toString();
        return getRoleColor(rp.getRole());
    }

    private String getRoleColor(Role role) {
        return switch (role) {
            case POLITIE   -> ChatColor.BLUE.toString();
            case AMBULANCE -> ChatColor.RED.toString();
            case GEMEENTE  -> ChatColor.GOLD.toString();
            default        -> ChatColor.GRAY.toString();
        };
    }
}
