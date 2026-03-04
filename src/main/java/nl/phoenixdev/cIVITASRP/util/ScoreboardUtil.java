package nl.phoenixdev.cIVITASRP.util;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScoreboardUtil {

    private final CIVITASRP plugin;
    private final Map<UUID, Scoreboard> boards = new HashMap<>();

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

        int callCount = plugin.getCallManager().getActiveCalls().size();
        int online = Bukkit.getOnlinePlayers().size();

        String repColor = getRepColor(rpPlayer.getReputation());
        String repBar = buildRepBar(rpPlayer.getReputation());

        setLine(obj, ChatColor.DARK_AQUA + "▔▔▔▔▔▔▔▔▔▔▔▔▔▔▔", 15);
        setLine(obj, " ", 14);
        setLine(obj, ChatColor.GRAY + "Rol: " + ChatColor.WHITE + rpPlayer.getRole().getPrefix() + " " + rpPlayer.getRole().getDisplayName(), 13);
        setLine(obj, ChatColor.GRAY + "Status: " + rpPlayer.getStatus().getDisplay() + " " + rpPlayer.getStatus().getDisplayName(), 12);
        setLine(obj, ChatColor.GRAY + "Rep: " + repColor + rpPlayer.getReputation() + ChatColor.DARK_GRAY + " " + repBar, 11);
        setLine(obj, "  ", 10);
        setLine(obj, ChatColor.GRAY + "🚨 Meldingen: " + (callCount > 0 ? ChatColor.RED : ChatColor.GREEN) + callCount, 9);
        setLine(obj, ChatColor.GRAY + "🌍 Online: " + ChatColor.GREEN + online, 8);
        setLine(obj, "   ", 7);
        setLine(obj, ChatColor.DARK_AQUA + "▁▁▁▁▁▁▁▁▁▁▁▁▁▁▁", 6);

        Team noCollide = board.registerNewTeam("civitas_nocollide");
        noCollide.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        noCollide.addPlayer(player);

        player.setScoreboard(board);
        boards.put(player.getUniqueId(), board);
    }

    public void remove(Player player) {
        boards.remove(player.getUniqueId());
        player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
    }

    private void setLine(Objective obj, String text, int score) {
        obj.getScore(text).setScore(score);
    }

    private String getRepColor(int rep) {
        if (rep >= 50) return ChatColor.GREEN.toString();
        if (rep >= 0) return ChatColor.YELLOW.toString();
        if (rep >= -50) return ChatColor.GOLD.toString();
        return ChatColor.RED.toString();
    }

    private String buildRepBar(int rep) {
        int filled = (int) Math.round((rep + 100) / 20.0);
        filled = Math.max(0, Math.min(10, filled));
        return ChatColor.GREEN + "█".repeat(filled) + ChatColor.DARK_GRAY + "█".repeat(10 - filled);
    }
}
