package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.Fine;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class StatusCommand implements CommandExecutor {

    private final CIVITASRP plugin;

    public StatusCommand(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        RPPlayer rpPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (rpPlayer == null) {
            MessageUtil.sendError(player, "Jouw data kon niet worden gevonden.");
            return true;
        }

        List<Fine> unpaidFines = plugin.getFineManager().getUnpaidFines(player.getUniqueId());
        int totalUnpaid = unpaidFines.stream().mapToInt(Fine::getAmount).sum();

        player.sendMessage("");
        player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "══ Jouw Status ══");
        player.sendMessage(ChatColor.GRAY + "Naam: " + ChatColor.WHITE + player.getName());
        player.sendMessage(ChatColor.GRAY + "Rol: " + ChatColor.WHITE + rpPlayer.getRole().getPrefix() + " " + rpPlayer.getRole().getDisplayName());
        player.sendMessage(ChatColor.GRAY + "Status: " + rpPlayer.getStatus().getDisplay() + " " + rpPlayer.getStatus().getDisplayName());
        player.sendMessage(ChatColor.GRAY + "Reputatie: " + getRepColor(rpPlayer.getReputation()) + rpPlayer.getReputation() + ChatColor.GRAY + " / 100");

        if (!unpaidFines.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Openstaande boetes: " + unpaidFines.size() + " (€" + totalUnpaid + " totaal)");
            player.sendMessage(ChatColor.GRAY + "Gebruik " + ChatColor.YELLOW + "/status boetes " + ChatColor.GRAY + "om te betalen.");
        } else {
            player.sendMessage(ChatColor.GREEN + "Geen openstaande boetes ✅");
        }

        player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "════════════════");
        player.sendMessage("");
        return true;
    }

    private String getRepColor(int rep) {
        if (rep >= 50) return ChatColor.GREEN.toString();
        if (rep >= 0) return ChatColor.YELLOW.toString();
        if (rep >= -50) return ChatColor.GOLD.toString();
        return ChatColor.RED.toString();
    }
}
