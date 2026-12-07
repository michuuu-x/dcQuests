package pl.dcplugins.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.hook.NexoHook;
import pl.dcplugins.model.Icon;
import pl.dcplugins.util.PluginLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Odczyt {@link Icon} (material, head, custom-model-data, item-flags) z sekcji przycisku w plikach .yml. */
public final class Icons {

    private static final String HEAD_MATERIAL = "PLAYER_HEAD";

    private Icons() {}

    /**
     * @param fallback materiał, gdy klucza {@code material} nie ma albo jest błędny ({@code null} = materiał poda kod)
     * @param where    opis miejsca do ostrzeżeń, np. {@code menus/orders.yml items.search}
     */
    public static Icon read(ConfigurationSection section, @Nullable String fallback, String where, PluginLogger logger) {
        String head = blank(section.getString("head"));
        String material = blank(section.getString("material"));
        if (material == null) material = head != null ? HEAD_MATERIAL : fallback;
        if (NexoHook.isNexoId(material)) {
            // Przedmioty Nexo wczytują się asynchronicznie — id sprawdza dopiero budowanie przedmiotu w menu
            material = NexoHook.normalize(material);
        } else if (material != null) {
            Material type = Material.matchMaterial(material);
            if (type == null || !type.isItem()) {
                logger.warn(where + ".material: nieznany materiał " + material + ", użyto " + fallback);
                material = fallback;
            }
        }
        return new Icon(material, head, section.getInt("custom-model-data", -1), flags(section, where, logger));
    }

    /** Flagi z listy {@code item-flags}; {@code null}, gdy klucza nie ma (wtedy obowiązują domyślne). */
    private static @Nullable List<ItemFlag> flags(ConfigurationSection section, String where, PluginLogger logger) {
        if (!section.isList("item-flags")) return null;
        return parseFlags(section.getStringList("item-flags"), where + ".item-flags", logger);
    }

    public static List<ItemFlag> parseFlags(List<String> names, String where, PluginLogger logger) {
        List<ItemFlag> flags = new ArrayList<>();
        for (String name : names) {
            try {
                flags.add(ItemFlag.valueOf(name.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                logger.warn(where + ": nieznana flaga " + name);
            }
        }
        return List.copyOf(flags);
    }

    private static @Nullable String blank(@Nullable String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
