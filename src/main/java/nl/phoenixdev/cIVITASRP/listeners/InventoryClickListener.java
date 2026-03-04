package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.gui.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;

public class InventoryClickListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof PolitieGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof EmsGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof CivitasGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof RolGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof MeldingenGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof PlayerSelectGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof FineSelectGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof BoeteGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof PlayerInfoGUI gui) {
            gui.handleClick(event);
        }
    }
}
