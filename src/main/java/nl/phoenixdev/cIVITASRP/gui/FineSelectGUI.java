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

    private final Inventory inventory;
    private final Player target;

    private FineSelectGUI(Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.GOLD + "" + ChatColor.BOLD + "💸 Boete voor " + target.getName());
        populate();
    }

    private void populate() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }

        int[] slots = {0, 2, 4, 6, 8, 11, 13, 15, 17};
        for (int i = 0; i < FINES.length; i++) {
            int amount = (int) FINES[i][0];
            Material mat = (Material) FINES[i][1];
            String reason = (String) FINES[i][2];

            inventory.setItem(slots[i], MessageUtil.createItem(mat,
                    "&6" + reason,
                    "&7Bedrag: &e€" + amount,
                    "",
                    "&eKlik om te beboeten"));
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
        if (event.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        int[] slots = {0, 2, 4, 6, 8, 11, 13, 15, 17};
        int clicked = event.getSlot();
        int fineIndex = -1;
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == clicked) {
                fineIndex = i;
                break;
            }
        }

        if (fineIndex < 0 || fineIndex >= FINES.length) return;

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

        MessageUtil.sendPolice(police, ChatColor.GREEN + "Boete van €" + amount + " verstuurd naar " + target.getName() + " voor: " + reason);
        police.playSound(police.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
