package pl.dcplugins.service;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.model.QuestChain;
import pl.dcplugins.model.QuestState;
import pl.dcplugins.util.Placeholders;
import pl.dcplugins.util.PluginLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Logika zadań: stan poziomu, rozpoczynanie, anulowanie, śledzenie, naliczanie postępu i ukończenie. */
public final class QuestService {

    private static final String LIMIT_PERMISSION = "dcquests.limit.";

    private final QuestRegistry registry;
    private final PlayerDataService players;
    private final RewardService rewards;
    private final TrackingService tracking;
    private final QuestTexts texts;
    private final MessageService messages;
    private final SoundService sounds;
    private final Formats formats;
    private final ConfigManager config;
    private final PluginLogger logger;

    public QuestService(QuestRegistry registry, PlayerDataService players, RewardService rewards,
                        TrackingService tracking, QuestTexts texts, MessageService messages, SoundService sounds,
                        Formats formats, ConfigManager config, PluginLogger logger) {
        this.registry = registry;
        this.players = players;
        this.rewards = rewards;
        this.tracking = tracking;
        this.texts = texts;
        this.messages = messages;
        this.sounds = sounds;
        this.formats = formats;
        this.config = config;
        this.logger = logger;
    }

    // --- stan ---

    public QuestState state(PlayerData data, Quest quest) {
        if (data.isActive(quest.id())) return QuestState.ACTIVE;
        PlayerData.Completion completion = data.completion(quest.id());
        if (completion != null) {
            if (quest.cooldownMs() == Formats.NEVER) return QuestState.COMPLETED;
            if (cooldownLeft(data, quest) > 0) return QuestState.COOLDOWN;
            return QuestState.AVAILABLE;
        }
        Quest previous = quest.previous();
        if (previous != null && data.completedCount(previous.id()) == 0) return QuestState.LOCKED;
        return QuestState.AVAILABLE;
    }

    /** Pozostały czas odnowy w ms (0 = brak odnowy). */
    public long cooldownLeft(PlayerData data, Quest quest) {
        PlayerData.Completion completion = data.completion(quest.id());
        if (completion == null || quest.cooldownMs() <= 0) return 0;
        return Math.max(0, completion.lastCompleted() + quest.cooldownMs() - System.currentTimeMillis());
    }

    /** Limit rozpoczętych naraz zadań: najwyższy z domyślnego i rang {@code dcquests.limit.<ranga>}. */
    public int limit(Player player) {
        int limit = config.defaultLimit();
        for (Map.Entry<String, Integer> rank : config.rankLimits().entrySet()) {
            if (player.hasPermission(LIMIT_PERMISSION + rank.getKey())) limit = Math.max(limit, rank.getValue());
        }
        return limit;
    }

    /** Liczba poziomów kategorii wykonanych przynajmniej raz. */
    public int completedIn(PlayerData data, QuestCategory category) {
        int count = 0;
        for (QuestChain chain : category.chains()) {
            for (Quest quest : chain.levels()) {
                if (data.completedCount(quest.id()) > 0) count++;
            }
        }
        return count;
    }

    /** Rozpoczęte zadania gracza, które nadal istnieją w konfiguracji. */
    public List<Quest> activeQuests(PlayerData data) {
        List<Quest> result = new ArrayList<>();
        for (String id : data.active().keySet()) {
            Quest quest = registry.quest(id);
            if (quest != null) result.add(quest);
        }
        return result;
    }

    // --- akcje gracza ---

    public void start(Player player, PlayerData data, Quest quest) {
        Placeholders values = texts.placeholders(quest, 0);
        switch (state(data, quest)) {
            case ACTIVE -> {
                return;
            }
            case LOCKED -> {
                Quest previous = quest.previous();
                messages.send(player, "quest.locked", previous == null ? values
                        : values.raw("required-quest", texts.name(previous)));
                sounds.play(player, "error");
                return;
            }
            case COOLDOWN -> {
                messages.send(player, "quest.cooldown", values.text("time", formats.duration(cooldownLeft(data, quest))));
                sounds.play(player, "error");
                return;
            }
            case COMPLETED -> {
                messages.send(player, "quest.already-completed", values);
                sounds.play(player, "error");
                return;
            }
            case AVAILABLE -> { /* dalej */ }
        }
        int limit = limit(player);
        if (activeQuests(data).size() >= limit) {
            messages.send(player, "quest.limit", values.text("limit", formats.number(limit)));
            sounds.play(player, "error");
            return;
        }
        data.setProgress(quest.id(), 0);
        if (config.autoTrack() && (data.tracked() == null || !data.isActive(data.tracked()))) data.tracked(quest.id());
        messages.send(player, "quest.started", values);
        sounds.play(player, "start");
        if (quest.id().equals(data.tracked())) tracking.show(player, quest, 0);
    }

    public void cancel(Player player, PlayerData data, Quest quest) {
        if (!data.isActive(quest.id())) return;
        Placeholders values = texts.placeholders(quest, data.progress(quest.id()));
        if (!config.allowCancel()) {
            messages.send(player, "quest.cancel-disabled", values);
            sounds.play(player, "error");
            return;
        }
        data.removeActive(quest.id());
        messages.send(player, "quest.cancelled", values);
        sounds.play(player, "cancel");
    }

    /** Włącza śledzenie zadania albo je wyłącza, gdy było już śledzone. */
    public void toggleTrack(Player player, PlayerData data, Quest quest) {
        if (!data.isActive(quest.id())) return;
        Placeholders values = texts.placeholders(quest, data.progress(quest.id()));
        if (quest.id().equals(data.tracked())) {
            data.tracked(null);
            messages.send(player, "quest.untracked", values);
        } else {
            data.tracked(quest.id());
            messages.send(player, "quest.tracked", values);
            tracking.show(player, quest, data.progress(quest.id()));
        }
        sounds.play(player, "track");
    }

    // --- postęp ---

    /**
     * Nalicza postęp wszystkim rozpoczętym zadaniom gracza o typie {@code type}, których filtr pasuje do {@code key}.
     *
     * @param key materiał / mob / klucz (wielkie litery; dla TEXT małe) albo {@code null} dla typów bez filtra
     */
    public void progress(Player player, ObjectiveType type, @Nullable String key, long amount) {
        if (amount <= 0) return;
        PlayerData data = players.get(player);
        if (data == null || data.active().isEmpty()) return;
        if (config.ignoreCreative() && player.getGameMode() == GameMode.CREATIVE) return;
        if (config.worldDisabled(player.getWorld().getName())) return;

        for (String id : List.copyOf(data.active().keySet())) {
            Quest quest = registry.quest(id);
            if (quest == null || quest.chain().type() != type || !quest.chain().matches(key)) continue;
            boolean tracked = id.equals(data.tracked());
            if (config.progressOnlyTracked() && !tracked) continue;

            long progress = Math.min(quest.amount(), data.progress(id) + amount);
            data.setProgress(id, progress);
            if (progress >= quest.amount()) {
                complete(player, data, quest);
            } else if (tracked) {
                tracking.show(player, quest, progress);
            }
        }
    }

    /** Kończy zadanie: nagrody, wiadomości, następne śledzone zadanie. */
    public void complete(Player player, PlayerData data, Quest quest) {
        boolean wasTracked = quest.id().equals(data.tracked());
        data.removeActive(quest.id());
        data.addCompletion(quest.id(), System.currentTimeMillis());
        rewards.give(player, quest.reward(), quest.id());

        Placeholders values = texts.placeholders(quest, quest.amount()).text("player", player.getName());
        messages.send(player, "quest.completed", values);
        if (config.broadcastCompletion()) messages.broadcast("quest.completed-broadcast", values);
        sounds.play(player, "complete");
        logger.debug(player.getName() + " ukończył zadanie " + quest.id() + ".");

        if (wasTracked && config.autoTrack()) {
            List<Quest> active = activeQuests(data);
            if (!active.isEmpty()) data.tracked(active.getFirst().id());
        }
    }

    // --- admin ---

    public void reset(PlayerData data) {
        data.reset();
    }
}
