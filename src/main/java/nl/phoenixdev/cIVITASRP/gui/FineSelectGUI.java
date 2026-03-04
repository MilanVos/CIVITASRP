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

public class FineSelectGUI implements InventoryHolder {

    private static final Object[][] FINES = {
            {150,  Material.LEATHER_BOOTS,   "Rijden zonder rijbewijs"},
            {250,  Material.MINECART,         "Snelheidsovertredingen"},
            {200,  Material.GLASS_BOTTLE,     "Openbare dronkenschap"},
            {500,  Material.BLAZE_ROD,        "Verstoring openbare orde"},
            {400,  Material.IRON_SWORD,       "Gevaarlijk rijgedrag"},
            {750,  Material.BOW,              "Wapen op straat"},
            {1000, Material.CHEST,            "Diefstal"},
            {1500, Material.CROSSBOW,         "Overval"},
            {300,  Material.PAPER,            "Andere overtreding"}
    };

    private static final int[] FINE_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25, 31};

    private final Inventory inventory;
    private final Player target;

    private FineSelectGUI(Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 45,
                ChatColor.GOLD + "" + ChatColor.BOLD + "💸 Boete voor " + target.getName());
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.ORANGE_STAINED_GLASS_PANE, "&6 ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 36; i < 45; i++) inventory.setItem(i, border);
        for (int r = 1; r <= 3; r++) {
            inventory.setItem(r * 9, border);
            inventory.setItem(r * 9 + 8, border);
        }

        inventory.setItem(4, MessageUtil.createItem(Material.PLAYER_HEAD,
                "&e&l📋 Beboeten: &f" + target.getName(),
                "&7Kies een overtreding hieronder",
                "&7De speler krijgt een popup om te betalen"));

        for (int i = 0; i < FINES.length; i++) {
            int amount = (int) FINES[i][0];
            Material mat = (Material) FINES[i][1];
            String reason = (String) FINES[i][2];

            String priceColor = amount >= 1000 ? "&c" : amount >= 500 ? "&6" : "&e";
            inventory.setItem(FINE_SLOTS[i], MessageUtil.createItem(mat,
                    "&f" + reason,
                    "&7Boetebedrag: " + priceColor + "€" + amount,
                    "",
                    "&e▶ Klik om te beboeten"));
        }
    }

    public static void open(Player police, Player target) {
        FineSelectGUI gui = new FineSelectGUI(target);
        police.openInventory(gui.inventory);
        police.playSound(police.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player police)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.ORANGE_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.PLAYER_HEAD) return;

        int clicked = event.getSlot();
        int fineIndex = -1;
        for (int i = 0; i < FINE_SLOTS.length; i++) {
            if (FINE_SLOTS[i] == clicked) {
                fineIndex = i;
                break;
            }
        }
        if (fineIndex < 0) return;

        int amount = (int) FINES[fineIndex][0];
        String reason = (String) FINES[fineIndex][2];

        if (!target.isOnline()) {
            MessageUtil.sendError(police, target.getName() + " is niet meer online.");
            police.closeInventory();
            return;
        }

        police.closeInventory();
        CIVITASRP.getInstance().getFineManager().issueFine(
                target.getUniqueId(), police.getUniqueId(), amount, reason);

        MessageUtil.sendPolice(police, ChatColor.GREEN + "✅ Boete van €" + amount
                + " verstuurd naar " + target.getName() + " voor: " + reason);
        police.playSound(police.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
