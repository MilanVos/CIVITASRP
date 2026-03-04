package nl.phoenixdev.cIVITASRP.gui;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.enums.Role;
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

public class GemeentePlayerGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Player target;

    private GemeentePlayerGUI(Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 45,
                ChatColor.GOLD + "" + ChatColor.BOLD + "🏛 Beheer: " + target.getName());
        populate();
    }

    private void populate() {
        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rpTarget = plugin.getPlayerManager().getPlayer(target.getUniqueId());

        ItemStack border = MessageUtil.createItem(Material.YELLOW_STAINED_GLASS_PANE, "&e ");
        for (int i = 0; i < 9; i++) inventory.setItem(i, border);
        for (int i = 36; i < 45; i++) inventory.setItem(i, border);
        for (int r = 1; r <= 3; r++) {
            inventory.setItem(r * 9, border);
            inventory.setItem(r * 9 + 8, border);
        }

        if (rpTarget == null) return;

        List<Fine> unpaidFines = plugin.getFineManager().getUnpaidFines(target.getUniqueId());
        boolean frozen = plugin.getFrozenPlayers().contains(target.getUniqueId());
        Role currentRole = rpTarget.getRole();
        PlayerStatus currentStatus = rpTarget.getStatus();

        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(target);
            meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + "📋 " + target.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.DARK_GRAY + "────────────────────");
            lore.add(ChatColor.GRAY + "Rol:       " + ChatColor.WHITE + currentRole.getPrefix() + " " + currentRole.getDisplayName());
            lore.add(ChatColor.GRAY + "Status:    " + currentStatus.getDisplay() + " " + ChatColor.WHITE + currentStatus.getDisplayName());
            lore.add(ChatColor.GRAY + "Reputatie: " + getRepColor(rpTarget.getReputation()) + rpTarget.getReputation());
            lore.add(ChatColor.DARK_GRAY + "────────────────────");
            lore.add(ChatColor.GRAY + "Openstaande boetes: " + (unpaidFines.isEmpty() ? ChatColor.GREEN + "Geen" : ChatColor.RED + "" + unpaidFines.size()));
            lore.add(frozen ? ChatColor.RED + "⛓ Vastgezet" : ChatColor.GREEN + "✅ Vrij");
            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        inventory.setItem(13, skull);

        Role nextRole = getNextRole(currentRole);
        inventory.setItem(19, MessageUtil.createItem(Material.SHIELD,
                "&6&l🎭 Rol wijzigen",
                "&7Huidige rol: " + currentRole.getPrefix() + " &f" + currentRole.getDisplayName(),
                "&7Volgende rol: " + nextRole.getPrefix() + " &f" + nextRole.getDisplayName(),
                "&8────────────────────",
                "&e▶ Klik om te wisselen"));

        inventory.setItem(21, MessageUtil.createItem(
                currentStatus == PlayerStatus.NORMAAL ? Material.LIME_STAINED_GLASS : Material.LIME_STAINED_GLASS_PANE,
                currentStatus == PlayerStatus.NORMAAL ? "&a&l✅ Status: NORMAAL" : "&7⬜ Normaal",
                currentStatus == PlayerStatus.NORMAAL ? "&aHuidige status" : "&7Klik om in te stellen",
                "&8────────────────────",
                "&e▶ Klik"));

        inventory.setItem(22, MessageUtil.createItem(
                currentStatus == PlayerStatus.VERDACHT ? Material.YELLOW_STAINED_GLASS : Material.YELLOW_STAINED_GLASS_PANE,
                currentStatus == PlayerStatus.VERDACHT ? "&e&l😐 Status: VERDACHT" : "&7⬜ Verdacht",
                currentStatus == PlayerStatus.VERDACHT ? "&eHuidige status" : "&7Klik om in te stellen",
                "&8────────────────────",
                "&e▶ Klik"));

        inventory.setItem(23, MessageUtil.createItem(
                currentStatus == PlayerStatus.GEZOCHT ? Material.RED_STAINED_GLASS : Material.RED_STAINED_GLASS_PANE,
                currentStatus == PlayerStatus.GEZOCHT ? "&c&l😡 Status: GEZOCHT" : "&7⬜ Gezocht",
                currentStatus == PlayerStatus.GEZOCHT ? "&cHuidige status" : "&7Klik om in te stellen",
                "&8────────────────────",
                "&e▶ Klik"));

        inventory.setItem(25, MessageUtil.createItem(Material.EXPERIENCE_BOTTLE,
                "&a&l⭐ Reputatie +10",
                "&7Huidige reputatie: " + getRepColor(rpTarget.getReputation()) + rpTarget.getReputation(),
                "&8────────────────────",
                "&e▶ Klik om +10 toe te voegen"));

        inventory.setItem(28, MessageUtil.createItem(Material.NETHER_STAR,
                "&c&l💀 Reputatie -10",
                "&7Huidige reputatie: " + getRepColor(rpTarget.getReputation()) + rpTarget.getReputation(),
                "&8────────────────────",
                "&e▶ Klik om -10 af te trekken"));

        inventory.setItem(30, MessageUtil.createItem(
                unpaidFines.isEmpty() ? Material.GREEN_STAINED_GLASS_PANE : Material.GOLD_INGOT,
                unpaidFines.isEmpty() ? "&aGeen openstaande boetes" : "&6&l💸 Boetes kwijtschelden",
                unpaidFines.isEmpty() ? "&7Deze speler heeft geen openstaande boetes" : "&7Openstaand: &c" + unpaidFines.size() + " boete(s)",
                unpaidFines.isEmpty() ? "" : "&7Dit reset ook de status naar Normaal.",
                "&8────────────────────",
                unpaidFines.isEmpty() ? "" : "&e▶ Klik om alle boetes kwijt te schelden"));

        inventory.setItem(32, MessageUtil.createItem(
                frozen ? Material.LIME_STAINED_GLASS_PANE : Material.CHAIN,
                frozen ? "&a&l🔓 Speler vrijlaten" : "&c&l⛓ Speler vastzetten",
                frozen ? "&7" + target.getName() + " is momenteel vastgezet." : "&7" + target.getName() + " is momenteel vrij.",
                frozen ? "&7Klik om vrij te laten." : "&7Klik om vast te zetten.",
                "&8────────────────────",
                "&e▶ Klik om te wisselen"));

        inventory.setItem(35, MessageUtil.createItem(Material.BARRIER,
                "&c&l✖ Sluiten",
                "&7Sluit dit menu.",
                "&8────────────────────",
                "&e▶ Klik"));
    }

    public static void open(Player viewer, Player target) {
        GemeentePlayerGUI gui = new GemeentePlayerGUI(target);
        viewer.openInventory(gui.inventory);
        viewer.playSound(viewer.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(inventory)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.YELLOW_STAINED_GLASS_PANE) return;
        if (event.getCurrentItem().getType() == Material.PLAYER_HEAD) return;

        if (!target.isOnline()) {
            MessageUtil.sendError(player, target.getName() + " is niet meer online.");
            player.closeInventory();
            return;
        }

        CIVITASRP plugin = CIVITASRP.getInstance();
        RPPlayer rpTarget = plugin.getPlayerManager().getPlayer(target.getUniqueId());
        if (rpTarget == null) return;

        switch (event.getSlot()) {
            case 19 -> {
                Role next = getNextRole(rpTarget.getRole());
                plugin.getPlayerManager().setRole(target.getUniqueId(), next);
                plugin.getItemManager().giveRoleItems(target, next);
                MessageUtil.send(player, ChatColor.GREEN + "✅ Rol van " + target.getName() + " gewijzigd naar: " + next.getPrefix() + " " + next.getDisplayName());
                MessageUtil.send(target, ChatColor.GOLD + "🏛 De gemeente heeft jouw rol gewijzigd naar: " + next.getPrefix() + " " + next.getDisplayName());
                target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                plugin.getScoreboardUtil().update(target);
                open(player, target);
            }
            case 21 -> setStatus(player, target, plugin, PlayerStatus.NORMAAL);
            case 22 -> setStatus(player, target, plugin, PlayerStatus.VERDACHT);
            case 23 -> setStatus(player, target, plugin, PlayerStatus.GEZOCHT);
            case 25 -> {
                plugin.getPlayerManager().addReputation(target.getUniqueId(), 10);
                MessageUtil.send(player, ChatColor.GREEN + "⭐ +10 reputatie gegeven aan " + target.getName() + ".");
                MessageUtil.send(target, ChatColor.GREEN + "⭐ De gemeente heeft je +10 reputatie gegeven!");
                plugin.getScoreboardUtil().update(target);
                open(player, target);
            }
            case 28 -> {
                plugin.getPlayerManager().addReputation(target.getUniqueId(), -10);
                MessageUtil.send(player, ChatColor.RED + "💀 -10 reputatie afgetrokken van " + target.getName() + ".");
                MessageUtil.send(target, ChatColor.RED + "💀 De gemeente heeft je -10 reputatie afgetrokken.");
                plugin.getScoreboardUtil().update(target);
                open(player, target);
            }
            case 30 -> {
                List<Fine> unpaid = plugin.getFineManager().getUnpaidFines(target.getUniqueId());
                if (unpaid.isEmpty()) return;
                plugin.getFineManager().clearFines(target.getUniqueId());
                MessageUtil.send(player, ChatColor.GREEN + "✅ Alle boetes van " + target.getName() + " zijn kwijtgescholden.");
                MessageUtil.send(target, ChatColor.GREEN + "✅ De gemeente heeft al jouw openstaande boetes kwijtgescholden!");
                MessageUtil.send(target, ChatColor.GRAY + "Je status is gereset naar Normaal.");
                target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                plugin.getScoreboardUtil().update(target);
                open(player, target);
            }
            case 32 -> {
                if (plugin.getFrozenPlayers().contains(target.getUniqueId())) {
                    plugin.getFrozenPlayers().remove(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.GREEN + "🔓 " + target.getName() + " is vrijgelaten.");
                    MessageUtil.send(target, ChatColor.GREEN + "🔓 Je bent vrijgelaten door de gemeente.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
                } else {
                    plugin.getFrozenPlayers().add(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.RED + "⛓ " + target.getName() + " is vastgezet.");
                    MessageUtil.send(target, ChatColor.RED + "⛓ Je bent vastgezet door de gemeente.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
                }
                open(player, target);
            }
            case 35 -> player.closeInventory();
        }
    }

    private void setStatus(Player player, Player target, CIVITASRP plugin, PlayerStatus status) {
        RPPlayer rpTarget = plugin.getPlayerManager().getPlayer(target.getUniqueId());
        if (rpTarget == null) return;
        if (rpTarget.getStatus() == status) return;
        plugin.getPlayerManager().setStatus(target.getUniqueId(), status);
        MessageUtil.send(player, ChatColor.GREEN + "✅ Status van " + target.getName() + " gewijzigd naar: " + status.getDisplay() + " " + status.getDisplayName());
        MessageUtil.send(target, ChatColor.GOLD + "🏛 De gemeente heeft jouw status gewijzigd naar: " + status.getDisplay() + " " + status.getDisplayName());
        plugin.getScoreboardUtil().update(target);
        open(player, target);
    }

    private Role getNextRole(Role current) {
        Role[] roles = Role.values();
        return roles[(current.ordinal() + 1) % roles.length];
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
