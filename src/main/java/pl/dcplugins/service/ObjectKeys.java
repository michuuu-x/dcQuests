package pl.dcplugins.service;

import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.hook.NexoHook;

/**
 * Klucz przedmiotu / bloku porównywany z filtrem zadania: {@code nexo:<id>} dla przedmiotów i bloków Nexo,
 * w pozostałych przypadkach nazwa materiału (np. {@code DIAMOND}).
 */
public final class ObjectKeys {

    private final NexoHook nexo;

    public ObjectKeys(NexoHook nexo) {
        this.nexo = nexo;
    }

    public @Nullable String item(@Nullable ItemStack item) {
        if (item == null) return null;
        String id = nexo.idOf(item);
        return id != null ? NexoHook.PREFIX + id : item.getType().name();
    }

    public String block(Block block) {
        String id = nexo.blockId(block);
        return id != null ? NexoHook.PREFIX + id : block.getType().name();
    }

    /** {@code true}, gdy w tym miejscu stoi blok Nexo (jego zniszczenie i postawienie obsługują zdarzenia Nexo). */
    public boolean isNexoBlock(Block block) {
        return nexo.blockId(block) != null;
    }
}
