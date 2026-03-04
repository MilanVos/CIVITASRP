package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.gui.PolitieGUI;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PolitieCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (!player.hasPermission("civitasrp.politie")) {
            MessageUtil.sendError(player, "Je hebt geen toegang tot het politie menu.");
            return true;
        }

        PolitieGUI.open(player);
        return true;
    }
}
