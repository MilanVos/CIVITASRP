package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.models.Call;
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

import java.util.ArrayList;
import java.util.List;

public class MeldingenGUI implements InventoryHolder {

    private final Inventory inventory;
    private final List<Call> calls;

    private MeldingenGUI(List<Call> calls) {
        this.calls = calls;
        int size = Math.max(9, (int) Math.ceil(calls.size() / 9.0) * 9);
        if (size > 54) size = 54;
        this.inventory = Bukkit.createInventory(this, size,
                ChatColor.RED + "" + ChatColor.BOLD + "🚨 Actieve Meldingen");
        populate();
    }

    private void populate() {
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }

        CIVITASRP plugin = CIVITASRP.getInstance();

        for (int i = 0; i < calls.size() && i < inventory.getSize(); i++) {
            Call call = calls.get(i);
            String claimedStatus = call.getClaimedBy() != null
                    ? ChatColor.YELLOW + "Geclaimd"
                    : ChatColor.GREEN + "Beschikbaar";

            inventory.setItem(i, MessageUtil.createItem(Material.COMPASS,
                    "&c🚨 Melding #" + call.getId() + " - " + call.getPlayerName(),
                    "&7" + call.getMessage(),
                    "&7Wereld: &f" + call.getWorld(),
                    "&7Locatie: &f" + (int) call.getX() + ", " + (int) call.getY() + ", " + (int) call.getZ(),
                    "&7Status: " + claimedStatus,
                    "",
                    "&eKlik om te teleporteren & claimen"));
        }

        if (calls.isEmpty()) {
            inventory.setItem(13, MessageUtil.createItem(Material.GREEN_STAINED_GLASS_PANE,
                    "&aGeen actieve meldingen",
                    "&7Er zijn momenteel geen noodmeldingen"));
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
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.GREEN_STAINED_GLASS_PANE) return;

        int slot = event.getSlot();
        if (slot >= calls.size()) return;

        Call call = calls.get(slot);
        CIVITASRP plugin = CIVITASRP.getInstance();

        World world = Bukkit.getWorld(call.getWorld());
        if (world == null) {
            MessageUtil.sendError(player, "Wereld niet gevonden: " + call.getWorld());
            return;
        }

        player.closeInventory();
        player.teleport(new org.bukkit.Location(world, call.getX(), call.getY(), call.getZ()));
        plugin.getCallManager().claimCall(call.getId(), player.getUniqueId());
        call.setClaimedBy(player.getUniqueId());

        MessageUtil.send(player, ChatColor.GREEN + "Je bent geteleporteerd naar melding #" + call.getId() + " van " + call.getPlayerName() + "!");
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);

        Player caller = Bukkit.getPlayer(call.getPlayerUuid());
        if (caller != null) {
            MessageUtil.send(caller, ChatColor.GREEN + player.getName() + " is onderweg naar jouw melding!");
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
