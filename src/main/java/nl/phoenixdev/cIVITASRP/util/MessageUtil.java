package nl.phoenixdev.cIVITASRP.util;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class MessageUtil {

    public static final String PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.AQUA + "CIVITAS" + ChatColor.DARK_GRAY + "] " + ChatColor.RESET;
    public static final String ERROR_PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.RED + "CIVITAS" + ChatColor.DARK_GRAY + "] " + ChatColor.RESET;
    public static final String POLICE_PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.BLUE + "POLITIE" + ChatColor.DARK_GRAY + "] " + ChatColor.RESET;
    public static final String EMS_PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.RED + "EMS" + ChatColor.DARK_GRAY + "] " + ChatColor.RESET;

    public static void send(Player player, String message) {
        player.sendMessage(PREFIX + message);
    }

    public static void sendError(Player player, String message) {
        player.sendMessage(ERROR_PREFIX + ChatColor.RED + message);
    }

    public static void sendPolice(Player player, String message) {
        player.sendMessage(POLICE_PREFIX + ChatColor.BLUE + message);
    }

    public static void sendEms(Player player, String message) {
        player.sendMessage(EMS_PREFIX + ChatColor.RED + message);
    }

    public static void broadcast(String message) {
        Bukkit.broadcastMessage(PREFIX + message);
    }

    public static void sendActionBar(Player player, String message) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.translateAlternateColorCodes('&', message)));
    }

    public static ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            if (lore.length > 0) {
                List<String> loreList = Arrays.stream(lore)
                        .map(l -> ChatColor.translateAlternateColorCodes('&', l))
                        .toList();
                meta.setLore(loreList);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createFiller() {
        return createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    public static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
