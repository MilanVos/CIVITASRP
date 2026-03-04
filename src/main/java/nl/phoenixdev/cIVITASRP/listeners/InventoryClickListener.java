package nl.phoenixdev.cIVITASRP.listeners;

import nl.phoenixdev.cIVITASRP.gui.BoeteGUI;
import nl.phoenixdev.cIVITASRP.gui.CivitasGUI;
import nl.phoenixdev.cIVITASRP.gui.EmsGUI;
import nl.phoenixdev.cIVITASRP.gui.FineSelectGUI;
import nl.phoenixdev.cIVITASRP.gui.GemeenteGUI;
import nl.phoenixdev.cIVITASRP.gui.GemeentePlayerGUI;
import nl.phoenixdev.cIVITASRP.gui.IdKaartGUI;
import nl.phoenixdev.cIVITASRP.gui.MeldingenGUI;
import nl.phoenixdev.cIVITASRP.gui.PhoneGUI;
import nl.phoenixdev.cIVITASRP.gui.PlayerInfoGUI;
import nl.phoenixdev.cIVITASRP.gui.PlayerSelectGUI;
import nl.phoenixdev.cIVITASRP.gui.PolitieGUI;
import nl.phoenixdev.cIVITASRP.gui.RolGUI;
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
        } else if (holder instanceof GemeenteGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof GemeentePlayerGUI gui) {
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
        } else if (holder instanceof PhoneGUI gui) {
            gui.handleClick(event);
        } else if (holder instanceof IdKaartGUI gui) {
            gui.handleClick(event);
        }
    }
}
