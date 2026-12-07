package pl.dcplugins.service;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Zapamiętuje bloki postawione przez graczy (w danych chunka, przetrwa restart), żeby zniszczenie własnoręcznie
 * postawionego bloku nie liczyło się do zadań BREAK (ochrona przed stawianiem i niszczeniem w kółko).
 */
public final class PlacedBlockTracker {

    private final JavaPlugin plugin;

    public PlacedBlockTracker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void markPlaced(Block block) {
        block.getChunk().getPersistentDataContainer().set(key(block), PersistentDataType.BYTE, (byte) 1);
    }

    /** Sprawdza, czy blok postawił gracz, i od razu o nim zapomina (blok jest niszczony). */
    public boolean consumePlaced(Block block) {
        PersistentDataContainer pdc = block.getChunk().getPersistentDataContainer();
        NamespacedKey key = key(block);
        if (!pdc.has(key, PersistentDataType.BYTE)) return false;
        pdc.remove(key);
        return true;
    }

    private NamespacedKey key(Block block) {
        // Współrzędne w obrębie chunka: x i z 0-15, y może być ujemne
        return new NamespacedKey(plugin, "p" + (block.getX() & 15) + "_" + block.getY() + "_" + (block.getZ() & 15));
    }
}
