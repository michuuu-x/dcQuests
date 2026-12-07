package pl.dcplugins.service;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.storage.PlayerRepository;
import pl.dcplugins.util.PluginLogger;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dane graczy online w pamięci. Wczytywane w tle przy wejściu, zapisywane co {@code quests.save-interval-seconds},
 * przy wyjściu i przy wyłączeniu serwera. Dopóki dane się nie wczytają, gracz nie nalicza postępu.
 */
public final class PlayerDataService {

    private static final long TICKS_PER_SECOND = 20L;

    private final JavaPlugin plugin;
    private final PlayerRepository repository;
    private final ConfigManager config;
    private final PluginLogger logger;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();
    private BukkitTask saveTask;

    public PlayerDataService(JavaPlugin plugin, PlayerRepository repository, ConfigManager config, PluginLogger logger) {
        this.plugin = plugin;
        this.repository = repository;
        this.config = config;
        this.logger = logger;
    }

    public void start() {
        if (saveTask != null) saveTask.cancel();
        long interval = config.saveIntervalSeconds() * TICKS_PER_SECOND;
        saveTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::saveAll, interval, interval);
    }

    public void stop() {
        if (saveTask != null) saveTask.cancel();
        saveAll();
        cache.clear();
    }

    /** Dane gracza albo {@code null}, gdy jeszcze się wczytują. */
    public @Nullable PlayerData get(Player player) {
        return cache.get(player.getUniqueId());
    }

    public void load(Player player) {
        UUID uuid = player.getUniqueId();
        repository.load(uuid, player.getName(), data -> plugin.getServer().getScheduler().runTask(plugin, () -> {
            Player online = plugin.getServer().getPlayer(uuid);
            if (online == null) return; // wyszedł, zanim dane się wczytały
            data.name(online.getName());
            cache.put(uuid, data);
            logger.debug("Wczytano dane zadań gracza " + online.getName() + ".");
        }));
    }

    public void unload(Player player) {
        PlayerData data = cache.remove(player.getUniqueId());
        if (data != null && data.dirty()) repository.save(data.drainChanges());
    }

    public void saveAll() {
        for (PlayerData data : cache.values()) {
            if (data.dirty()) repository.save(data.drainChanges());
        }
    }
}
