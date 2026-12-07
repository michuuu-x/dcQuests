package pl.dcplugins.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/** Parsowanie MiniMessage (z kolorami hex) i zamiana komponentów na zwykły tekst. */
public final class Text {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String NO_ITALIC = "<italic:false>";

    private Text() {}

    public static Component parse(String text, TagResolver resolver) {
        if (text == null || text.isEmpty()) return Component.empty();
        return MM.deserialize(text, resolver);
    }

    /** Tekst nazwy/lore przedmiotu GUI — zawsze bez domyślnej kursywy. */
    public static Component item(String text, TagResolver resolver) {
        return MM.deserialize(NO_ITALIC + (text == null ? "" : text), resolver);
    }

    public static String plain(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }
}
