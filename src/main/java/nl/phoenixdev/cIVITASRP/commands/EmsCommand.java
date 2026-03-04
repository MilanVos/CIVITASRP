package nl.phoenixdev.cIVITASRP.commands;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.gui.EmsGUI;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EmsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }

        if (!player.hasPermission("civitasrp.ems")) {
            MessageUtil.sendError(player, "Je hebt geen toegang tot het EMS menu.");
            return true;
        }

        RPPlayer rpPlayer = CIVITASRP.getInstance().getPlayerManager().getPlayer(player.getUniqueId());
        if (rpPlayer == null || rpPlayer.getRole() != Role.AMBULANCE) {
            MessageUtil.sendError(player, "Je moet de rol Ambulance hebben om dit te gebruiken. Gebruik /rol om je rol te kiezen.");
            return true;
        }

        EmsGUI.open(player);
        return true;
    }
}
