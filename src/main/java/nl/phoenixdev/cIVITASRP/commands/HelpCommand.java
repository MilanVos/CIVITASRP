package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HelpCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        player.sendMessage("");
        player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "══ CIVITAS RP Help ══");
        player.sendMessage(ChatColor.GRAY + "/rol " + ChatColor.WHITE + "- Kies je rol");
        player.sendMessage(ChatColor.GRAY + "/status " + ChatColor.WHITE + "- Bekijk je status & info");
        player.sendMessage(ChatColor.GRAY + "/nood <bericht> " + ChatColor.WHITE + "- Stuur een noodmelding");

        if (player.hasPermission("civitasrp.politie")) {
            player.sendMessage(ChatColor.BLUE + "/politie " + ChatColor.WHITE + "- Open het politie menu");
        }
        if (player.hasPermission("civitasrp.ems")) {
            player.sendMessage(ChatColor.RED + "/ems " + ChatColor.WHITE + "- Open het EMS menu");
        }
        if (player.hasPermission("civitasrp.admin") || player.hasPermission("civitasrp.gemeente")) {
            player.sendMessage(ChatColor.GOLD + "/civitas " + ChatColor.WHITE + "- Open het gemeente/admin menu");
        }

        player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "═══════════════════");
        player.sendMessage("");
        return true;
    }
}
