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

public class PlayerInfoGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Player target;

    private PlayerInfoGUI(Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 36,
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "🧍 Speler: " + target.getName());
        populate();
    }

    private void populate() {
        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rpTarget = plugin.getPlayerManager().getPlayer(target.getUniqueId());

        ItemStack border = MessageUtil.createItem(Material.CYAN_STAINED_GLASS_PANE, "&b ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 27; i < 36; i++) inventory.setItem(i, border);
        inventory.setItem(9, border);
        inventory.setItem(17, border);
        inventory.setItem(18, border);
        inventory.setItem(26, border);

        if (rpTarget == null) return;

        List<Fine> unpaidFines = plugin.getFineManager().getUnpaidFines(target.getUniqueId());
        List<Fine> allFines = plugin.getFineManager().getAllFines(target.getUniqueId());
        int totalUnpaid = unpaidFines.stream().mapToInt(Fine::getAmount).sum();
        boolean frozen = plugin.getFrozenPlayers().contains(target.getUniqueId());

        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(target);
            meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + "📋 " + target.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            lore.add(ChatColor.GRAY + "Rol:       " + ChatColor.WHITE + rpTarget.getRole().getPrefix() + " " + rpTarget.getRole().getDisplayName());
            lore.add(ChatColor.GRAY + "Status:    " + rpTarget.getStatus().getDisplay() + " " + rpTarget.getStatus().getDisplayName());
            lore.add(ChatColor.GRAY + "Reputatie: " + getRepColor(rpTarget.getReputation()) + rpTarget.getReputation());
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            lore.add(ChatColor.GRAY + "Boetes (open):  " + (unpaidFines.isEmpty() ? ChatColor.GREEN + "Geen" : ChatColor.RED + String.valueOf(unpaidFines.size())));
            lore.add(ChatColor.GRAY + "Boetes (totaal):" + ChatColor.WHITE + " " + allFines.size());
            if (totalUnpaid > 0) lore.add(ChatColor.GRAY + "Openstaand:     " + ChatColor.RED + "€" + totalUnpaid);
            lore.add(ChatColor.DARK_GRAY + "─────────────────");
            lore.add(frozen ? ChatColor.RED + "⛓ Momenteel vastgezet" : ChatColor.GREEN + "✅ Momenteel vrij");
            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        inventory.setItem(13, skull);

        inventory.setItem(19, MessageUtil.createItem(Material.GOLD_INGOT,
                "&6&l💸 Boete geven",
                "&7Geef " + target.getName() + " een boete",
                "",
                "&e▶ Klik om te openen"));

        inventory.setItem(21, MessageUtil.createItem(
                frozen ? Material.LIME_STAINED_GLASS_PANE : Material.CHAIN,
                frozen ? "&a&l🔓 Vrijlaten" : "&c&l⛓ Vastzetten",
                frozen ? "&7" + target.getName() + " is vastgezet" : "&7" + target.getName() + " is vrij",
                frozen ? "&7Klik om vrij te laten" : "&7Klik om vast te zetten",
                "",
                "&e▶ Klik om te wisselen"));

        inventory.setItem(23, MessageUtil.createItem(Material.PAPER,
                "&e&l📋 Boete geschiedenis",
                "&7Openstaand: " + (unpaidFines.isEmpty() ? ChatColor.GREEN + "Geen" : ChatColor.RED + "" + unpaidFines.size() + " boete(s)"),
                "&7Totaal: &f" + allFines.size() + " boete(s)",
                totalUnpaid > 0 ? ChatColor.RED + "€" + totalUnpaid + " openstaand" : ChatColor.GREEN + "Geen openstaand bedrag"));

        inventory.setItem(25, MessageUtil.createItem(Material.BARRIER,
                "&c&l✖ Sluiten",
                "&7Sluit dit menu",
                "",
                "&e▶ Klik om te sluiten"));
    }

    public static void open(Player viewer, Player target) {
        PlayerInfoGUI gui = new PlayerInfoGUI(target);
        viewer.openInventory(gui.inventory);
        viewer.playSound(viewer.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.CYAN_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.PLAYER_HEAD) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 19 -> {
                player.closeInventory();
                if (target.isOnline()) FineSelectGUI.open(player, target);
                else MessageUtil.sendError(player, target.getName() + " is niet meer online.");
            }
            case 21 -> {
                player.closeInventory();
                if (plugin.getFrozenPlayers().contains(target.getUniqueId())) {
                    plugin.getFrozenPlayers().remove(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.GREEN + "✅ " + target.getName() + " is vrijgelaten.");
                    MessageUtil.send(target, ChatColor.GREEN + "Je bent vrijgelaten door de politie.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
                } else {
                    plugin.getFrozenPlayers().add(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.RED + "⛓ " + target.getName() + " is vastgezet.");
                    MessageUtil.send(target, ChatColor.RED + "⛓ Je bent vastgezet door de politie.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
                }
            }
            case 25 -> player.closeInventory();
        }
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
