package pl.dcplugins.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Zestaw placeholderów dla jednej wiadomości lub przedmiotu GUI:
 * <ul>
 *     <li>{@link #text} / {@link #component} — tagi MiniMessage {@code <klucz>} (tekst gracza jest bezpieczny),</li>
 *     <li>{@link #raw} — podmiana surowego tekstu przed parsowaniem (np. kolor wewnątrz tagu {@code <<group_color>>}),</li>
 *     <li>{@link #lines} — linia lore równa {@code <klucz>} zamieniana na kilka linii.</li>
 * </ul>
 */
public final class Placeholders {

    private final Map<String, String> raw = new HashMap<>();
    private final Map<String, List<String>> lines = new HashMap<>();
    private final List<TagResolver> tags = new ArrayList<>();

    public static Placeholders create() {
        return new Placeholders();
    }

    public Placeholders text(String key, String value) {
        tags.add(Placeholder.unparsed(key, value == null ? "" : value));
        return this;
    }

    public Placeholders component(String key, Component value) {
        tags.add(Placeholder.component(key, value));
        return this;
    }

    public Placeholders raw(String key, String value) {
        raw.put("<" + key + ">", value == null ? "" : value);
        return this;
    }

    public Placeholders lines(String key, List<String> value) {
        lines.put("<" + key + ">", value);
        return this;
    }

    public String applyRaw(String text) {
        if (text == null || raw.isEmpty()) return text;
        for (Map.Entry<String, String> e : raw.entrySet()) {
            text = text.replace(e.getKey(), e.getValue());
        }
        return text;
    }

    /** Rozwija linie będące placeholderami wielolinijkowymi. */
    public List<String> expand(List<String> template) {
        if (lines.isEmpty()) return template;
        List<String> result = new ArrayList<>(template.size());
        for (String line : template) {
            List<String> replacement = lines.get(line.trim());
            if (replacement != null) result.addAll(replacement);
            else result.add(line);
        }
        return result;
    }

    public TagResolver resolver() {
        return TagResolver.resolver(tags);
    }
}
