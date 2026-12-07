package pl.dcplugins.hook;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.util.PluginLogger;

/** Jedyne miejsce w pluginie, które rozmawia z PlaceholderAPI (zależność opcjonalna). */
public final class PlaceholderApiHook {

    public static final String PLUGIN_NAME = "PlaceholderAPI";

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private final ConfigManager config;
    private boolean installed;
    private boolean available;

    public PlaceholderApiHook(JavaPlugin plugin, PluginLogger logger, ConfigManager config) {
        this.plugin = plugin;
        this.logger = logger;
        this.config = config;
        installed = plugin.getServer().getPluginManager().isPluginEnabled(PLUGIN_NAME);
        available = installed && config.placeholderApiEnabled();
    }

    /** Rejestruje %dcquests_...% — wołane, gdy serwisy zadań już istnieją. */
    public void registerExpansion(QuestExpansion.Source source) {
        if (!installed) return;
        try {
            if (!new QuestExpansion(plugin.getPluginMeta().getVersion(), source).register()) installed = false;
        } catch (NoClassDefFoundError e) {
            logger.warn("Nie udało się połączyć z PlaceholderAPI: " + e.getMessage());
            installed = false;
        }
        available = installed && config.placeholderApiEnabled();
    }

    /** Odświeża przełącznik {@code placeholderapi} po przeładowaniu config.yml. */
    public void reload() {
        available = installed && config.placeholderApiEnabled();
    }

    public boolean available() {
        return available;
    }

    /** Podmienia placeholdery PlaceholderAPI; bez PAPI zwraca tekst bez zmian. */
    public String apply(Player player, String text) {
        if (!available || text == null || text.indexOf('%') < 0) return text;
        try {
            return PlaceholderAPI.setPlaceholders(player, text);
        } catch (RuntimeException | NoClassDefFoundError e) {
            logger.debug("Błąd PlaceholderAPI: " + e.getMessage());
            return text;
        }
    }
}
