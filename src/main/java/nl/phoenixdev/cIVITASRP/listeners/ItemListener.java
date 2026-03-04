package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.gui.IdKaartGUI;
import nl.phoenixdev.cIVITASRP.gui.PhoneGUI;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;
import nl.phoenixdev.cIVITASRP.util.ItemManager;
import nl.phoenixdev.cIVITASRP.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class ItemListener implements Listener {

    private final CIVITASRP plugin;

    public ItemListener(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String type = plugin.getItemManager().getItemType(item);
        if (type == null) return;

        event.setCancelled(true);

        switch (type) {
            case ItemManager.TELEFOON     -> PhoneGUI.open(player);
            case ItemManager.ID_KAART     -> IdKaartGUI.open(player);
            case ItemManager.POLITIEBADGE -> showBadge(player);
            case ItemManager.MEGAFOON     -> useMegafoon(player);
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String type = plugin.getItemManager().getItemType(item);
        if (type == null) return;

        Entity clicked = event.getRightClicked();
        if (!(clicked instanceof Player target)) return;

        event.setCancelled(true);

        if (ItemManager.MEDKIT.equals(type)) {
            useMedkit(player, target);
        }
    }

    @EventHandler
    public void onAttackWithCuffs(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player cop)) return;
        if (!(event.getEntity() instanceof Player target)) return;

        ItemStack item = cop.getInventory().getItemInMainHand();
        if (!plugin.getItemManager().isCustomItem(item, ItemManager.HANDBOEIEN)) return;

        event.setCancelled(true);

        if (plugin.getDownedPlayers().contains(cop.getUniqueId())) return;

        toggleFreeze(cop, target);
    }

    private void useMegafoon(Player player) {
        RPPlayer rp = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        if (rp == null || rp.getRole() != Role.GEMEENTE) {
            MessageUtil.sendError(player, "Je bent geen gemeentelid!");
            return;
        }
        plugin.getAnnounceMode().add(player.getUniqueId());
        MessageUtil.send(player, ChatColor.GOLD + "📢 Typ je aankondiging in de chat. Typ " + ChatColor.YELLOW + "cancel " + ChatColor.GOLD + "om te annuleren.");
        player.playSound(player.getLocation(), Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
    }

    private void showBadge(Player player) {
        RPPlayer rp = plugin.getPlayerManager().getPlayer(player.getUniqueId());
        String roleDisplay = rp != null ? rp.getRole().getPrefix() + " " + rp.getRole().getDisplayName() : "Burger";

        for (Player nearby : player.getWorld().getPlayers()) {
            if (nearby.getLocation().distance(player.getLocation()) <= 10) {
                nearby.sendMessage("");
                nearby.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                nearby.sendMessage(ChatColor.BLUE + "" + ChatColor.BOLD + "  👮 Politiebadge");
                nearby.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                nearby.sendMessage(ChatColor.GRAY + "  Agent:  " + ChatColor.WHITE + player.getName());
                nearby.sendMessage(ChatColor.GRAY + "  Functie: " + ChatColor.WHITE + roleDisplay);
                nearby.sendMessage(ChatColor.GRAY + "  Dienst:  " + ChatColor.GREEN + "Actief");
                nearby.sendMessage(ChatColor.DARK_GRAY + "━━━━━━━━━━━━━━━━━━━━━");
                nearby.sendMessage("");
            }
        }
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 1.0f, 1.0f);
    }

    private void useMedkit(Player ems, Player target) {
        RPPlayer rp = plugin.getPlayerManager().getPlayer(ems.getUniqueId());
        if (rp == null || rp.getRole() != Role.AMBULANCE) {
            MessageUtil.sendError(ems, "Je bent geen ambulancemedewerker!");
            return;
        }

        if (plugin.getDownedPlayers().contains(target.getUniqueId())) {
            var deathLoc = plugin.getDeathLocations().get(target.getUniqueId());
            if (deathLoc != null && ems.getLocation().distance(deathLoc) > 5) {
                MessageUtil.sendError(ems, "Je moet naast het lichaam staan om te reanimeren! (" + (int) ems.getLocation().distance(deathLoc) + " blokken weg)");
                return;
            }
            plugin.getDownedPlayers().remove(target.getUniqueId());
            plugin.getDeathLocations().remove(target.getUniqueId());
            target.setGameMode(org.bukkit.GameMode.SURVIVAL);
            target.setHealth(target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
            target.setFoodLevel(20);
            target.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, target.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5);
            target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
            MessageUtil.send(ems, ChatColor.GREEN + "✅ Je hebt " + target.getName() + " gereanimeerd met de medkit!");
            MessageUtil.send(target, ChatColor.GREEN + "✅ Je bent gereanimeerd door EMS (" + ems.getName() + ")!");
            plugin.getPlayerManager().addReputation(ems.getUniqueId(), 5);
        } else {
            double maxHp = target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
            double newHp = Math.min(target.getHealth() + 6.0, maxHp);
            target.setHealth(newHp);
            target.getWorld().spawnParticle(org.bukkit.Particle.HEART, target.getLocation().add(0, 1, 0), 5, 0.3, 0.3, 0.3);
            target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);
            MessageUtil.send(ems, ChatColor.GREEN + "❤ Je hebt " + target.getName() + " behandeld.");
            MessageUtil.send(target, ChatColor.GREEN + "❤ Je bent behandeld door EMS (" + ems.getName() + ").");
            plugin.getPlayerManager().addReputation(ems.getUniqueId(), 2);
        }
    }

    private void toggleFreeze(Player cop, Player target) {
        RPPlayer rp = plugin.getPlayerManager().getPlayer(cop.getUniqueId());
        if (rp == null || rp.getRole() != Role.POLITIE) {
            MessageUtil.sendError(cop, "Je bent geen politieagent!");
            return;
        }
        if (cop.getLocation().distance(target.getLocation()) > 5) {
            MessageUtil.sendError(cop, "Je moet dichterbij staan! (" + (int) cop.getLocation().distance(target.getLocation()) + " blokken weg)");
            return;
        }

        if (plugin.getFrozenPlayers().contains(target.getUniqueId())) {
            plugin.getFrozenPlayers().remove(target.getUniqueId());
            MessageUtil.send(cop, ChatColor.GREEN + "✅ " + target.getName() + " is vrijgelaten.");
            MessageUtil.send(target, ChatColor.GREEN + "✅ Je bent vrijgelaten door de politie.");
            target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
        } else {
            plugin.getFrozenPlayers().add(target.getUniqueId());
            MessageUtil.send(cop, ChatColor.RED + "⛓ " + target.getName() + " is vastgezet.");
            MessageUtil.send(target, ChatColor.RED + "⛓ Je bent vastgezet door de politie.");
            target.playSound(target.getLocation(), Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
        }
    }
}
