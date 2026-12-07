package pl.dcplugins.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.gui.Menu;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Blokuje przenoszenie przedmiotów w menu pluginu, przekazuje kliknięcia do menu
 * i pilnuje odstępu między kliknięciami ({@code orders.click-cooldown-ms}).
 */
public final class MenuListener implements Listener {

    private final ConfigManager config;
    private final Map<UUID, Long> lastClick = new HashMap<>();

    public MenuListener(ConfigManager config) {
        this.config = config;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof Menu menu)) return;
        event.setCancelled(true);
        Inventory clicked = event.getClickedInventory();
        if (clicked == null) return; // kliknięcie poza oknem

        long now = System.currentTimeMillis();
        Long last = lastClick.put(event.getWhoClicked().getUniqueId(), now);
        if (last != null && now - last < config.clickCooldownMs()) return;

        if (clicked.equals(top)) {
            menu.onClick(event.getSlot(), event.getClick());
        } else {
            menu.onBottomClick(event.getSlot(), event.getClick()); // ekwipunek gracza pod menu
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Menu) event.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastClick.remove(event.getPlayer().getUniqueId());
    }
}
