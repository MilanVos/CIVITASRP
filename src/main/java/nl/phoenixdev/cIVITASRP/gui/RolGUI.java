package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class RolGUI implements InventoryHolder {

    private final Inventory inventory;

    private RolGUI(Player viewer) {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.AQUA + "" + ChatColor.BOLD + "🎭 Kies je rol");
        populate(viewer);
    }

    private void populate(Player viewer) {
        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rpPlayer = plugin.getPlayerManager().getPlayer(viewer.getUniqueId());
        Role current = rpPlayer != null ? rpPlayer.getRole() : Role.BURGER;

        ItemStack border = MessageUtil.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, "&b ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 18; i < 27; i++) inventory.setItem(i, border);
        inventory.setItem(9, border);
        inventory.setItem(17, border);

        inventory.setItem(10, buildRoleItem(Material.WHEAT, "&7&l🧍 Burger",
                new String[]{
                        "&7De standaard burger rol",
                        "&7Kan RP'en en meldingen sturen",
                        "&7Beschikbaar voor iedereen"
                }, current == Role.BURGER, true));

        inventory.setItem(12, buildRoleItem(Material.IRON_SWORD, "&9&l👮 Politie",
                new String[]{
                        "&9Handhaaf de wet op de server",
                        "&7Boetes geven, vastzetten",
                        "&7Meldingen claimen en teleporteren",
                        "&8Vereist: &9civitasrp.politie"
                }, current == Role.POLITIE, viewer.hasPermission("civitasrp.politie")));

        inventory.setItem(14, buildRoleItem(Material.RED_DYE, "&c&l🚑 Ambulance",
                new String[]{
                        "&cHerstel spelers op de server",
                        "&7Genees en revive andere spelers",
                        "&7Teleporteer naar noodmeldingen",
                        "&8Vereist: &ccivitasrp.ems"
                }, current == Role.AMBULANCE, viewer.hasPermission("civitasrp.ems")));

        inventory.setItem(16, buildRoleItem(Material.GOLDEN_SWORD, "&6&l🏛 Gemeente",
                new String[]{
                        "&6Beheer de stad en het RP",
                        "&7Events starten, spelers beheren",
                        "&7Config reload en aankondigingen",
                        "&8Vereist: &6civitasrp.gemeente"
                }, current == Role.GEMEENTE, viewer.hasPermission("civitasrp.gemeente")));
    }

    private ItemStack buildRoleItem(Material mat, String name, String[] desc, boolean current, boolean hasAccess) {
        String[] lore = new String[desc.length + 3];
        System.arraycopy(desc, 0, lore, 0, desc.length);
        lore[desc.length] = "";
        if (current) {
            lore[desc.length + 1] = ChatColor.GREEN + "✅ Huidige rol";
            lore[desc.length + 2] = "";
        } else if (hasAccess) {
            lore[desc.length + 1] = ChatColor.AQUA + "▶ Klik om te selecteren";
            lore[desc.length + 2] = "";
        } else {
            lore[desc.length + 1] = ChatColor.RED + "✖ Geen toegang";
            lore[desc.length + 2] = "";
        }
        return MessageUtil.createItem(mat, name, lore);
    }

    public static void open(Player player) {
        RolGUI gui = new RolGUI(player);
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.LIGHT_BLUE_STAINED_GLASS_PANE) return;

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
        plugin.getItemManager().giveRoleItems(player, targetRole);
        player.closeInventory();
        MessageUtil.send(player, ChatColor.GREEN + "✅ Je bent nu " + targetRole.getPrefix() + " "
                + ChatColor.GREEN + targetRole.getDisplayName() + "!");
        plugin.getScoreboardUtil().update(player);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
