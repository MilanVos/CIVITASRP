package nl.phoenixdev.cIVITASRP.util;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class ItemManager {

    public static final String TELEFOON     = "telefoon";
    public static final String ID_KAART     = "id_kaart";
    public static final String POLITIEBADGE = "politiebadge";
    public static final String HANDBOEIEN   = "handboeien";
    public static final String MEDKIT       = "medkit";
    public static final String MEGAFOON     = "megafoon";

    private static final int SLOT_PHONE   = 8;
    private static final int SLOT_ID      = 7;
    private static final int SLOT_ROLE_1  = 0;
    private static final int SLOT_ROLE_2  = 1;

    private final CIVITASRP plugin;
    private final NamespacedKey itemKey;

    public ItemManager(CIVITASRP plugin) {
        this.plugin = plugin;
        this.itemKey = new NamespacedKey(plugin, "civitas_item");
    }

    public NamespacedKey getItemKey() { return itemKey; }

    public String getItemType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer()
                .get(itemKey, PersistentDataType.STRING);
    }

    public boolean isCustomItem(ItemStack item, String type) {
        return type.equals(getItemType(item));
    }

    public ItemStack createTelefoon() {
        ItemStack item = new ItemStack(Material.CLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "" + ChatColor.BOLD + "📱 Telefoon");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Jouw persoonlijke telefoon.",
                ChatColor.GRAY + "Gebruik het voor noodoproepen",
                ChatColor.GRAY + "en andere functies.",
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Klik om te openen"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, TELEFOON);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createIdKaart(Player player) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.WHITE + "" + ChatColor.BOLD + "🪪 ID-kaart");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Naam: " + ChatColor.WHITE + player.getName(),
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Klik om te tonen"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, ID_KAART);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createPolitieBadge(Player player) {
        ItemStack item = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "" + ChatColor.BOLD + "👮 Politiebadge");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Agent: " + ChatColor.BLUE + player.getName(),
                ChatColor.GRAY + "Dienst: " + ChatColor.GREEN + "Actief",
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Klik om te tonen"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, POLITIEBADGE);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createHandboeien() {
        ItemStack item = new ItemStack(Material.CHAIN);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GRAY + "" + ChatColor.BOLD + "⛓ Handboeien");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Sla een speler om hem",
                ChatColor.GRAY + "vast te zetten of vrij te laten.",
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Linker muisknop op speler"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, HANDBOEIEN);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createMedkit() {
        ItemStack item = new ItemStack(Material.RED_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "💊 Medkit");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Gebruik dit op een speler",
                ChatColor.GRAY + "om hem snel te genezen.",
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Klik op speler om te gebruiken"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, MEDKIT);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createMegafoon() {
        ItemStack item = new ItemStack(Material.BELL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "📢 Megafoon");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.GRAY + "Stuur een aankondiging",
                ChatColor.GRAY + "naar alle spelers op de server.",
                ChatColor.DARK_GRAY + "────────────────",
                ChatColor.YELLOW + "▶ Klik om te gebruiken"
        ));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, MEGAFOON);
        item.setItemMeta(meta);
        return item;
    }

    public void giveUniversalItems(Player player) {
        player.getInventory().setItem(SLOT_PHONE, createTelefoon());
        player.getInventory().setItem(SLOT_ID, createIdKaart(player));
    }

    public void giveRoleItems(Player player, Role role) {
        player.getInventory().setItem(SLOT_ROLE_1, null);
        player.getInventory().setItem(SLOT_ROLE_2, null);

        switch (role) {
            case POLITIE -> {
                player.getInventory().setItem(SLOT_ROLE_1, createPolitieBadge(player));
                player.getInventory().setItem(SLOT_ROLE_2, createHandboeien());
            }
            case AMBULANCE -> {
                player.getInventory().setItem(SLOT_ROLE_1, createMedkit());
            }
            case GEMEENTE -> {
                player.getInventory().setItem(SLOT_ROLE_1, createMegafoon());
            }
            default -> {}
        }
    }
}
