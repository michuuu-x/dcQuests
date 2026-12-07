package pl.dcplugins.service;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.MessagesManager;
import pl.dcplugins.hook.PlaceholderApiHook;
import pl.dcplugins.model.MessageEntry;
import pl.dcplugins.util.Placeholders;
import pl.dcplugins.util.PluginLogger;
import pl.dcplugins.util.Text;

import java.time.Duration;

/**
 * Wysyłka wiadomości z messages.yml przez wszystkie kanały: message, message-list, actionbar, title, subtitle.
 * {@code message} dostaje automatycznie prefiks ({@code error: true} = prefiks błędu), w pozostałych kanałach
 * dostępne są placeholdery {@code <prefix>} i {@code <error-prefix>}.
 */
public final class MessageService {

    private static final String PREFIX_TAG = "<prefix>";
    private static final String ERROR_PREFIX_TAG = "<error-prefix>";

    private final MessagesManager messages;
    private final PlaceholderApiHook placeholders;
    private final PluginLogger logger;

    public MessageService(MessagesManager messages, PlaceholderApiHook placeholders, PluginLogger logger) {
        this.messages = messages;
        this.placeholders = placeholders;
        this.logger = logger;
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Placeholders.create());
    }

    /** Wysyła wiadomość wszystkim graczom online i do konsoli (tylko czat). */
    public void broadcast(String key, Placeholders values) {
        for (Player player : Bukkit.getOnlinePlayers()) send(player, key, values);
        MessageEntry entry = messages.get(key);
        CommandSender console = Bukkit.getConsoleSender();
        if (entry.message() != null) console.sendMessage(parse(console, prefixed(entry), values));
        for (String line : entry.messageList()) console.sendMessage(parse(console, line, values));
    }

    public void send(CommandSender sender, String key, Placeholders values) {
        MessageEntry entry = messages.get(key);
        if (entry.isEmpty()) return;

        if (entry.message() != null) {
            sender.sendMessage(parse(sender, prefixed(entry), values));
        }
        for (String line : entry.messageList()) {
            sender.sendMessage(parse(sender, line, values));
        }
        if (!(sender instanceof Player player)) return;

        if (entry.actionbar() != null) {
            player.sendActionBar(parse(player, entry.actionbar(), values));
        }
        if (entry.title() != null || entry.subtitle() != null) {
            String times = entry.title() != null ? entry.titleTimes() : entry.subtitleTimes();
            player.showTitle(Title.title(
                    entry.title() != null ? parse(player, entry.title(), values) : Component.empty(),
                    entry.subtitle() != null ? parse(player, entry.subtitle(), values) : Component.empty(),
                    parseTimes(times)));
        }
    }

    /** {@code message} z prefiksem: zwykłym albo prefiksem błędu, gdy wiadomość ma {@code error: true}. */
    private String prefixed(MessageEntry entry) {
        return (entry.error() ? messages.errorPrefix() : messages.prefix()) + entry.message();
    }

    private Component parse(CommandSender sender, String text, Placeholders values) {
        text = text.replace(ERROR_PREFIX_TAG, messages.errorPrefix()).replace(PREFIX_TAG, messages.prefix());
        text = values.applyRaw(text);
        if (sender instanceof Player player) text = placeholders.apply(player, text);
        return Text.parse(text, values.resolver());
    }

    /** Format {@code fadeIn;stay;fadeOut} w sekundach, np. {@code 0.5;2;0.5}. */
    private Title.Times parseTimes(@Nullable String raw) {
        Title.Times times = tryParseTimes(raw);
        if (times != null) return times;
        Title.Times fallback = tryParseTimes(messages.defaultTitleTimes());
        return fallback != null ? fallback : Title.DEFAULT_TIMES;
    }

    private @Nullable Title.Times tryParseTimes(@Nullable String raw) {
        if (raw == null) return null;
        String[] parts = raw.split(";");
        if (parts.length != 3) return null;
        try {
            return Title.Times.times(seconds(parts[0]), seconds(parts[1]), seconds(parts[2]));
        } catch (NumberFormatException e) {
            logger.warn("Nieprawidłowy czas tytułu: " + raw + " (oczekiwano np. 0.5;2;0.5)");
            return null;
        }
    }

    private static Duration seconds(String value) {
        return Duration.ofMillis(Math.round(Double.parseDouble(value.trim()) * 1000));
    }
}
