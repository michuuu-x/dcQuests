package pl.dcplugins.service;

import pl.dcplugins.config.MessagesManager;
import pl.dcplugins.model.Quest;
import pl.dcplugins.util.Placeholders;

/**
 * Teksty opisujące zadanie, wspólne dla wiadomości i menu:
 * {@code <quest>} (pełna nazwa z {@code quest-name} w messages.yml), {@code <category>}, {@code <name>},
 * {@code <level>}, {@code <description>}, {@code <amount>}, {@code <progress>}, {@code <required>}.
 */
public final class QuestTexts {

    private static final String DEFAULT_NAME = "<category> <dark_gray>|</dark_gray> <name> #<level>";

    private final MessagesManager messages;
    private final Formats formats;

    public QuestTexts(MessagesManager messages, Formats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    /** Pełna nazwa zadania (MiniMessage), np. {@code GÓRNIK | ZIEMIA #1}. */
    public String name(Quest quest) {
        return messages.string("quest-name", DEFAULT_NAME)
                .replace("<category>", quest.category().name())
                .replace("<name>", quest.chain().name())
                .replace("<level>", String.valueOf(quest.level()));
    }

    /** Opis celu z podstawioną ilością, np. {@code Zniszcz 64 bloków ziemi!}. */
    public String description(Quest quest) {
        return quest.chain().description().replace("<amount>", formats.number(quest.amount()));
    }

    /** Placeholdery zadania; {@code progress} = aktualny postęp gracza (0, gdy nie rozpoczęte). */
    public Placeholders placeholders(Quest quest, long progress) {
        return Placeholders.create()
                .raw("quest", name(quest))
                .raw("description", description(quest))
                .raw("category", quest.category().name())
                .raw("name", quest.chain().name())
                .text("level", String.valueOf(quest.level()))
                .text("amount", formats.number(quest.amount()))
                .text("progress", formats.number(Math.min(progress, quest.amount())))
                .text("required", formats.number(quest.amount()))
                .text("percent", formats.number(Math.floor(100.0 * Math.min(progress, quest.amount()) / quest.amount())));
    }
}
