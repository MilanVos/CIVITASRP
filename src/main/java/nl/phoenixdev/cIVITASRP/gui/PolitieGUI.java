package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class PolitieGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Player viewer;

    private PolitieGUI(Player viewer) {
        this.viewer = viewer;
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "⚔ Politie Menu");
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }
        inventory.setItem(10, MessageUtil.createItem(Material.COMPASS,
                "&9🚨 Meldingen",
                "&7Bekijk actieve noodmeldingen",
                "&7Klik om te openen"));
        inventory.setItem(12, MessageUtil.createItem(Material.GOLD_INGOT,
                "&6💸 Boete geven",
                "&7Geef een speler een boete",
                "&7Klik om te openen"));
        inventory.setItem(13, MessageUtil.createItem(Material.PLAYER_HEAD,
                "&e🧍 Speler controleren",
                "&7Bekijk info van een speler",
                "&7Klik om te openen"));
        inventory.setItem(14, MessageUtil.createItem(Material.CHAIN,
                "&c⛓ Vastzetten",
                "&7Zet een speler vast of vrij",
                "&7Klik om te openen"));
        inventory.setItem(16, MessageUtil.createItem(Material.WRITABLE_BOOK,
                "&f📢 Omroepbericht",
                "&7Stuur een bericht naar alle spelers",
                "&7Klik en typ in chat"));
    }

    public static void open(Player player) {
        PolitieGUI gui = new PolitieGUI(player);
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        CIVITASRP plugin = CIVITASRP.getInstance();
        int slot = event.getSlot();

        switch (slot) {
            case 10 -> {
                player.closeInventory();
                MeldingenGUI.open(player);
            }
            case 12 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.FINE_PLAYER);
            }
            case 13 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.CHECK_PLAYER);
            }
            case 14 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.FREEZE_PLAYER);
            }
            case 16 -> {
                player.closeInventory();
                plugin.getBroadcastMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.YELLOW + "Typ je omroepbericht in de chat. Typ &ccancel&e om te annuleren.");
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
