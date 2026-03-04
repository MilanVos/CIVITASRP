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
import org.bukkit.inventory.ItemStack;

public class PolitieGUI implements InventoryHolder {

    private final Inventory inventory;

    private PolitieGUI() {
        this.inventory = Bukkit.createInventory(this, 45,
                ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "⚔ Politie Menu");
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.BLUE_STAINED_GLASS_PANE, "&9 ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 36; i < 45; i++) inventory.setItem(i, border);
        for (int r = 1; r <= 3; r++) {
            inventory.setItem(r * 9, border);
            inventory.setItem(r * 9 + 8, border);
        }

        inventory.setItem(10, MessageUtil.createItem(Material.COMPASS,
                "&9&l🚨 Meldingen",
                "&7Bekijk en claim actieve noodmeldingen",
                "&7Teleporteer direct naar de caller",
                "",
                "&b▶ Klik om te openen"));

        inventory.setItem(12, MessageUtil.createItem(Material.GOLD_INGOT,
                "&6&l💸 Boete geven",
                "&7Kies een speler en geef een boete",
                "&79 verschillende overtredingen beschikbaar",
                "",
                "&b▶ Klik om te openen"));

        inventory.setItem(14, MessageUtil.createItem(Material.PLAYER_HEAD,
                "&e&l🧍 Speler controleren",
                "&7Bekijk profiel, boetes en status",
                "&7Van elke online speler",
                "",
                "&b▶ Klik om te openen"));

        inventory.setItem(16, MessageUtil.createItem(Material.CHAIN,
                "&c&l⛓ Vastzetten",
                "&7Zet een speler vast of laat vrij",
                "&7Vastgezette spelers kunnen niet bewegen",
                "",
                "&b▶ Klik om te openen"));

        inventory.setItem(31, MessageUtil.createItem(Material.WRITABLE_BOOK,
                "&f&l📢 Omroepbericht",
                "&7Stuur een bericht naar alle spelers",
                "&7Klik en typ daarna in de chat",
                "&cTyp 'cancel' om te annuleren",
                "",
                "&b▶ Klik om te beginnen"));
    }

    public static void open(Player player) {
        PolitieGUI gui = new PolitieGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.BLUE_STAINED_GLASS_PANE) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 10 -> { player.closeInventory(); MeldingenGUI.open(player); }
            case 12 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.FINE_PLAYER); }
            case 14 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.CHECK_PLAYER); }
            case 16 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.FREEZE_PLAYER); }
            case 31 -> {
                player.closeInventory();
                plugin.getBroadcastMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.YELLOW + "📢 Typ je omroepbericht in de chat.");
                MessageUtil.send(player, ChatColor.GRAY + "Typ " + ChatColor.RED + "cancel " + ChatColor.GRAY + "om te annuleren.");
            }
        }
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
