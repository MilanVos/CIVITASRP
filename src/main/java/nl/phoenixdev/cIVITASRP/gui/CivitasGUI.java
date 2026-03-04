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

public class CivitasGUI implements InventoryHolder {

    private final Inventory inventory;

    private CivitasGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.GOLD + "" + ChatColor.BOLD + "🏛 Gemeente Menu");
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.YELLOW_STAINED_GLASS_PANE, "&e ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 18; i < 27; i++) inventory.setItem(i, border);
        inventory.setItem(9, border);
        inventory.setItem(17, border);

        inventory.setItem(11, MessageUtil.createItem(Material.SHIELD,
                "&6&l🛡 Rollen beheren",
                "&7Bekijk info van elke speler",
                "&7Wijzig rollen via speler info",
                "",
                "&b▶ Klik om te openen"));

        inventory.setItem(13, MessageUtil.createItem(Material.FIREWORK_ROCKET,
                "&e&l🎉 Event aankondiging",
                "&7Stuur een event bericht naar alle spelers",
                "&7Klik en typ daarna in de chat",
                "&cTyp 'cancel' om te annuleren",
                "",
                "&b▶ Klik om te beginnen"));

        inventory.setItem(15, MessageUtil.createItem(Material.COMPARATOR,
                "&7&l⚙ Config reload",
                "&7Herlaad de plugin configuratie",
                "&7Geen server herstart nodig",
                "",
                "&b▶ Klik om te herladen"));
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
        if (event.getCurrentItem().getType() == Material.YELLOW_STAINED_GLASS_PANE) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 11 -> { player.closeInventory(); PlayerSelectGUI.open(player, GUIAction.CHECK_PLAYER); }
            case 13 -> {
                player.closeInventory();
                plugin.getAnnounceMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.GOLD + "🎉 Typ je event aankondiging in de chat.");
                MessageUtil.send(player, ChatColor.GRAY + "Typ " + ChatColor.RED + "cancel " + ChatColor.GRAY + "om te annuleren.");
            }
            case 15 -> {
                player.closeInventory();
                plugin.reloadConfig();
                MessageUtil.send(player, ChatColor.GREEN + "✅ Config herladen!");
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        }
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
