package pl.dcplugins.model;

import java.util.List;

/**
 * Nagroda za poziom zadania.
 *
 * @param money    kwota wypłacana przez Vault (0 = brak)
 * @param commands komendy z konsoli ({@code <player>}, {@code <uuid>})
 * @param display  linie pokazywane w lore pod „NAGRODY”
 */
public record Reward(double money, List<String> commands, List<String> display) {

    public static final Reward NONE = new Reward(0, List.of(), List.of());
}
