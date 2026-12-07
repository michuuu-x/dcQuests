package pl.dcplugins.model;

import org.jetbrains.annotations.Nullable;

/**
 * Jeden poziom łańcucha zadań, np. GÓRNIK | ZIEMIA #2.
 *
 * @param id         {@code <kategoria>:<łańcuch>:<poziom>}, np. {@code gornik:ziemia:2}
 * @param level      numer poziomu (od 1)
 * @param amount     wymagany postęp
 * @param cooldownMs odnowa po wykonaniu w ms; 0 = od razu, {@link pl.dcplugins.service.Formats#NEVER} = jednorazowe
 * @param material   materiał ikony poziomu; {@code null} = materiał łańcucha
 */
public record Quest(String id, QuestChain chain, int level, long amount, long cooldownMs, Reward reward,
                    @Nullable String material) {

    public QuestCategory category() {
        return chain.category();
    }

    public String iconMaterial() {
        return material != null ? material : chain.material();
    }

    /** Ikona poziomu: własny materiał poziomu albo materiał / główka łańcucha. */
    public Icon icon() {
        if (material != null) return new Icon(material, null, -1, null);
        return new Icon(chain.material(), chain.head(), -1, null);
    }

    /** Poprzedni poziom łańcucha albo {@code null} dla poziomu 1. */
    public @Nullable Quest previous() {
        return level > 1 ? chain.levels().get(level - 2) : null;
    }
}
