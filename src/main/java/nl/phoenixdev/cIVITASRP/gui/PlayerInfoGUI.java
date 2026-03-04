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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class PlayerInfoGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Player target;

    private PlayerInfoGUI(Player viewer, Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "🧍 Info: " + target.getName());
        populate(viewer);
    }

    private void populate(Player viewer) {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }

        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rpTarget = plugin.getPlayerManager().getPlayer(target.getUniqueId());

        if (rpTarget == null) return;

        List<Fine> unpaidFines = plugin.getFineManager().getUnpaidFines(target.getUniqueId());
        int totalFines = plugin.getFineManager().getAllFines(target.getUniqueId()).size();

        var skull = new org.bukkit.inventory.ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(target);
            meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + target.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Rol: " + ChatColor.WHITE + rpTarget.getRole().getPrefix() + " " + rpTarget.getRole().getDisplayName());
            lore.add(ChatColor.GRAY + "Status: " + rpTarget.getStatus().getDisplay() + " " + rpTarget.getStatus().getDisplayName());
            lore.add(ChatColor.GRAY + "Reputatie: " + ChatColor.WHITE + rpTarget.getReputation());
            lore.add(ChatColor.GRAY + "Openstaande boetes: " + ChatColor.RED + unpaidFines.size());
            lore.add(ChatColor.GRAY + "Totaal boetes: " + ChatColor.WHITE + totalFines);
            lore.add("");
            int totalUnpaid = unpaidFines.stream().mapToInt(Fine::getAmount).sum();
            if (totalUnpaid > 0) {
                lore.add(ChatColor.RED + "Totaal openstaand: €" + totalUnpaid);
            }
            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        inventory.setItem(4, skull);

        inventory.setItem(20, MessageUtil.createItem(Material.PAPER,
                "&6📋 Boete geschiedenis",
                "&7Totaal: " + totalFines + " boete(s)",
                "&7Openstaand: " + unpaidFines.size()));

        inventory.setItem(22, MessageUtil.createItem(Material.CHAIN,
                "&c⛓ Vastzetten/Vrijlaten",
                plugin.getFrozenPlayers().contains(target.getUniqueId())
                        ? "&aSpeler is vastgezet - klik om vrij te laten"
                        : "&7Speler is vrij - klik om vast te zetten"));

        inventory.setItem(24, MessageUtil.createItem(Material.GOLD_INGOT,
                "&e💸 Boete geven",
                "&7Klik om een boete te geven"));
    }

    public static void open(Player viewer, Player target) {
        PlayerInfoGUI gui = new PlayerInfoGUI(viewer, target);
        viewer.openInventory(gui.inventory);
        viewer.playSound(viewer.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 22 -> {
                player.closeInventory();
                if (plugin.getFrozenPlayers().contains(target.getUniqueId())) {
                    plugin.getFrozenPlayers().remove(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.GREEN + target.getName() + " is vrijgelaten.");
                    MessageUtil.send(target, ChatColor.GREEN + "Je bent vrijgelaten door de politie.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
                } else {
                    plugin.getFrozenPlayers().add(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.RED + target.getName() + " is vastgezet.");
                    MessageUtil.send(target, ChatColor.RED + "Je bent vastgezet door de politie.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
                }
            }
            case 24 -> {
                player.closeInventory();
                if (target.isOnline()) {
                    FineSelectGUI.open(player, target);
                } else {
                    MessageUtil.sendError(player, target.getName() + " is niet meer online.");
                }
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
