package pl.dcplugins.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.util.PluginLogger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ładuje pliki YAML z folderu pluginu i automatycznie je migruje:
 * uruchamia migrację dla starszej wersji, dopisuje brakujące klucze (z komentarzami)
 * z domyślnego pliku w jarze i ustawia aktualny {@code version}.
 */
public final class YamlFiles {

    /** Migracja wywoływana, gdy plik ma wersję niższą niż domyślny plik w jarze. */
    @FunctionalInterface
    public interface Migration {
        void migrate(YamlConfiguration config, int fromVersion);
    }

    private YamlFiles() {}

    /**
     * @param freeSections sekcje, w których gracz sam dodaje i usuwa wpisy (np. lista kategorii) — gdy sekcja
     *                     istnieje, brakujące w niej wpisy NIE są dopisywane z domyślnego pliku
     */
    public static YamlConfiguration load(JavaPlugin plugin, PluginLogger logger, String resource,
                                         @Nullable Migration migration, String... freeSections) {
        File file = new File(plugin.getDataFolder(), resource);
        if (!file.exists()) {
            plugin.saveResource(resource, false);
        }
        YamlConfiguration defaults = bundled(plugin, logger, resource);
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            // Nie migrujemy ani nie zapisujemy zepsutego pliku — inaczej ustawienia użytkownika zostałyby nadpisane.
            logger.warn("Błąd składni w " + resource + " — plik NIE został zmieniony, używam wartości domyślnych do czasu poprawki: "
                    + e.getMessage());
            return defaults != null ? defaults : config;
        }
        if (defaults == null) return config;

        boolean changed = false;
        int currentVersion = defaults.getInt("version", 1);
        int fileVersion = config.getInt("version", 0);
        if (fileVersion < currentVersion) {
            if (migration != null) migration.migrate(config, fileVersion);
            logger.info("Migracja " + resource + " z wersji " + fileVersion + " do " + currentVersion + ".");
            changed = true;
        }

        changed |= addMissingKeys(config, defaults, logger, resource, freeSections);

        if (fileVersion < currentVersion) {
            config.set("version", currentVersion);
        }
        if (changed) {
            try {
                config.save(file);
            } catch (IOException e) {
                logger.warn("Nie udało się zapisać " + resource + ": " + e.getMessage());
            }
        }
        return config;
    }

    private static boolean addMissingKeys(YamlConfiguration config, YamlConfiguration defaults,
                                          PluginLogger logger, String resource, String[] freeSections) {
        List<String> addedSections = new ArrayList<>();
        boolean changed = false;
        for (String key : defaults.getKeys(true)) {
            if (config.contains(key) || blockedByValue(config, key) || inFreeSection(config, key, freeSections)) continue;
            if (defaults.isConfigurationSection(key)) {
                addedSections.add(key);
                continue;
            }
            config.set(key, defaults.get(key));
            config.setComments(key, defaults.getComments(key));
            config.setInlineComments(key, defaults.getInlineComments(key));
            logger.debug("Dodano brakujący klucz " + resource + ": " + key);
            changed = true;
        }
        for (String section : addedSections) {
            if (config.contains(section)) config.setComments(section, defaults.getComments(section));
        }
        return changed;
    }

    private static boolean inFreeSection(YamlConfiguration config, String key, String[] freeSections) {
        for (String section : freeSections) {
            if (key.startsWith(section + ".") && config.contains(section)) return true;
        }
        return false;
    }

    /** Nie nadpisuj wartości użytkownika, gdy rodzic klucza jest u niego zwykłą wartością (np. wiadomość jako string). */
    private static boolean blockedByValue(YamlConfiguration config, String key) {
        int dot = key.lastIndexOf('.');
        while (dot > 0) {
            String parent = key.substring(0, dot);
            if (config.contains(parent) && !config.isConfigurationSection(parent)) return true;
            dot = parent.lastIndexOf('.');
        }
        return false;
    }

    private static @Nullable YamlConfiguration bundled(JavaPlugin plugin, PluginLogger logger, String resource) {
        InputStream stream = plugin.getResource(resource);
        if (stream == null) return null;
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            YamlConfiguration defaults = new YamlConfiguration();
            defaults.load(reader);
            return defaults;
        } catch (IOException | InvalidConfigurationException e) {
            logger.warn("Nie udało się wczytać domyślnego " + resource + " z jara: " + e.getMessage());
            return null;
        }
    }
}
