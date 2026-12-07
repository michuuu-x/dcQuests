package pl.dcplugins.model;

import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Wygląd przycisku z pliku .yml.
 *
 * @param material        materiał Minecraft (np. {@code CHEST}) albo przedmiot Nexo ({@code nexo:<id>});
 *                        {@code null} = materiał podaje kod
 * @param head            główka: tekstura base64, link/hash tekstury z textures.minecraft.net, nick gracza
 *                        albo {@code <player>} (główka oglądającego); {@code null} = brak
 * @param customModelData liczba dla paczki zasobów; {@code -1} = brak
 * @param flags           flagi ItemFlag; {@code null} = domyślne z {@code default-item-flags} w menus/global.yml
 */
public record Icon(@Nullable String material, @Nullable String head, int customModelData,
                   @Nullable List<ItemFlag> flags) {}
