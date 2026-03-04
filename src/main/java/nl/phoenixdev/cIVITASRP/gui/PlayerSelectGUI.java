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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class PlayerSelectGUI implements InventoryHolder {

    private final Inventory inventory;
    private final GUIAction action;
    private final List<Player> players;
    private final List<Integer> contentSlots = new ArrayList<>();

    private PlayerSelectGUI(Player opener, GUIAction action) {
        this.action = action;
        this.players = new ArrayList<>(Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.getUniqueId().equals(opener.getUniqueId()))
                .toList());

        int rows = players.isEmpty() ? 3 : Math.min(6, Math.max(3, (int) Math.ceil(players.size() / 7.0) + 2));
        this.inventory = Bukkit.createInventory(this, rows * 9,
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "👤 Selecteer een speler");
        populate();
    }

    private void populate() {
        int size = inventory.getSize();
        int rows = size / 9;

        ItemStack border = MessageUtil.createItem(Material.CYAN_STAINED_GLASS_PANE, "&b ");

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

        CIVITASRP plugin = CIVITASRP.getInstance();

        if (players.isEmpty()) {
            int center = size / 2;
            inventory.setItem(center, MessageUtil.createItem(Material.BARRIER,
                    "&cGeen spelers online",
                    "&7Er zijn geen andere spelers online"));
            return;
        }

        for (int i = 0; i < players.size() && i < contentSlots.size(); i++) {
            Player target = players.get(i);
            var rpPlayer = plugin.getPlayerManager().getPlayer(target.getUniqueId());
            String role = rpPlayer != null ? rpPlayer.getRole().getPrefix() + " " + rpPlayer.getRole().getDisplayName() : "Onbekend";
            String status = rpPlayer != null ? rpPlayer.getStatus().getDisplay() + " " + rpPlayer.getStatus().getDisplayName() : "Onbekend";
            boolean frozen = plugin.getFrozenPlayers().contains(target.getUniqueId());

            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) skull.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(target);
                meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + target.getName());
                meta.setLore(List.of(
                        ChatColor.GRAY + "Rol: " + ChatColor.WHITE + role,
                        ChatColor.GRAY + "Status: " + ChatColor.WHITE + status,
                        frozen ? ChatColor.RED + "⛓ Vastgezet" : ChatColor.GREEN + "✅ Vrij",
                        "",
                        ChatColor.GREEN + "▶ Klik om te selecteren"
                ));
                skull.setItemMeta(meta);
            }
            inventory.setItem(contentSlots.get(i), skull);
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
        int index = contentSlots.indexOf(slot);
        if (index < 0 || index >= players.size()) return;

        Player target = players.get(index);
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
            case GEMEENTE_MANAGE_PLAYER -> GemeentePlayerGUI.open(player, target);
            case EMS_HEAL -> {
                boolean wasDownedHeal = plugin.getDownedPlayers().contains(target.getUniqueId());
                if (wasDownedHeal) {
                    var deathLoc = plugin.getDeathLocations().get(target.getUniqueId());
                    if (deathLoc != null && player.getLocation().distance(deathLoc) > 5) {
                        MessageUtil.sendError(player, "Je moet bij het lichaam zijn om te kunnen genezen! (" + (int) player.getLocation().distance(deathLoc) + " blokken weg)");
                        return;
                    }
                }
                plugin.getDownedPlayers().remove(target.getUniqueId());
                plugin.getDeathLocations().remove(target.getUniqueId());
                if (wasDownedHeal) {
                    target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                }
                target.setHealth(target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
                target.setFoodLevel(20);
                target.setSaturation(20.0f);
                target.getWorld().spawnParticle(org.bukkit.Particle.HEART, target.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5);
                target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                MessageUtil.send(player, ChatColor.GREEN + "Je hebt " + target.getName() + " genezen!");
                MessageUtil.send(target, wasDownedHeal
                        ? ChatColor.GREEN + "✅ Je bent gereanimeerd door EMS (" + player.getName() + ")! Je kunt weer spelen."
                        : ChatColor.GREEN + "Je bent genezen door " + player.getName() + "!");
                plugin.getPlayerManager().addReputation(player.getUniqueId(), wasDownedHeal ? 5 : 3);
            }
            case EMS_REVIVE -> {
                boolean wasDownedRevive = plugin.getDownedPlayers().contains(target.getUniqueId());
                if (wasDownedRevive) {
                    var deathLoc = plugin.getDeathLocations().get(target.getUniqueId());
                    if (deathLoc != null && player.getLocation().distance(deathLoc) > 5) {
                        MessageUtil.sendError(player, "Je moet bij het lichaam zijn om te kunnen reanimeren! (" + (int) player.getLocation().distance(deathLoc) + " blokken weg)");
                        return;
                    }
                }
                plugin.getDownedPlayers().remove(target.getUniqueId());
                plugin.getDeathLocations().remove(target.getUniqueId());
                if (wasDownedRevive) {
                    target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                }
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
                MessageUtil.send(target, ChatColor.GREEN + "✅ Je bent gereanimeerd door EMS (" + player.getName() + ")! Je kunt weer spelen.");
                plugin.getPlayerManager().addReputation(player.getUniqueId(), 5);
            }
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
