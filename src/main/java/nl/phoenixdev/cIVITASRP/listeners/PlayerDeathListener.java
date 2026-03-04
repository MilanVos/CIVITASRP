package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerDeathListener implements Listener {

    private final CIVITASRP plugin;

    public PlayerDeathListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        event.setDeathMessage(null);
        event.getDrops().clear();
        event.setDroppedExp(0);

        plugin.getDownedPlayers().add(player.getUniqueId());
        plugin.getDeathLocations().put(player.getUniqueId(), player.getLocation().clone());

        for (Player online : Bukkit.getOnlinePlayers()) {
            RPPlayer rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
            if (rpOnline == null) continue;
            if (rpOnline.getRole() == Role.AMBULANCE || rpOnline.getRole() == Role.POLITIE || rpOnline.getRole() == Role.GEMEENTE) {
                MessageUtil.send(online, ChatColor.RED + "🚑 " + player.getName() + " is neergevallen en heeft EMS nodig!");
                MessageUtil.sendActionBar(online, "&c🚑 " + player.getName() + " heeft EMS nodig! Gebruik /ems");
                online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
            }
        }

        MessageUtil.send(player, ChatColor.RED + "⚰ Je bent neergevallen! Wacht op EMS om je te reanimeren.");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getDownedPlayers().contains(player.getUniqueId())) return;

        Location deathLoc = plugin.getDeathLocations().get(player.getUniqueId());

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (deathLoc != null) {
                player.teleport(deathLoc);
            }
            player.setGameMode(GameMode.SPECTATOR);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 0.5f, 0.5f);
            MessageUtil.sendActionBar(player, "&c⚰ DOWN &8| &7Wacht op EMS om je te reanimeren...");
        });
    }
}
