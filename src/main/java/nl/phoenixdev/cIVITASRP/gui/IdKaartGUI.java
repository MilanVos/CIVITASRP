package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.Fine;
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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class IdKaartGUI implements InventoryHolder {

    private final Inventory inventory;

    private IdKaartGUI(Player player) {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.WHITE + "" + ChatColor.BOLD + "🪪 ID-kaart: " + player.getName());
        populate(player);
    }

    private void populate(Player player) {
        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rp = plugin.getPlayerManager().getPlayer(player.getUniqueId());

        ItemStack border = MessageUtil.createItem(Material.WHITE_STAINED_GLASS_PANE, "&f ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 18; i < 27; i++) inventory.setItem(i, border);
        inventory.setItem(9, border);
        inventory.setItem(17, border);

        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null && rp != null) {
            meta.setOwningPlayer(player);
            meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + player.getName());
            List<Fine> unpaid = plugin.getFineManager().getUnpaidFines(player.getUniqueId());
            int totalUnpaid = unpaid.stream().mapToInt(Fine::getAmount).sum();
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            lore.add(ChatColor.GRAY + "Rol:        " + rp.getRole().getPrefix() + " " + ChatColor.WHITE + rp.getRole().getDisplayName());
            lore.add(ChatColor.GRAY + "Status:     " + rp.getStatus().getDisplay() + " " + ChatColor.WHITE + rp.getStatus().getDisplayName());
            lore.add(ChatColor.GRAY + "Reputatie:  " + getRepColor(rp.getReputation()) + rp.getReputation());
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            if (totalUnpaid > 0) {
                lore.add(ChatColor.RED + "Openstaande boetes: €" + totalUnpaid);
            } else {
                lore.add(ChatColor.GREEN + "Geen openstaande boetes");
            }
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        inventory.setItem(13, skull);

        inventory.setItem(22, MessageUtil.createItem(Material.BARRIER,
                "&c&l✖ Sluiten",
                "&7Sluit je ID-kaart.",
                "&8────────────────",
                "&e▶ Klik om te sluiten"));
    }

    public static void open(Player player) {
        IdKaartGUI gui = new IdKaartGUI(player);
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(inventory)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getSlot() == 22) player.closeInventory();
    }

    private String getRepColor(int rep) {
        if (rep >= 50) return ChatColor.GREEN.toString();
        if (rep >= 0) return ChatColor.YELLOW.toString();
        if (rep >= -50) return ChatColor.GOLD.toString();
        return ChatColor.RED.toString();
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
