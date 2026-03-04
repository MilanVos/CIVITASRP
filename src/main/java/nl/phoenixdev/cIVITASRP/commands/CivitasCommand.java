package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.gui.CivitasGUI;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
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
            MessageUtil.sendError(player, "Je hebt geen toegang tot het gemeente menu.");
            return true;
        }

        CivitasGUI.open(player);
        return true;
    }
}
