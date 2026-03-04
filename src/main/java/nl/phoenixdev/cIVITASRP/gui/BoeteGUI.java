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

public class BoeteGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Fine fine;
    private final Player target;

    private BoeteGUI(Player target, Fine fine) {
        this.target = target;
        this.fine = fine;
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.RED + "" + ChatColor.BOLD + "💸 Boete ontvangen!");
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }

        inventory.setItem(13, MessageUtil.createItem(Material.PAPER,
                "&c💸 Boete: €" + fine.getAmount(),
                "&7Reden: &f" + fine.getReason(),
                "",
                "&7Betaal of weiger de boete"));

        inventory.setItem(11, MessageUtil.createItem(Material.LIME_STAINED_GLASS_PANE,
                "&a✅ Betalen",
                "&7Betaal €" + fine.getAmount(),
                "&7Status blijft normaal"));

        inventory.setItem(15, MessageUtil.createItem(Material.RED_STAINED_GLASS_PANE,
                "&c❌ Weigeren",
                "&7Weiger de boete",
                "&cJe status wordt: GEZOCHT"));
    }

    public static void open(Player target, Fine fine) {
        BoeteGUI gui = new BoeteGUI(target, fine);
        target.openInventory(gui.inventory);
        target.playSound(target.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
        MessageUtil.sendActionBar(target, "&c💸 Je hebt een boete van €" + fine.getAmount() + " ontvangen!");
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
                MessageUtil.send(player, ChatColor.GREEN + "Je hebt de boete van €" + fine.getAmount() + " betaald.");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                plugin.getScoreboardUtil().update(player);
            }
            case 15 -> {
                player.closeInventory();
                plugin.getFineManager().refuseFine(player.getUniqueId());
                MessageUtil.send(player, ChatColor.RED + "Je hebt de boete geweigerd. Je status is nu: GEZOCHT!");
                player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.0f);
                plugin.getScoreboardUtil().update(player);

                for (Player online : Bukkit.getOnlinePlayers()) {
                    var rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
                    if (rpOnline != null && rpOnline.getRole().name().equals("POLITIE")) {
                        MessageUtil.sendPolice(online, ChatColor.RED + "🚨 " + player.getName() + " heeft een boete geweigerd! Status: GEZOCHT");
                    }
                }
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
