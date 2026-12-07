package pl.dcplugins.hook;

import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.Nullable;

/**
 * Opcjonalne Nexo: przedmioty Nexo jako ikony w menu ({@code material: "nexo:<id>"}) i id przedmiotów / bloków
 * Nexo w filtrach zadań. Klasy Nexo są dotykane tylko w {@link Bridge} i {@link NexoObjectiveListener}, więc bez
 * Nexo plugin działa normalnie.
 */
public final class NexoHook {

    public static final String PLUGIN_NAME = "Nexo";
    /** Prefiks id Nexo w plikach .yml i w kluczach postępu, np. {@code nexo:ruby}. */
    public static final String PREFIX = "nexo:";

    private final boolean available;

    public NexoHook(PluginManager pluginManager) {
        this.available = pluginManager.isPluginEnabled(PLUGIN_NAME) && classPresent();
    }

    private static boolean classPresent() {
        try {
            Class.forName("com.nexomc.nexo.api.NexoItems");
            return true;
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
    }

    public boolean available() {
        return available;
    }

    /** {@code true}, gdy tekst to id Nexo z prefiksem, np. {@code nexo:ruby}. */
    public static boolean isNexoId(@Nullable String value) {
        return value != null && value.regionMatches(true, 0, PREFIX, 0, PREFIX.length());
    }

    /** Id z prefiksem w jednolitej postaci: prefiks małymi literami, id bez zmian. */
    public static String normalize(String value) {
        return PREFIX + value.substring(PREFIX.length()).trim();
    }

    /** Przedmiot Nexo dla {@code nexo:<id>} albo {@code null} (brak Nexo, przedmioty jeszcze niewczytane, nieznane id). */
    public @Nullable ItemStack item(String prefixedId) {
        if (!available || !isNexoId(prefixedId)) return null;
        try {
            return Bridge.item(prefixedId.substring(PREFIX.length()).trim());
        } catch (RuntimeException | NoClassDefFoundError e) {
            return null;
        }
    }

    /** Id przedmiotu Nexo (bez prefiksu) albo {@code null} (zwykły przedmiot lub brak Nexo). */
    public @Nullable String idOf(@Nullable ItemStack item) {
        if (!available || item == null || item.isEmpty()) return null;
        try {
            return Bridge.idOf(item);
        } catch (RuntimeException | NoClassDefFoundError e) {
            return null;
        }
    }

    /** Id bloku Nexo (bez prefiksu) stojącego w tym miejscu albo {@code null} (zwykły blok lub brak Nexo). */
    public @Nullable String blockId(Block block) {
        if (!available) return null;
        try {
            return Bridge.blockId(block);
        } catch (RuntimeException | NoClassDefFoundError e) {
            return null;
        }
    }

    /** Jedyne miejsce (poza listenerem zdarzeń Nexo), które używa klas Nexo. */
    private static final class Bridge {

        private Bridge() {}

        static @Nullable ItemStack item(String id) {
            var builder = com.nexomc.nexo.api.NexoItems.itemFromId(id);
            return builder == null ? null : builder.build();
        }

        static @Nullable String idOf(ItemStack item) {
            return com.nexomc.nexo.api.NexoItems.idFromItem(item);
        }

        static @Nullable String blockId(Block block) {
            var mechanic = com.nexomc.nexo.api.NexoBlocks.customBlockMechanic(block);
            return mechanic == null ? null : mechanic.getItemID();
        }
    }
}
