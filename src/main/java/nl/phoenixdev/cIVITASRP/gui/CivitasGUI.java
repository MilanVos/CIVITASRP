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

public class CivitasGUI implements InventoryHolder {

    private final Inventory inventory;

    private CivitasGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.GOLD + "" + ChatColor.BOLD + "🏛 Gemeente Menu");
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }
        inventory.setItem(10, MessageUtil.createItem(Material.SHIELD,
                "&6🛡 Rollen beheren",
                "&7Geef een speler een rol",
                "&7Klik om te openen"));
        inventory.setItem(12, MessageUtil.createItem(Material.FIREWORK_ROCKET,
                "&e🎉 Event starten",
                "&7Stuur een event aankondiging",
                "&7Klik en typ in chat"));
        inventory.setItem(14, MessageUtil.createItem(Material.BARRIER,
                "&c🔒 Boetes resetten",
                "&7Reset alle boetes van een speler",
                "&7Klik om te openen"));
        inventory.setItem(16, MessageUtil.createItem(Material.COMPARATOR,
                "&7⚙ Config reload",
                "&7Herlaad de plugin configuratie",
                "&7Klik om te herladen"));
    }

    public static void open(Player player) {
        CivitasGUI gui = new CivitasGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 10 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.CHECK_PLAYER);
            }
            case 12 -> {
                player.closeInventory();
                plugin.getAnnounceMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.YELLOW + "Typ je event aankondiging in de chat. Typ cancel om te annuleren.");
            }
            case 16 -> {
                player.closeInventory();
                plugin.reloadConfig();
                MessageUtil.send(player, ChatColor.GREEN + "Config herladen!");
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
