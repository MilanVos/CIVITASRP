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

public class GemeenteGUI implements InventoryHolder {

    private final Inventory inventory;

    private GemeenteGUI() {
        this.inventory = Bukkit.createInventory(this, 45,
                ChatColor.GOLD + "" + ChatColor.BOLD + "🏛 Gemeente Menu");
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.YELLOW_STAINED_GLASS_PANE, "&e ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 36; i < 45; i++) inventory.setItem(i, border);
        for (int r = 1; r <= 3; r++) {
            inventory.setItem(r * 9, border);
            inventory.setItem(r * 9 + 8, border);
        }

        CIVITASRP plugin = CIVITASRP.getInstance();
        int onlineCount = Bukkit.getOnlinePlayers().size();
        int activeCallCount = plugin.getCallManager().getActiveCalls().size();

        inventory.setItem(4, MessageUtil.createItem(Material.GOLD_BLOCK,
                "&6&l🏛 Gemeente Dashboard",
                "&8────────────────────",
                "&7Online spelers: &f" + onlineCount,
                "&7Actieve meldingen: " + (activeCallCount > 0 ? "&c" : "&a") + activeCallCount,
                "&8────────────────────",
                "&7Kies een optie hieronder"));

        inventory.setItem(10, MessageUtil.createItem(Material.PLAYER_HEAD,
                "&e&l🎭 Speler beheren",
                "&7Wijzig rol, status en reputatie",
                "&7van elke speler op de server.",
                "&7Kwijtschelden van boetes.",
                "&8────────────────────",
                "&b▶ Klik om speler te selecteren"));

        inventory.setItem(12, MessageUtil.createItem(Material.FIREWORK_ROCKET,
                "&6&l🎉 Event aankondiging",
                "&7Stuur een aankondiging naar",
                "&7alle spelers op de server.",
                "&cTyp 'cancel' om te annuleren.",
                "&8────────────────────",
                "&b▶ Klik en typ in de chat"));

        inventory.setItem(14, MessageUtil.createItem(Material.COMPASS,
                "&c&l🚨 Meldingen beheren",
                "&7Bekijk alle actieve noodmeldingen.",
                "&7Teleporteer ernaar of sluit ze.",
                "&7Actief: " + (activeCallCount > 0 ? "&c" : "&a") + activeCallCount + " melding(en)",
                "&8────────────────────",
                "&b▶ Klik om te openen"));

        inventory.setItem(16, MessageUtil.createItem(Material.WRITABLE_BOOK,
                "&f&l📢 Server omroep (Politie)",
                "&7Stuur een politie-omroepbericht",
                "&7naar alle spelers.",
                "&cTyp 'cancel' om te annuleren.",
                "&8────────────────────",
                "&b▶ Klik en typ in de chat"));

        inventory.setItem(31, MessageUtil.createItem(Material.COMPARATOR,
                "&7&l⚙ Config herladen",
                "&7Herlaad de plugin configuratie.",
                "&7Geen server herstart nodig.",
                "&8────────────────────",
                "&b▶ Klik om te herladen"));
    }

    public static void open(Player player) {
        GemeenteGUI gui = new GemeenteGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.8f, 1.2f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(inventory)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.YELLOW_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.GOLD_BLOCK) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 10 -> {
                player.closeInventory();
                PlayerSelectGUI.open(player, GUIAction.GEMEENTE_MANAGE_PLAYER);
            }
            case 12 -> {
                player.closeInventory();
                plugin.getAnnounceMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.GOLD + "🎉 Typ je event aankondiging in de chat.");
                MessageUtil.send(player, ChatColor.GRAY + "Typ " + ChatColor.RED + "cancel " + ChatColor.GRAY + "om te annuleren.");
            }
            case 14 -> {
                player.closeInventory();
                MeldingenGUI.open(player);
            }
            case 16 -> {
                player.closeInventory();
                plugin.getBroadcastMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.AQUA + "📢 Typ je omroepbericht in de chat.");
                MessageUtil.send(player, ChatColor.GRAY + "Typ " + ChatColor.RED + "cancel " + ChatColor.GRAY + "om te annuleren.");
            }
            case 31 -> {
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
