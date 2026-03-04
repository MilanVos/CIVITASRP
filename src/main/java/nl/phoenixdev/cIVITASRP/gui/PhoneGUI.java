package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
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

public class PhoneGUI implements InventoryHolder {

    private final Inventory inventory;

    private PhoneGUI() {
        this.inventory = Bukkit.createInventory(this, 27,
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "📱 Telefoon");
        populate();
    }

    private void populate() {
        ItemStack border = MessageUtil.createItem(Material.BLACK_STAINED_GLASS_PANE, "&8 ");
        for (int i = 0; i < 27; i++) inventory.setItem(i, border);

        inventory.setItem(4, MessageUtil.createItem(Material.CLOCK,
                "&b&lTelefoon",
                "&7CIVITAS RP",
                "&8────────────────",
                "&7Wat wil je doen?"));

        inventory.setItem(10, MessageUtil.createItem(Material.FLINT_AND_STEEL,
                "&c&l🚨 Noodoproep",
                "&7Stuur een noodmelding naar",
                "&7politie en ambulance.",
                "&8────────────────",
                "&e▶ Klik om te bellen"));

        inventory.setItem(12, MessageUtil.createItem(Material.PAPER,
                "&a&l📋 Mijn status",
                "&7Bekijk je huidige RP-status,",
                "&7rol en reputatie.",
                "&8────────────────",
                "&e▶ Klik om te bekijken"));

        inventory.setItem(14, MessageUtil.createItem(Material.COMPASS,
                "&6&l📍 Locatie delen",
                "&7Deel je huidige locatie met",
                "&7politie en ambulance.",
                "&8────────────────",
                "&e▶ Klik om te delen"));

        inventory.setItem(16, MessageUtil.createItem(Material.BARRIER,
                "&c&l✖ Sluiten",
                "&7Sluit de telefoon.",
                "&8────────────────",
                "&e▶ Klik om te sluiten"));
    }

    public static void open(Player player) {
        PhoneGUI gui = new PhoneGUI();
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.5f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(inventory)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.BLACK_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.CLOCK) return;

        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (event.getSlot()) {
            case 10 -> {
                player.closeInventory();
                plugin.getPhoneCallMode().add(player.getUniqueId());
                MessageUtil.send(player, ChatColor.RED + "📞 Typ je noodmelding in de chat. Typ " + ChatColor.YELLOW + "cancel " + ChatColor.RED + "om te annuleren.");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 0.8f);
            }
            case 12 -> {
                player.closeInventory();
                RPPlayer rp = plugin.getPlayerManager().getPlayer(player.getUniqueId());
                if (rp == null) return;
                player.sendMessage("");
                player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                player.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "  📋 Jouw Status");
                player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                player.sendMessage(ChatColor.GRAY + "  Naam:       " + ChatColor.WHITE + player.getName());
                player.sendMessage(ChatColor.GRAY + "  Rol:        " + rp.getRole().getPrefix() + " " + ChatColor.WHITE + rp.getRole().getDisplayName());
                player.sendMessage(ChatColor.GRAY + "  Status:     " + rp.getStatus().getDisplay() + " " + ChatColor.WHITE + rp.getStatus().getDisplayName());
                player.sendMessage(ChatColor.GRAY + "  Reputatie:  " + getRepColor(rp.getReputation()) + rp.getReputation());
                player.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                player.sendMessage("");
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            }
            case 14 -> {
                player.closeInventory();
                String world = player.getWorld().getName();
                int x = player.getLocation().getBlockX();
                int y = player.getLocation().getBlockY();
                int z = player.getLocation().getBlockZ();
                String locMsg = ChatColor.YELLOW + "📍 " + player.getName() + " deelt zijn locatie: "
                        + ChatColor.WHITE + world + " [" + x + ", " + y + ", " + z + "]";
                for (Player online : Bukkit.getOnlinePlayers()) {
                    nl.phoenixdev.cIVITASRP.models.RPPlayer rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
                    if (rpOnline == null) continue;
                    if (rpOnline.getRole() == nl.phoenixdev.cIVITASRP.enums.Role.POLITIE
                            || rpOnline.getRole() == nl.phoenixdev.cIVITASRP.enums.Role.AMBULANCE
                            || rpOnline.getRole() == nl.phoenixdev.cIVITASRP.enums.Role.GEMEENTE) {
                        online.sendMessage(locMsg);
                    }
                }
                MessageUtil.send(player, ChatColor.GREEN + "✅ Locatie gedeeld met politie en EMS!");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
            }
            case 16 -> player.closeInventory();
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
