package pl.dcplugins.hook;

import com.nexomc.nexo.api.events.custom_block.NexoBlockBreakEvent;
import com.nexomc.nexo.api.events.custom_block.NexoBlockPlaceEvent;
import com.nexomc.nexo.api.events.furniture.NexoFurnitureBreakEvent;
import com.nexomc.nexo.api.events.furniture.NexoFurniturePlaceEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.listener.BlockObjectiveListener;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.QuestService;

/**
 * BREAK / PLACE dla bloków i mebli Nexo (klucz {@code nexo:<id>}). Rejestrowany tylko, gdy Nexo jest włączone —
 * zwykłe zdarzenia bloków pomijają bloki Nexo, więc nic nie liczy się podwójnie.
 */
public final class NexoObjectiveListener implements Listener {

    private final QuestService quests;
    private final BlockObjectiveListener blocks;
    private final ConfigManager config;
    /** Znacznik mebla postawionego przez gracza (w danych encji mebla). */
    private final NamespacedKey placedKey;

    public NexoObjectiveListener(JavaPlugin plugin, QuestService quests, BlockObjectiveListener blocks,
                                 ConfigManager config) {
        this.quests = quests;
        this.blocks = blocks;
        this.config = config;
        this.placedKey = new NamespacedKey(plugin, "placed");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(NexoBlockBreakEvent event) {
        blocks.countBreak(event.getPlayer(), event.getBlock(), key(event.getMechanic().getItemID()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(NexoBlockPlaceEvent event) {
        blocks.countPlace(event.getPlayer(), event.getBlock(), key(event.getMechanic().getItemID()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFurnitureBreak(NexoFurnitureBreakEvent event) {
        PersistentDataContainer pdc = event.getBaseEntity().getPersistentDataContainer();
        if (pdc.has(placedKey, PersistentDataType.BYTE) && !config.countPlacedBlocks()) return;
        quests.progress(event.getPlayer(), ObjectiveType.BREAK, key(event.getMechanic().getItemID()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFurniturePlace(NexoFurniturePlaceEvent event) {
        event.getBaseEntity().getPersistentDataContainer().set(placedKey, PersistentDataType.BYTE, (byte) 1);
        quests.progress(event.getPlayer(), ObjectiveType.PLACE, key(event.getMechanic().getItemID()), 1);
    }

    private static String key(String itemId) {
        return NexoHook.PREFIX + itemId;
    }
}
