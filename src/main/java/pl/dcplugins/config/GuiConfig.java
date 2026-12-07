package pl.dcplugins.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.model.Icon;
import pl.dcplugins.util.PluginLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Wygląd menu: każde menu ma własny plik {@code menus/<nazwa>.yml}, a ustawienia wspólne są w {@code menus/global.yml}.
 * Ścieżki w kodzie mają postać {@code <menu>.<klucz>} — pierwszy człon wskazuje plik menu; ścieżki bez pliku menu
 * (np. {@code filler.material}) trafiają do global.yml.
 */
public final class GuiConfig {

    private static final String FOLDER = "menus";
    private static final String GLOBAL = "global";
    private static final int ROW = 9;
    private static final String FALLBACK_MATERIAL = "BLACK_STAINED_GLASS_PANE";

    /** Pliki menu w folderze menus/ (bez global.yml). */
    private static final List<String> MENUS = List.of("main", "category", "active");

    /** Przycisk menu: slot, wygląd, nazwa, lore i dźwięk kliknięcia ({@code null} = domyślny). */
    public record Button(int slot, Icon icon, String name, List<String> lore, @Nullable String sound) {}

    /** Dekoracja: przedmiot bez akcji w kilku slotach. */
    public record Decoration(Icon icon, String name, List<String> lore, List<Integer> slots) {}

    /** Plik i ścieżka w nim, do których prowadzi ścieżka {@code <menu>.<klucz>}. */
    private record Target(String file, ConfigurationSection section, String path) {}

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private final Map<String, YamlConfiguration> files = new LinkedHashMap<>();
    private YamlConfiguration global;
    private List<ItemFlag> defaultFlags = List.of();
    private Icon filler;
    // Przyciski czytane raz na przeładowanie (ostrzeżenia o błędach nie powtarzają się przy każdym otwarciu menu)
    private final Map<String, Optional<Button>> buttons = new HashMap<>();
    private final Map<String, List<Decoration>> decorations = new HashMap<>();

    public GuiConfig(JavaPlugin plugin, PluginLogger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }

    public void load() {
        files.clear();
        buttons.clear();
        decorations.clear();
        global = YamlFiles.load(plugin, logger, resource(GLOBAL), GuiConfig::migrate);
        for (String menu : MENUS) {
            files.put(menu, YamlFiles.load(plugin, logger, resource(menu), GuiConfig::migrate,
                    "decorations", "chain-slots"));
        }
        defaultFlags = Icons.parseFlags(global.getStringList("default-item-flags"),
                resource(GLOBAL) + " default-item-flags", logger);
        ConfigurationSection fillerSection = global.getConfigurationSection("filler");
        filler = fillerSection == null ? new Icon(FALLBACK_MATERIAL, null, -1, null)
                : Icons.read(fillerSection, FALLBACK_MATERIAL, resource(GLOBAL) + " filler", logger);
    }

    /** v1 → v2: szare wypełnienie zmienione na czarne, łańcuchy usunięte z dekoracji. */
    private static void migrate(YamlConfiguration config, int fromVersion) {
        if (fromVersion >= 2) return;
        if ("GRAY_STAINED_GLASS_PANE".equalsIgnoreCase(config.getString("filler.material"))) {
            config.set("filler.material", "BLACK_STAINED_GLASS_PANE");
        }
        ConfigurationSection decorations = config.getConfigurationSection("decorations");
        if (decorations == null) return;
        for (String key : decorations.getKeys(false)) {
            if ("IRON_CHAIN".equalsIgnoreCase(decorations.getString(key + ".material"))) {
                decorations.set(key, null);
            }
        }
    }

    private static String resource(String name) {
        return FOLDER + "/" + name + ".yml";
    }

    // --- odczyt ---

    private Target resolve(String path) {
        int dot = path.indexOf('.');
        String head = dot < 0 ? path : path.substring(0, dot);
        YamlConfiguration file = files.get(head);
        if (file != null) return new Target(head, file, dot < 0 ? "" : path.substring(dot + 1));
        return new Target(GLOBAL, global, path);
    }

    private @Nullable ConfigurationSection section(String path) {
        Target target = resolve(path);
        return target.path().isEmpty() ? target.section() : target.section().getConfigurationSection(target.path());
    }

    public String string(String path, String fallback) {
        Target target = resolve(path);
        return target.section().getString(target.path(), fallback);
    }

    public List<String> lines(String path) {
        Target target = resolve(path);
        return target.section().getStringList(target.path());
    }

    public int intValue(String path, int fallback) {
        Target target = resolve(path);
        return target.section().getInt(target.path(), fallback);
    }

    /** Klucze podsekcji {@code path} (kolejność z pliku); pusta lista, gdy sekcji nie ma. */
    public List<String> keys(String path) {
        ConfigurationSection section = section(path);
        return section == null ? List.of() : List.copyOf(section.getKeys(false));
    }

    public String title(String menu) {
        return string(menu + ".title", "");
    }

    public int size(String menu) {
        return Math.max(1, Math.min(6, intValue(menu + ".rows", 6))) * ROW;
    }

    /** Sloty z listy (numery albo zakresy {@code "od-do"}), tylko mieszczące się w menu. */
    public List<Integer> slots(String menu, String key) {
        int size = size(menu);
        List<Integer> result = new ArrayList<>();
        Target target = resolve(menu + "." + key);
        for (Object entry : target.section().getList(target.path(), List.of())) {
            parseSlots(String.valueOf(entry), result, resource(target.file()) + " " + target.path());
        }
        return result.stream().filter(s -> s >= 0 && s < size).distinct().toList();
    }

    /**
     * Grupy slotów: lista, w której każdy wpis to jedna grupa (np. {@code "9-12"} albo {@code [9, 10, 11, 12]}).
     * Sloty spoza menu są pomijane, puste grupy też.
     */
    public List<List<Integer>> slotGroups(String menu, String key) {
        int size = size(menu);
        List<List<Integer>> result = new ArrayList<>();
        Target target = resolve(menu + "." + key);
        String where = resource(target.file()) + " " + target.path();
        for (Object entry : target.section().getList(target.path(), List.of())) {
            List<Integer> group = new ArrayList<>();
            if (entry instanceof List<?> list) {
                for (Object value : list) parseSlots(String.valueOf(value), group, where);
            } else {
                parseSlots(String.valueOf(entry), group, where);
            }
            List<Integer> valid = group.stream().filter(s -> s >= 0 && s < size).distinct().toList();
            if (!valid.isEmpty()) result.add(valid);
        }
        return result;
    }

    private void parseSlots(String text, List<Integer> out, String where) {
        String value = text.trim();
        try {
            int dash = value.indexOf('-', 1);
            if (dash < 0) {
                out.add(Integer.parseInt(value));
                return;
            }
            int from = Integer.parseInt(value.substring(0, dash).trim());
            int to = Integer.parseInt(value.substring(dash + 1).trim());
            for (int slot = Math.min(from, to); slot <= Math.max(from, to); slot++) out.add(slot);
        } catch (NumberFormatException e) {
            logger.warn(where + ": nieprawidłowy slot " + text);
        }
    }

    /** Przycisk z sekcji {@code path} albo {@code null}, gdy go nie ma. Materiał bez klucza = podaje go kod. */
    public @Nullable Button button(String path) {
        return buttons.computeIfAbsent(path, p -> {
            ConfigurationSection section = section(p);
            if (section == null) return Optional.empty();
            return Optional.of(new Button(section.getInt("slot", -1), Icons.read(section, null, where(p), logger),
                    section.getString("name", ""), section.getStringList("lore"), section.getString("sound")));
        }).orElse(null);
    }

    /** Dekoracje z sekcji {@code decorations} pliku menu. */
    public List<Decoration> decorations(String menu) {
        return decorations.computeIfAbsent(menu, m -> {
            List<Decoration> result = new ArrayList<>();
            for (String key : keys(m + ".decorations")) {
                ConfigurationSection section = section(m + ".decorations." + key);
                if (section == null) continue;
                String path = m + ".decorations." + key;
                List<Integer> slots = slots(m, "decorations." + key + ".slots");
                if (section.isInt("slot")) slots = List.of(section.getInt("slot"));
                result.add(new Decoration(Icons.read(section, FALLBACK_MATERIAL, where(path), logger),
                        section.getString("name", " "), section.getStringList("lore"), slots));
            }
            return List.copyOf(result);
        });
    }

    /** Opis miejsca do ostrzeżeń, np. {@code menus/orders.yml items.search}. */
    private String where(String path) {
        Target target = resolve(path);
        return resource(target.file()) + " " + target.path();
    }

    /** Flagi dla przycisków bez własnej listy {@code item-flags}. */
    public List<ItemFlag> defaultFlags() {
        return defaultFlags;
    }

    public boolean fillerEnabled() {
        return global.getBoolean("filler.enabled", true);
    }

    public Icon filler() {
        return filler;
    }
}
