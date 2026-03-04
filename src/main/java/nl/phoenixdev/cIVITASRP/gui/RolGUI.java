package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class RolGUI implements InventoryHolder {

    private final Inventory inventory;

    private RolGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.AQUA + "" + ChatColor.BOLD + "🎭 Kies je rol");
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }
        inventory.setItem(10, MessageUtil.createItem(Material.WHEAT,
                "&7🧍 Burger",
                "&7De standaard burger rol",
                "&7Kan RP'en en meldingen sturen"));
        inventory.setItem(12, MessageUtil.createItem(Material.IRON_SWORD,
                "&9👮 Politie",
                "&9Handhaaf de wet",
                "&7Vereist: &9civitasrp.politie",
                "&7Boetes, vastzetten en meldingen claimen"));
        inventory.setItem(14, MessageUtil.createItem(Material.RED_DYE,
                "&c🚑 Ambulance",
                "&cHerstel spelers",
                "&7Vereist: &ccivitasrp.ems",
                "&7Genees en revive spelers"));
        inventory.setItem(16, MessageUtil.createItem(Material.GOLDEN_SWORD,
                "&6🏛 Gemeente",
                "&6Beheer de stad",
                "&7Vereist: &6civitasrp.gemeente",
                "&7Events, rollen en config beheer"));
    }

    public static void open(Player player) {
        RolGUI gui = new RolGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        Role targetRole = switch (event.getSlot()) {
            case 10 -> Role.BURGER;
            case 12 -> Role.POLITIE;
            case 14 -> Role.AMBULANCE;
            case 16 -> Role.GEMEENTE;
            default -> null;
        };

        if (targetRole == null) return;

        if (targetRole != Role.BURGER && !player.hasPermission(targetRole.getPermission())) {
            MessageUtil.sendError(player, "Je hebt geen toegang tot de rol " + targetRole.getDisplayName() + "!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        plugin.getPlayerManager().setRole(player.getUniqueId(), targetRole);
        player.closeInventory();
        MessageUtil.send(player, ChatColor.GREEN + "Je bent nu " + targetRole.getPrefix() + " " + targetRole.getDisplayName() + ChatColor.GREEN + "!");
        plugin.getScoreboardUtil().update(player);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
