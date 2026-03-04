package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.Call;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MeldingenGUI implements InventoryHolder {

    private final Inventory inventory;
    private final List<Call> calls;
    private final List<Integer> contentSlots = new ArrayList<>();

    private MeldingenGUI(List<Call> calls) {
        this.calls = calls;
        int rows = calls.isEmpty() ? 3 : Math.min(6, Math.max(3, (int) Math.ceil(calls.size() / 7.0) + 2));
        this.inventory = Bukkit.createInventory(this, rows * 9,
                ChatColor.RED + "" + ChatColor.BOLD + "🚨 Actieve Meldingen");
        populate();
    }

    private void populate() {
        int size = inventory.getSize();
        int rows = size / 9;

        ItemStack border = MessageUtil.createItem(Material.RED_STAINED_GLASS_PANE, "&c ");

        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = size - 9; i < size; i++) inventory.setItem(i, border);
        for (int r = 1; r < rows - 1; r++) {
            inventory.setItem(r * 9, border);
            inventory.setItem(r * 9 + 8, border);
        }

        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c <= 7; c++) {
                contentSlots.add(r * 9 + c);
            }
        }

        if (calls.isEmpty()) {
            int center = size / 2;
            inventory.setItem(center, MessageUtil.createItem(Material.GREEN_STAINED_GLASS_PANE,
                    "&aGeen actieve meldingen",
                    "&7Er zijn momenteel geen noodmeldingen",
                    "&7Alles is rustig ✅"));
            return;
        }

        for (int i = 0; i < calls.size() && i < contentSlots.size(); i++) {
            Call call = calls.get(i);
            String claimedStatus = call.getClaimedBy() != null
                    ? ChatColor.YELLOW + "⚠ Geclaimd"
                    : ChatColor.GREEN + "✅ Beschikbaar";

            Material mat = call.getClaimedBy() != null ? Material.YELLOW_STAINED_GLASS : Material.COMPASS;

            inventory.setItem(contentSlots.get(i), MessageUtil.createItem(mat,
                    "&c🚨 Melding #" + call.getId(),
                    "&f" + call.getPlayerName() + ": &7" + call.getMessage(),
                    "&7Wereld: &f" + call.getWorld(),
                    "&7Locatie: &f" + (int) call.getX() + ", " + (int) call.getY() + ", " + (int) call.getZ(),
                    "&7Status: " + claimedStatus,
                    "",
                    "&e▶ Klik → Teleporteer & claim"));
        }
    }

    public static void open(Player player) {
        CIVITASRP plugin = CIVITASRP.getInstance();
        List<Call> calls = new ArrayList<>(plugin.getCallManager().getActiveCalls());
        MeldingenGUI gui = new MeldingenGUI(calls);
        player.openInventory(gui.inventory);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(inventory)) return;
        if (event.getCurrentItem() == null) return;

        Material type = event.getCurrentItem().getType();
        if (type == Material.RED_STAINED_GLASS_PANE
                || type == Material.GREEN_STAINED_GLASS_PANE
                || type == Material.GRAY_STAINED_GLASS_PANE) return;

        int slot = event.getSlot();
        int index = contentSlots.indexOf(slot);
        if (index < 0 || index >= calls.size()) return;

        Call call = calls.get(index);
        CIVITASRP plugin = CIVITASRP.getInstance();

        World world = Bukkit.getWorld(call.getWorld());
        if (world == null) {
            MessageUtil.sendError(player, "Wereld niet gevonden: " + call.getWorld());
            return;
        }

        player.closeInventory();
        player.teleport(new org.bukkit.Location(world, call.getX(), call.getY(), call.getZ()));
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);

        boolean alreadyClaimed = call.getClaimedBy() != null;

        if (!alreadyClaimed) {
            plugin.getCallManager().claimCall(call.getId(), player.getUniqueId());
            call.setClaimedBy(player.getUniqueId());

            MessageUtil.send(player, ChatColor.GREEN + "✅ Melding #" + call.getId() + " van " + call.getPlayerName() + " geclaimd!");

            Player caller = Bukkit.getPlayer(call.getPlayerUuid());
            if (caller != null) {
                MessageUtil.send(caller, ChatColor.GREEN + "🚨 " + player.getName() + " is onderweg naar jouw melding!");
                MessageUtil.sendActionBar(caller, "&a🚨 " + player.getName() + " komt eraan!");
                caller.playSound(caller.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.5f);
            }

            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getUniqueId().equals(player.getUniqueId())) continue;
                RPPlayer rpOnline = plugin.getPlayerManager().getPlayer(online.getUniqueId());
                if (rpOnline == null) continue;
                if (rpOnline.getRole() == Role.POLITIE
                        || rpOnline.getRole() == Role.AMBULANCE
                        || rpOnline.getRole() == Role.GEMEENTE) {
                    MessageUtil.send(online, ChatColor.YELLOW + "⚠ Melding #" + call.getId() + " is geclaimd door " + player.getName() + ".");
                }
            }
        } else {
            MessageUtil.send(player, ChatColor.YELLOW + "⚠ Melding #" + call.getId() + " is al geclaimd. Je bent geteleporteerd naar de locatie.");
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
