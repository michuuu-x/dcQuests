package pl.dcplugins.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.util.PluginLogger;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Ustawienia z config.yml. */
public final class ConfigManager {

    private static final String FILE = "config.yml";
    private static final String RANKS = "limits.ranks";

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private YamlConfiguration config;
    private Map<String, Integer> rankLimits = Map.of();
    private Set<String> disabledWorlds = Set.of();

    public ConfigManager(JavaPlugin plugin, PluginLogger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }

    public void load() {
        config = YamlFiles.load(plugin, logger, FILE, null, RANKS);
        logger.configure(config.getBoolean("logging.info", true), config.getBoolean("logging.debug", false),
                config.getBoolean("logging.warn", true));

        Map<String, Integer> ranks = new LinkedHashMap<>();
        ConfigurationSection rankSection = config.getConfigurationSection(RANKS);
        if (rankSection != null) {
            for (String rank : rankSection.getKeys(false)) ranks.put(rank.toLowerCase(Locale.ROOT), rankSection.getInt(rank));
        }
        rankLimits = Map.copyOf(ranks);
        disabledWorlds = config.getStringList("progress.disabled-worlds").stream()
                .map(w -> w.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());
    }

    // --- baza i integracje ---

    public String databaseFile() {
        return config.getString("database.file", "dcquests.db");
    }

    public boolean placeholderApiEnabled() {
        return config.getBoolean("placeholderapi", true);
    }

    // --- zadania ---

    /** Domyślna odnowa zadania, gdy kategoria i zadanie nie mają własnej (np. {@code 120h}, {@code -1} = jednorazowe). */
    public String defaultCooldown() {
        return config.getString("quests.default-cooldown", "120h");
    }

    public boolean autoTrack() {
        return config.getBoolean("quests.auto-track", true);
    }

    public boolean progressOnlyTracked() {
        return config.getBoolean("quests.progress-only-tracked", false);
    }

    public boolean allowCancel() {
        return config.getBoolean("quests.allow-cancel", true);
    }

    public boolean broadcastCompletion() {
        return config.getBoolean("quests.broadcast-completion", false);
    }

    public int saveIntervalSeconds() {
        return Math.max(5, config.getInt("quests.save-interval-seconds", 60));
    }

    // --- limity ---

    public int defaultLimit() {
        return Math.max(1, config.getInt("limits.default", 3));
    }

    /** Ranga (małe litery) → limit; uprawnienie {@code dcquests.limit.<ranga>}. */
    public Map<String, Integer> rankLimits() {
        return rankLimits;
    }

    // --- naliczanie postępu ---

    public boolean ignoreCreative() {
        return config.getBoolean("progress.ignore-creative", true);
    }

    public boolean countPlacedBlocks() {
        return config.getBoolean("progress.count-placed-blocks", false);
    }

    public boolean onlyGrownCrops() {
        return config.getBoolean("progress.only-grown-crops", true);
    }

    public boolean worldDisabled(String world) {
        return disabledWorlds.contains(world.toLowerCase(Locale.ROOT));
    }

    // --- menu i śledzenie ---

    public long clickCooldownMs() {
        return Math.max(0, config.getLong("menu.click-cooldown-ms", 100));
    }

    /** Co ile ticków odświeżać pasek postępu śledzonego zadania, 0 = tylko przy postępie. */
    public long trackingRefreshTicks() {
        return Math.max(0, config.getLong("tracking.refresh-ticks", 40));
    }

    // --- topka ---

    public int topSize() {
        return Math.max(1, config.getInt("top.size", 8));
    }

    public int topRefreshSeconds() {
        return Math.max(10, config.getInt("top.refresh-seconds", 300));
    }

    // --- formatowanie ---

    /** 0 = formatted, 1 = short, 2 = raw. */
    public int numberMode() {
        return config.getInt("number-formatting.mode", 1);
    }

    public String numberPattern() {
        return config.getString("number-formatting.formatted", "#,###.##");
    }

    public String shortLocale() {
        return config.getString("number-formatting.short", "en_US");
    }

    public String currencySymbol() {
        return config.getString("number-formatting.currency-symbol", "");
    }

    public String timeUnit(String unit) {
        return config.getString("time." + unit, unit.substring(0, 1));
    }

    public String timeSeparator() {
        return config.getString("time.separator", " ");
    }

    public boolean timeHoursOnly() {
        return config.getBoolean("time.hours-only", true);
    }

    public @Nullable ConfigurationSection sound(String key) {
        return config.getConfigurationSection("sounds." + key);
    }
}
