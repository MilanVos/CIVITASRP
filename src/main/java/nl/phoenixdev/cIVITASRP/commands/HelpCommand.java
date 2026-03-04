package nl.phoenixdev.cIVITASRP.commands;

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

        boolean hasAnyPerm = player.hasPermission("civitasrp.politie")
                || player.hasPermission("civitasrp.ems")
                || player.hasPermission("civitasrp.gemeente")
                || player.hasPermission("civitasrp.admin");

        player.sendMessage("");
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "        CIVITAS RP");
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        if (!hasAnyPerm) {
            player.sendMessage(ChatColor.GRAY + "  Ontwikkeld door: " + ChatColor.AQUA + "" + ChatColor.BOLD + "PhoenixDev");
            player.sendMessage(ChatColor.DARK_GRAY + "  ─────────────────────────");
        }

        player.sendMessage(ChatColor.YELLOW + "  Beschikbare commando's:");
        player.sendMessage(ChatColor.DARK_GRAY + "  ─────────────────────────");
        player.sendMessage(ChatColor.GRAY + "  /rol " + ChatColor.WHITE + "» Kies je rol");
        player.sendMessage(ChatColor.GRAY + "  /status " + ChatColor.WHITE + "» Bekijk je status & info");
        player.sendMessage(ChatColor.GRAY + "  /nood <bericht> " + ChatColor.WHITE + "» Stuur een noodmelding");

        if (player.hasPermission("civitasrp.politie")) {
            player.sendMessage(ChatColor.BLUE + "  /politie " + ChatColor.WHITE + "» Open het politie menu");
        }
        if (player.hasPermission("civitasrp.ems")) {
            player.sendMessage(ChatColor.RED + "  /ems " + ChatColor.WHITE + "» Open het EMS menu");
        }
        if (player.hasPermission("civitasrp.gemeente")) {
            player.sendMessage(ChatColor.GOLD + "  /gemeente " + ChatColor.WHITE + "» Open het gemeente menu");
        }
        if (player.hasPermission("civitasrp.admin")) {
            player.sendMessage(ChatColor.DARK_RED + "  /civitas " + ChatColor.WHITE + "» Open het admin menu");
        }

        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.DARK_GRAY + "  Gemaakt door " + ChatColor.AQUA + "PhoenixDev");
        player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("");
        return true;
    }
}
