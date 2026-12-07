package pl.dcplugins.service;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.TopEntry;
import pl.dcplugins.storage.PlayerRepository;

import java.util.List;

/**
 * Topka wykonanych zadań — odczytywana z bazy w tle co {@code top.refresh-seconds} i trzymana w pamięci,
 * żeby otwieranie menu nie dotykało bazy.
 */
public final class TopService {

    private static final long TICKS_PER_SECOND = 20L;

    private final JavaPlugin plugin;
    private final PlayerRepository repository;
    private final PlayerDataService players;
    private final ConfigManager config;
    private volatile List<TopEntry> top = List.of();
    private BukkitTask task;

    public TopService(JavaPlugin plugin, PlayerRepository repository, PlayerDataService players, ConfigManager config) {
        this.plugin = plugin;
        this.repository = repository;
        this.players = players;
        this.config = config;
    }

    public void start() {
        if (task != null) task.cancel();
        long interval = config.topRefreshSeconds() * TICKS_PER_SECOND;
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::refresh, 1L, interval);
    }

    public void stop() {
        if (task != null) task.cancel();
    }

    /** Zapisuje zaległe zmiany graczy online i pobiera świeżą topkę (zapis idzie przed odczytem w kolejce bazy). */
    public void refresh() {
        players.saveAll();
        repository.top(config.topSize(), entries -> top = entries);
    }

    public List<TopEntry> top() {
        return top;
    }
}
