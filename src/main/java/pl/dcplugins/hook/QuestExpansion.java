package pl.dcplugins.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Placeholdery {@code %dcquests_...%}:
 * {@code completed}, {@code active}, {@code limit}, {@code tracked}, {@code tracked_progress},
 * {@code tracked_required}, {@code top_name_<n>}, {@code top_total_<n>}.
 */
public final class QuestExpansion extends PlaceholderExpansion {

    /** Dane dla placeholderów — dostarcza je Main, żeby hook nie zależał od serwisów. */
    public interface Source {
        @Nullable String value(Player player, String key);

        @Nullable String top(String kind, int position);
    }

    private static final String TOP_NAME = "top_name_";
    private static final String TOP_TOTAL = "top_total_";

    private final String version;
    private final Source source;

    QuestExpansion(String version, Source source) {
        this.version = version;
        this.source = source;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "dcquests";
    }

    @Override
    public @NotNull String getAuthor() {
        return "DcPlugins";
    }

    @Override
    public @NotNull String getVersion() {
        return version;
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offline, @NotNull String params) {
        String key = params.toLowerCase(Locale.ROOT);
        if (key.startsWith(TOP_NAME)) return top("name", key.substring(TOP_NAME.length()));
        if (key.startsWith(TOP_TOTAL)) return top("total", key.substring(TOP_TOTAL.length()));
        if (offline == null || !(offline.getPlayer() instanceof Player player)) return "";
        String value = source.value(player, key);
        return value == null ? "" : value;
    }

    private String top(String kind, String position) {
        try {
            String value = source.top(kind, Integer.parseInt(position));
            return value == null ? "" : value;
        } catch (NumberFormatException e) {
            return "";
        }
    }
}
