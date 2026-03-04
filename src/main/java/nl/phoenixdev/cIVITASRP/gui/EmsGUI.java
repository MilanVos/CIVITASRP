package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class EmsGUI implements InventoryHolder {

    private final Inventory inventory;

    private EmsGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.RED + "" + ChatColor.BOLD + "🚑 EMS Menu");
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }
        inventory.setItem(10, MessageUtil.createItem(Material.RED_DYE,
                "&c❤ Genees speler",
                "&7Herstel de gezondheid van een speler",
                "&7Klik om een speler te selecteren"));
        inventory.setItem(13, MessageUtil.createItem(Material.TOTEM_OF_UNDYING,
                "&6💉 Revive speler",
                "&7Revive een speler (vol leven + effecten)",
                "&7Klik om een speler te selecteren"));
        inventory.setItem(16, MessageUtil.createItem(Material.ENDER_PEARL,
                "&5🚑 Teleport naar melding",
                "&7Teleporteer naar een actieve melding",
                "&7Klik om te openen"));
    }

    public static void open(Player player) {
        EmsGUI gui = new EmsGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        switch (event.getSlot()) {
            case 10 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.EMS_HEAL);
            }
            case 13 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.EMS_REVIVE);
            }
            case 16 -> {
                player.closeInventory();
                MeldingenGUI.open(player);
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
