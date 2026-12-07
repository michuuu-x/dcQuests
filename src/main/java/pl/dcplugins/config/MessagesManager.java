package pl.dcplugins.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.model.MessageEntry;
import pl.dcplugins.util.PluginLogger;

import java.util.List;

/** Wiadomości z messages.yml. */
public final class MessagesManager {

    private static final String FILE = "messages.yml";

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private YamlConfiguration config;

    public MessagesManager(JavaPlugin plugin, PluginLogger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }

    public void load() {
        config = YamlFiles.load(plugin, logger, FILE, null);
    }

    public String prefix() {
        return config.getString("prefix", "");
    }

    /** Prefiks wiadomości z {@code error: true}. */
    public String errorPrefix() {
        return config.getString("error-prefix", prefix());
    }

    /** Zwykły tekst z messages.yml (np. format nazwy zadania). */
    public String string(String key, String fallback) {
        return config.getString(key, fallback);
    }

    public String defaultTitleTimes() {
        return config.getString("default-title-times", "0.5;2;0.5");
    }

    public MessageEntry get(String key) {
        Object value = config.get(key);
        if (value instanceof String s) {
            return new MessageEntry(blank(s), List.of(), null, null, null, null, null, false);
        }
        if (value instanceof ConfigurationSection s) {
            return new MessageEntry(
                    blank(s.getString("message")),
                    s.getStringList("message-list"),
                    blank(s.getString("actionbar")),
                    blank(s.getString("title")),
                    blank(s.getString("time-title")),
                    blank(s.getString("subtitle")),
                    blank(s.getString("time-subtitle")),
                    s.getBoolean("error"));
        }
        logger.debug("Brak klucza messages: " + key);
        return MessageEntry.EMPTY;
    }

    private static String blank(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
