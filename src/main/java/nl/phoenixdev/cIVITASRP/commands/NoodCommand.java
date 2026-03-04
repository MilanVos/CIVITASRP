package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.Call;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class NoodCommand implements CommandExecutor {

    private final CIVITASRP plugin;

    public NoodCommand(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.sendError(player, "Gebruik: /nood <bericht>");
            return true;
        }

        String message = String.join(" ", args);
        Call call = plugin.getCallManager().createCall(
                player.getUniqueId(), player.getName(), message, player.getLocation());

        if (call == null) {
            MessageUtil.sendError(player, "Er ging iets mis bij het versturen van je melding.");
            return true;
        }

        MessageUtil.send(player, ChatColor.GREEN + "✅ Melding #" + call.getId() + " verstuurd!");
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getUniqueId().equals(player.getUniqueId())) continue;
            RPPlayer rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
            if (rpOnline == null) continue;
            if (rpOnline.getRole() == Role.POLITIE || rpOnline.getRole() == Role.AMBULANCE || rpOnline.getRole() == Role.GEMEENTE) {
                MessageUtil.send(online, ChatColor.RED + "🚨 MELDING #" + call.getId() + " | " + player.getName() + ": " + message);
                MessageUtil.sendActionBar(online, "&c🚨 Nieuwe melding van " + player.getName() + "! Gebruik /politie of /ems");
                online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
            }
        }

        return true;
    }
}
