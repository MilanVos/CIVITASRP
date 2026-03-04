package nl.phoenixdev.cIVITASRP.util;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

public class ScoreboardUtil {

    private final CIVITASRP plugin;

    public ScoreboardUtil(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    public void setup(Player player) {
        update(player);
    }

    public void update(Player player) {
        RPPlayer rpPlayer = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (rpPlayer == null) return;

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        Scoreboard board = manager.getNewScoreboard();

        Objective obj = board.registerNewObjective("civitas", Criteria.DUMMY,
                ChatColor.AQUA + "" + ChatColor.BOLD + "CIVITAS RP");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        int score = 15;
        setLine(obj, ChatColor.DARK_GRAY + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬", score--);
        setLine(obj, " ", score--);
        setLine(obj, ChatColor.GRAY + "Rol: " + ChatColor.WHITE + rpPlayer.getRole().getPrefix() + " " + rpPlayer.getRole().getDisplayName(), score--);
        setLine(obj, ChatColor.GRAY + "Status: " + rpPlayer.getStatus().getDisplay() + " " + rpPlayer.getStatus().getDisplayName(), score--);
        setLine(obj, ChatColor.GRAY + "Reputatie: " + getRepColor(rpPlayer.getReputation()) + rpPlayer.getReputation(), score--);
        setLine(obj, "  ", score--);
        setLine(obj, ChatColor.GRAY + "Meldingen: " + ChatColor.RED + plugin.getCallManager().getActiveCalls().size(), score--);
        setLine(obj, ChatColor.GRAY + "Online: " + ChatColor.GREEN + Bukkit.getOnlinePlayers().size(), score--);
        setLine(obj, "   ", score--);
        setLine(obj, ChatColor.DARK_GRAY + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬", score--);

        player.setScoreboard(board);
    }

    public void remove(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        player.setScoreboard(manager.getNewScoreboard());
    }

    private void setLine(Objective obj, String text, int score) {
        Score s = obj.getScore(text);
        s.setScore(score);
    }

    private String getRepColor(int rep) {
        if (rep >= 50) return ChatColor.GREEN.toString();
        if (rep >= 0) return ChatColor.YELLOW.toString();
        if (rep >= -50) return ChatColor.GOLD.toString();
        return ChatColor.RED.toString();
    }
}
