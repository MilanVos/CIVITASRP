package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.gui.CivitasGUI;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CivitasCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (!player.hasPermission("civitasrp.admin") && !player.hasPermission("civitasrp.gemeente")) {
            player.sendMessage("");
            player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "        CIVITAS RP");
            player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            player.sendMessage(ChatColor.GRAY + "  Ontwikkeld door: " + ChatColor.AQUA + "" + ChatColor.BOLD + "PhoenixDev");
            player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            player.sendMessage("");
            return true;
        }

        if (!player.hasPermission("civitasrp.admin")) {
            RPPlayer rpPlayer = CIVITASRP.getInstance().getPlayerManager().getPlayer(player.getUniqueId());
            if (rpPlayer == null || rpPlayer.getRole() != Role.GEMEENTE) {
                MessageUtil.sendError(player, "Je moet de rol Gemeente hebben om dit te gebruiken. Gebruik /rol om je rol te kiezen.");
                return true;
            }
        }

        CivitasGUI.open(player);
        return true;
    }
}
