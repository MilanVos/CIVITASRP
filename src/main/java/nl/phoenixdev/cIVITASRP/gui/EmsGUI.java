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
import org.bukkit.inventory.ItemStack;

public class EmsGUI implements InventoryHolder {

    private final Inventory inventory;

    private EmsGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.RED + "" + ChatColor.BOLD + "🚑 EMS Menu");
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.RED_STAINED_GLASS_PANE, "&c ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 18; i < 27; i++) inventory.setItem(i, border);
        inventory.setItem(9, border);
        inventory.setItem(17, border);

        inventory.setItem(11, MessageUtil.createItem(Material.RED_DYE,
                "&c&l❤ Genees speler",
                "&7Herstel de gezondheid van een speler",
                "&7Voedsel wordt ook aangevuld",
                "",
                "&b▶ Klik om een speler te selecteren"));

        inventory.setItem(13, MessageUtil.createItem(Material.TOTEM_OF_UNDYING,
                "&6&l💉 Revive speler",
                "&7Revive een speler met vol leven",
                "&7Geeft Regeneratie & Absorptie",
                "",
                "&b▶ Klik om een speler te selecteren"));

        inventory.setItem(15, MessageUtil.createItem(Material.ENDER_PEARL,
                "&5&l🚑 Teleport naar melding",
                "&7Teleporteer naar een actieve melding",
                "&7Claim de melding automatisch",
                "",
                "&b▶ Klik om meldingen te zien"));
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
        if (event.getCurrentItem().getType() == Material.RED_STAINED_GLASS_PANE) return;

        switch (event.getSlot()) {
            case 11 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.EMS_HEAL); }
            case 13 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.EMS_REVIVE); }
            case 15 -> { player.closeInventory(); MeldingenGUI.open(player); }
        }
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
