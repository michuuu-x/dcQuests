package pl.dcplugins.listener;

import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.ObjectKeys;
import pl.dcplugins.service.PlacedBlockTracker;
import pl.dcplugins.service.QuestService;

/** Cele związane z blokami: BREAK, PLACE, HARVEST_CROP. */
public final class BlockObjectiveListener implements Listener {

    private final QuestService quests;
    private final PlacedBlockTracker placed;
    private final ConfigManager config;
    private final ObjectKeys keys;
    /** Blok Nexo z bieżącego BlockBreakEvent — Nexo usuwa go przed MONITOR, a liczy go zdarzenie Nexo. */
    private @Nullable Block nexoBreak;

    public BlockObjectiveListener(QuestService quests, PlacedBlockTracker placed, ConfigManager config,
                                  ObjectKeys keys) {
        this.quests = quests;
        this.placed = placed;
        this.config = config;
        this.keys = keys;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreakEarly(BlockBreakEvent event) {
        nexoBreak = keys.isNexoBlock(event.getBlock()) ? event.getBlock() : null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.equals(nexoBreak)) {
            nexoBreak = null;
            return;
        }
        String key = block.getType().name();
        BlockData data = block.getBlockData();
        if (data instanceof Ageable crop && isCrop(crop)) {
            if (!config.onlyGrownCrops() || crop.getAge() >= crop.getMaximumAge()) {
                quests.progress(event.getPlayer(), ObjectiveType.HARVEST_CROP, key, 1);
            }
        }
        countBreak(event.getPlayer(), block, key);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();
        if (keys.isNexoBlock(block)) return; // liczy zdarzenie Nexo
        countPlace(event.getPlayer(), block, block.getType().name());
    }

    /** BREAK z ochroną przed niszczeniem własnoręcznie postawionych bloków (także bloków Nexo). */
    public void countBreak(Player player, Block block, String key) {
        boolean playerPlaced = placed.consumePlaced(block);
        if (playerPlaced && !config.countPlacedBlocks()) return;
        quests.progress(player, ObjectiveType.BREAK, key, 1);
    }

    /** PLACE i oznaczenie bloku jako postawionego przez gracza (także bloków Nexo). */
    public void countPlace(Player player, Block block, String key) {
        if (!config.countPlacedBlocks()) placed.markPlaced(block);
        quests.progress(player, ObjectiveType.PLACE, key, 1);
    }

    /** Zbiór PPM, np. słodkie jagody i świecące jagody. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHarvest(PlayerHarvestBlockEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.HARVEST_CROP, event.getHarvestedBlock().getType().name(), 1);
    }

    /** Ageable bez wiku 0 jako dojrzałości (np. trzcina i kaktus też są Ageable, ale ich wiek to nie dojrzałość). */
    private static boolean isCrop(Ageable crop) {
        return switch (crop.getMaterial()) {
            case SUGAR_CANE, CACTUS, BAMBOO, KELP, KELP_PLANT, FIRE, SOUL_FIRE, CHORUS_FLOWER,
                 TWISTING_VINES, WEEPING_VINES, CAVE_VINES, FROSTED_ICE, MANGROVE_PROPAGULE -> false;
            default -> true;
        };
    }
}
