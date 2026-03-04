package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.Fine;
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

public class BoeteGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Fine fine;

    private BoeteGUI(Fine fine) {
        this.fine = fine;
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.DARK_RED + "" + ChatColor.BOLD + "💸 Boete ontvangen!");
        populate();
    }

    private void populate() {
        ItemStack redBorder = MessageUtil.createItem(Material.RED_STAINED_GLASS_PANE, "&c ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, redBorder);
        for (int i = 18; i < 27; i++) inventory.setItem(i, redBorder);
        inventory.setItem(9, redBorder);
        inventory.setItem(17, redBorder);

        inventory.setItem(13, MessageUtil.createItem(Material.PAPER,
                "&c&l💸 Boete: &f€" + fine.getAmount(),
                "&7Reden: &f" + fine.getReason(),
                "",
                "&7Betaal de boete of weiger.",
                "&cWeigeren = status GEZOCHT!"));

        inventory.setItem(11, MessageUtil.createItem(Material.LIME_STAINED_GLASS_PANE,
                "&a&l✅ Betalen",
                "&7Bedrag: &a€" + fine.getAmount(),
                "",
                "&7Je status blijft normaal",
                "&7+5 reputatie",
                "",
                "&a▶ Klik om te betalen"));

        inventory.setItem(15, MessageUtil.createItem(Material.RED_STAINED_GLASS_PANE,
                "&c&l❌ Weigeren",
                "&7Je weigert de boete te betalen",
                "",
                "&cJe status wordt: &4GEZOCHT",
                "&c-10 reputatie",
                "&cPolitie wordt gewaarschuwd!",
                "",
                "&c▶ Klik om te weigeren"));
    }

    public static void open(Player target, Fine fine) {
        BoeteGUI gui = new BoeteGUI(fine);
        target.openInventory(gui.inventory);
        target.playSound(target.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
        MessageUtil.sendActionBar(target, "&c💸 Boete ontvangen: €" + fine.getAmount() + " — Open je inventory!");
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 11 -> {
                player.closeInventory();
                plugin.getFineManager().payFine(fine.getId(), player.getUniqueId());
                MessageUtil.send(player, ChatColor.GREEN + "✅ Boete van €" + fine.getAmount() + " betaald. +5 reputatie.");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                plugin.getScoreboardUtil().update(player);
            }
            case 15 -> {
                player.closeInventory();
                plugin.getFineManager().refuseFine(player.getUniqueId());
                MessageUtil.send(player, ChatColor.RED + "❌ Boete geweigerd! Je status is nu " + ChatColor.DARK_RED + "GEZOCHT" + ChatColor.RED + ". -10 reputatie.");
                player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.4f, 1.0f);
                plugin.getScoreboardUtil().update(player);

                for (Player online : Bukkit.getOnlinePlayers()) {
                    var rp = plugin.getPlayerManager().getPlayer(online.getUniqueId());
                    if (rp != null && rp.getRole() == nl.phoenixdev.cIVITASRP.enums.Role.POLITIE) {
                        MessageUtil.sendPolice(online, ChatColor.RED + "🚨 " + player.getName()
                                + " heeft een boete geweigerd! Status: GEZOCHT");
                        MessageUtil.sendActionBar(online, "&c🚨 " + player.getName() + " is nu GEZOCHT!");
                    }
                }
            }
        }
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
