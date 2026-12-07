package pl.dcplugins.model;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Łańcuch poziomów jednego zadania (np. ZIEMIA #1 … #4). Poziom N odblokowuje się po wykonaniu poziomu N-1.
 * Zwykła klasa (nie record): łańcuch i kategoria wskazują na siebie nawzajem.
 */
public final class QuestChain {

    private final String id;
    private final QuestCategory category;
    private final String name;
    private final ObjectiveType type;
    private final Set<String> filter;
    private final String description;
    private final String material;
    private final @Nullable String head;
    private final List<Quest> levels = new ArrayList<>();

    /**
     * @param filter      dopuszczone materiały / moby / klucze (wielkie litery); pusty = każdy
     * @param description opis celu z {@code <amount>}, np. {@code Zniszcz <amount> bloków ziemi!}
     * @param head        tekstura główki ikony (hash / link / base64 / nick); {@code null} = zwykły materiał
     */
    public QuestChain(String id, QuestCategory category, String name, ObjectiveType type, Set<String> filter,
                      String description, String material, @Nullable String head) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.type = type;
        this.filter = Set.copyOf(filter);
        this.description = description;
        this.material = material;
        this.head = head;
    }

    public String id() {
        return id;
    }

    public QuestCategory category() {
        return category;
    }

    public String name() {
        return name;
    }

    public ObjectiveType type() {
        return type;
    }

    public String description() {
        return description;
    }

    public String material() {
        return material;
    }

    public @Nullable String head() {
        return head;
    }

    public List<Quest> levels() {
        return Collections.unmodifiableList(levels);
    }

    /** Dodawane przez QuestLoader podczas wczytywania. */
    public void addLevel(Quest quest) {
        levels.add(quest);
    }

    public boolean matches(String key) {
        return filter.isEmpty() || (key != null && filter.contains(key));
    }
}
