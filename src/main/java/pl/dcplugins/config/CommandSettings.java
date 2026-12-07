package pl.dcplugins.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.util.PluginLogger;

import java.util.List;

/** Nazwy, aliasy i opisy komend z command-settings.yml (zmiany wymagają restartu serwera). */
public final class CommandSettings {

    private static final String FILE = "command-settings.yml";

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private YamlConfiguration config;

    public CommandSettings(JavaPlugin plugin, PluginLogger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }

    public void load() {
        config = YamlFiles.load(plugin, logger, FILE, null);
    }

    /** @param command {@code main} albo {@code sell} */
    public String name(String command, String fallback) {
        return config.getString(command + ".name", fallback);
    }

    public List<String> aliases(String command) {
        return config.getStringList(command + ".aliases");
    }

    public String description(String command) {
        return config.getString(command + ".description", "");
    }

    public String subName(String sub) {
        return config.getString("subcommands." + sub + ".name", sub);
    }

    public List<String> subAliases(String sub) {
        return config.getStringList("subcommands." + sub + ".aliases");
    }
}
