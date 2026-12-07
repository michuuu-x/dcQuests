package pl.dcplugins.service;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;

/**
 * Pokazuje postęp śledzonego zadania wiadomością {@code tracking.progress} (domyślnie actionbar)
 * przy każdym postępie i co {@code tracking.refresh-ticks}.
 */
public final class TrackingService {

    private static final String MESSAGE = "tracking.progress";

    private final JavaPlugin plugin;
    private final ConfigManager config;
    private final PlayerDataService players;
    private final QuestRegistry registry;
    private final QuestTexts texts;
    private final MessageService messages;
    private BukkitTask task;

    public TrackingService(JavaPlugin plugin, ConfigManager config, PlayerDataService players, QuestRegistry registry,
                           QuestTexts texts, MessageService messages) {
        this.plugin = plugin;
        this.config = config;
        this.players = players;
        this.registry = registry;
        this.texts = texts;
        this.messages = messages;
    }

    public void start() {
        stop();
        long interval = config.trackingRefreshTicks();
        if (interval <= 0) return;
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::refreshAll, interval, interval);
    }

    public void stop() {
        if (task != null) task.cancel();
        task = null;
    }

    public void show(Player player, Quest quest, long progress) {
        messages.send(player, MESSAGE, texts.placeholders(quest, progress));
    }

    private void refreshAll() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerData data = players.get(player);
            if (data == null || data.tracked() == null) continue;
            Quest quest = registry.quest(data.tracked());
            if (quest != null && data.isActive(quest.id())) show(player, quest, data.progress(quest.id()));
        }
    }
}
