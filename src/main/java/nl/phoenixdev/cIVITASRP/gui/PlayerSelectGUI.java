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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class PlayerSelectGUI implements InventoryHolder {

    private final Inventory inventory;
    private final GUIAction action;
    private final Player opener;
    private final List<Player> players;

    private PlayerSelectGUI(Player opener, GUIAction action) {
        this.opener = opener;
        this.action = action;
        this.players = new ArrayList<>(Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.getUniqueId().equals(opener.getUniqueId()))
                .toList());

        int size = Math.max(9, (int) Math.ceil(players.size() / 9.0) * 9);
        if (size > 54) size = 54;

        this.inventory = Bukkit.createInventory(this, size,
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "Selecteer een speler");
        populate();
    }

    private void populate() {
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, MessageUtil.createFiller());
        }

        CIVITASRP plugin = CIVITASRP.getInstance();

        for (int i = 0; i < players.size() && i < inventory.getSize(); i++) {
            Player target = players.get(i);
            var rpPlayer = plugin.getPlayerManager().getPlayer(target.getUniqueId());
            String role = rpPlayer != null ? rpPlayer.getRole().getDisplayName() : "Onbekend";
            String status = rpPlayer != null ? rpPlayer.getStatus().getDisplayName() : "Onbekend";

            org.bukkit.inventory.ItemStack skull = new org.bukkit.inventory.ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) skull.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(target);
                meta.setDisplayName(ChatColor.YELLOW + target.getName());
                meta.setLore(java.util.List.of(
                        ChatColor.GRAY + "Rol: " + ChatColor.WHITE + role,
                        ChatColor.GRAY + "Status: " + ChatColor.WHITE + status,
                        "",
                        ChatColor.GREEN + "Klik om te selecteren"
                ));
                skull.setItemMeta(meta);
            }
            inventory.setItem(i, skull);
        }

        if (players.isEmpty()) {
            inventory.setItem(13, MessageUtil.createItem(Material.BARRIER,
                    "&cGeen spelers online",
                    "&7Er zijn geen andere spelers online"));
        }
    }

    public static void open(Player opener, GUIAction action) {
        PlayerSelectGUI gui = new PlayerSelectGUI(opener, action);
        opener.openInventory(gui.inventory);
        opener.playSound(opener.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() != Material.PLAYER_HEAD) return;

        int slot = event.getSlot();
        if (slot >= players.size()) return;

        Player target = players.get(slot);
        if (!target.isOnline()) {
            MessageUtil.sendError(player, target.getName() + " is niet meer online.");
            return;
        }

        player.closeInventory();
        CIVITASRP plugin = CIVITASRP.getInstance();

        switch (action) {
            case FINE_PLAYER -> FineSelectGUI.open(player, target);
            case CHECK_PLAYER -> PlayerInfoGUI.open(player, target);
            case FREEZE_PLAYER -> {
                if (plugin.getFrozenPlayers().contains(target.getUniqueId())) {
                    plugin.getFrozenPlayers().remove(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.GREEN + target.getName() + " is vrijgelaten.");
                    MessageUtil.send(target, ChatColor.GREEN + "Je bent vrijgelaten door de politie.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
                } else {
                    plugin.getFrozenPlayers().add(target.getUniqueId());
                    MessageUtil.send(player, ChatColor.RED + target.getName() + " is vastgezet.");
                    MessageUtil.send(target, ChatColor.RED + "Je bent vastgezet door de politie. Wacht op vrijlating.");
                    target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
                }
            }
            case EMS_HEAL -> {
                target.setHealth(target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
                target.setFoodLevel(20);
                target.setSaturation(20.0f);
                target.getWorld().spawnParticle(org.bukkit.Particle.HEART, target.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5);
                target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                MessageUtil.send(player, ChatColor.GREEN + "Je hebt " + target.getName() + " genezen!");
                MessageUtil.send(target, ChatColor.GREEN + "Je bent genezen door " + player.getName() + "!");
                plugin.getPlayerManager().addReputation(player.getUniqueId(), 3);
            }
            case EMS_REVIVE -> {
                target.setHealth(target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
                target.setFoodLevel(20);
                target.setSaturation(20.0f);
                target.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.REGENERATION, 100, 1));
                target.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.ABSORPTION, 200, 0));
                target.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING,
                        target.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5);
                target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
                MessageUtil.send(player, ChatColor.GREEN + "Je hebt " + target.getName() + " gereanimeerd!");
                MessageUtil.send(target, ChatColor.GREEN + "Je bent gereanimeerd door " + player.getName() + "!");
                plugin.getPlayerManager().addReputation(player.getUniqueId(), 5);
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
