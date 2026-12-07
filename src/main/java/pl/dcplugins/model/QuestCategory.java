package pl.dcplugins.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kategoria zadań z folderu {@code quests/<id>/} (ustawienia w {@code category.yml}, np. Górnik).
 * Zwykła klasa (nie record): kategoria i łańcuchy wskazują na siebie nawzajem.
 */
public final class QuestCategory {

    private final String id;
    private final String name;
    private final int slot;
    private final Icon icon;
    private final String itemName;
    private final List<String> lore;
    private final String title;
    private final List<QuestChain> chains = new ArrayList<>();

    /**
     * @param name     nazwa w nazwach zadań, np. {@code GÓRNIK} (w „GÓRNIK | ZIEMIA #1”)
     * @param slot     slot przycisku kategorii w menu głównym
     * @param itemName nazwa przycisku kategorii
     * @param lore     opis przycisku kategorii ({@code <total>}, {@code <completed>})
     * @param title    tytuł menu kategorii ({@code <category>}, {@code <page>}, {@code <pages>})
     */
    public QuestCategory(String id, String name, int slot, Icon icon, String itemName, List<String> lore, String title) {
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.icon = icon;
        this.itemName = itemName;
        this.lore = List.copyOf(lore);
        this.title = title;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int slot() {
        return slot;
    }

    public Icon icon() {
        return icon;
    }

    public String itemName() {
        return itemName;
    }

    public List<String> lore() {
        return lore;
    }

    public String title() {
        return title;
    }

    public List<QuestChain> chains() {
        return Collections.unmodifiableList(chains);
    }

    /** Dodawane przez QuestLoader podczas wczytywania. */
    public void addChain(QuestChain chain) {
        chains.add(chain);
    }

    public int questCount() {
        int count = 0;
        for (QuestChain chain : chains) count += chain.levels().size();
        return count;
    }
}
