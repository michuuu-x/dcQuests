package pl.dcplugins.model;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Jedna wiadomość z messages.yml ze wszystkimi kanałami dostarczenia.
 * {@code error} = {@code message} dostaje prefiks błędu ({@code error-prefix}) zamiast zwykłego.
 */
public record MessageEntry(
        @Nullable String message,
        List<String> messageList,
        @Nullable String actionbar,
        @Nullable String title,
        @Nullable String titleTimes,
        @Nullable String subtitle,
        @Nullable String subtitleTimes,
        boolean error
) {
    public static final MessageEntry EMPTY = new MessageEntry(null, List.of(), null, null, null, null, null, false);

    public boolean isEmpty() {
        return message == null && messageList.isEmpty() && actionbar == null && title == null && subtitle == null;
    }
}
