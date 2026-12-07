package pl.dcplugins.service;

import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.QuestLoader;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.model.QuestChain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Wszystkie wczytane kategorie i zadania (przeładowywane razem z konfiguracją). */
public final class QuestRegistry {

    private final QuestLoader loader;
    private List<QuestCategory> categories = List.of();
    private Map<String, QuestCategory> byCategoryId = Map.of();
    private Map<String, Quest> byQuestId = Map.of();

    public QuestRegistry(QuestLoader loader) {
        this.loader = loader;
    }

    public void reload() {
        categories = loader.load();
        Map<String, QuestCategory> cats = new LinkedHashMap<>();
        Map<String, Quest> quests = new LinkedHashMap<>();
        for (QuestCategory category : categories) {
            cats.put(category.id(), category);
            for (QuestChain chain : category.chains()) {
                for (Quest quest : chain.levels()) quests.put(quest.id(), quest);
            }
        }
        byCategoryId = Map.copyOf(cats);
        byQuestId = java.util.Collections.unmodifiableMap(quests);
    }

    public List<QuestCategory> categories() {
        return categories;
    }

    public @Nullable QuestCategory category(String id) {
        return byCategoryId.get(id);
    }

    public @Nullable Quest quest(String id) {
        return byQuestId.get(id);
    }

    /** Identyfikatory wszystkich zadań (podpowiedzi komend admina). */
    public java.util.Collection<String> questIds() {
        return byQuestId.keySet();
    }
}
