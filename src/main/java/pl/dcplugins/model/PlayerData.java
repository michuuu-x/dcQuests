package pl.dcplugins.model;

import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Dane zadań gracza w pamięci (ładowane przy wejściu, zapisywane w tle).
 * Zmiany oznaczane są jako „brudne” i trafiają do bazy przy najbliższym zapisie.
 */
public final class PlayerData {

    /** Ile razy wykonano poziom i kiedy ostatnio. */
    public record Completion(int times, long lastCompleted) {}

    private final UUID uuid;
    private String name;
    private final Map<String, Long> active = new LinkedHashMap<>();
    private final Map<String, Completion> completions = new LinkedHashMap<>();
    private @Nullable String tracked;
    private int total;

    private final Set<String> dirtyProgress = new HashSet<>();
    private final Set<String> dirtyCompletions = new HashSet<>();
    private boolean dirtyPlayer;

    public PlayerData(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public UUID uuid() {
        return uuid;
    }

    public String name() {
        return name;
    }

    public void name(String name) {
        if (!name.equals(this.name)) {
            this.name = name;
            dirtyPlayer = true;
        }
    }

    // --- rozpoczęte zadania ---

    public Map<String, Long> active() {
        return active;
    }

    public boolean isActive(String questId) {
        return active.containsKey(questId);
    }

    public long progress(String questId) {
        return active.getOrDefault(questId, 0L);
    }

    public void setProgress(String questId, long progress) {
        active.put(questId, progress);
        dirtyProgress.add(questId);
    }

    public void removeActive(String questId) {
        if (active.remove(questId) != null) dirtyProgress.add(questId);
        if (questId.equals(tracked)) tracked(null);
    }

    // --- wykonane zadania ---

    public @Nullable Completion completion(String questId) {
        return completions.get(questId);
    }

    public int completedCount(String questId) {
        Completion completion = completions.get(questId);
        return completion == null ? 0 : completion.times();
    }

    public void addCompletion(String questId, long time) {
        completions.put(questId, new Completion(completedCount(questId) + 1, time));
        dirtyCompletions.add(questId);
        total++;
        dirtyPlayer = true;
    }

    // --- śledzenie i suma ---

    public @Nullable String tracked() {
        return tracked;
    }

    public void tracked(@Nullable String questId) {
        tracked = questId;
        dirtyPlayer = true;
    }

    public int total() {
        return total;
    }

    // --- wczytywanie z bazy (bez oznaczania zmian) ---

    public void loadActive(String questId, long progress) {
        active.put(questId, progress);
    }

    public void loadCompletion(String questId, int times, long last) {
        completions.put(questId, new Completion(times, last));
    }

    public void loadPlayer(@Nullable String tracked, int total) {
        this.tracked = tracked;
        this.total = total;
    }

    /** Czyści wszystko (reset admina) i oznacza do zapisu. */
    public void reset() {
        dirtyProgress.addAll(active.keySet());
        dirtyCompletions.addAll(completions.keySet());
        active.clear();
        completions.clear();
        tracked = null;
        total = 0;
        dirtyPlayer = true;
    }

    // --- zapis ---

    public boolean dirty() {
        return dirtyPlayer || !dirtyProgress.isEmpty() || !dirtyCompletions.isEmpty();
    }

    /** Migawka zmian do zapisania w tle; czyści znaczniki. */
    public Snapshot drainChanges() {
        Map<String, Long> progress = new LinkedHashMap<>();
        for (String id : dirtyProgress) progress.put(id, active.get(id)); // null = usunąć
        Map<String, Completion> done = new LinkedHashMap<>();
        for (String id : dirtyCompletions) done.put(id, completions.get(id)); // null = usunąć
        Snapshot snapshot = new Snapshot(uuid, name, tracked, total, dirtyPlayer, progress, done);
        dirtyProgress.clear();
        dirtyCompletions.clear();
        dirtyPlayer = false;
        return snapshot;
    }

    /** Zmiany jednego gracza do zapisu w bazie. Wartość {@code null} w mapie = usuń wiersz. */
    public record Snapshot(UUID uuid, String name, @Nullable String tracked, int total, boolean player,
                           Map<String, Long> progress, Map<String, Completion> completions) {}
}
