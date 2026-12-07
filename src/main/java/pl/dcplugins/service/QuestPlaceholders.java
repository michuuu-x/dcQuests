package pl.dcplugins.service;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.hook.QuestExpansion;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.TopEntry;
import pl.dcplugins.util.Text;

import java.util.List;

/** Wartości placeholderów {@code %dcquests_...%} (zwykły tekst bez kolorów). */
public final class QuestPlaceholders implements QuestExpansion.Source {

    private final PlayerDataService players;
    private final QuestRegistry registry;
    private final QuestService quests;
    private final QuestTexts texts;
    private final TopService top;
    private final Formats formats;

    public QuestPlaceholders(PlayerDataService players, QuestRegistry registry, QuestService quests, QuestTexts texts,
                             TopService top, Formats formats) {
        this.players = players;
        this.registry = registry;
        this.quests = quests;
        this.texts = texts;
        this.top = top;
        this.formats = formats;
    }

    @Override
    public @Nullable String value(Player player, String key) {
        PlayerData data = players.get(player);
        if (data == null) return "";
        Quest tracked = data.tracked() == null ? null : registry.quest(data.tracked());
        return switch (key) {
            case "completed" -> formats.number(data.total());
            case "active" -> formats.number(quests.activeQuests(data).size());
            case "limit" -> formats.number(quests.limit(player));
            case "tracked" -> tracked == null ? "" : Text.plain(Text.parse(texts.name(tracked), TagResolver.empty()));
            case "tracked_progress" -> tracked == null ? "" : formats.number(data.progress(tracked.id()));
            case "tracked_required" -> tracked == null ? "" : formats.number(tracked.amount());
            default -> null;
        };
    }

    @Override
    public @Nullable String top(String kind, int position) {
        List<TopEntry> entries = top.top();
        if (position < 1 || position > entries.size()) return "";
        TopEntry entry = entries.get(position - 1);
        return kind.equals("name") ? entry.name() : formats.number(entry.total());
    }
}
