package pl.dcplugins.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Bazowe menu pluginu. Każde menu jest migawką — po akcji, która zmienia widok, otwierane jest nowe menu.
 * Wszystkie kliknięcia w menu są anulowane przez {@code MenuListener}, przedmiotów nie da się wyjąć.
 */
public abstract class Menu implements InventoryHolder {

    private final Map<Integer, Consumer<ClickType>> actions = new HashMap<>();
    private Inventory inventory;

    protected final void create(int size, Component title) {
        inventory = Bukkit.createInventory(this, size, title);
    }

    /** Akcja wykonywana po kliknięciu slotu. */
    protected final void action(int slot, Consumer<ClickType> action) {
        if (slot >= 0 && slot < inventory.getSize()) actions.put(slot, action);
    }

    /** Kliknięcie w slot górnego ekwipunku (menu). */
    public final void onClick(int slot, ClickType click) {
        Consumer<ClickType> action = actions.get(slot);
        if (action != null) action.accept(click);
    }

    /** Kliknięcie w ekwipunek gracza pod menu ({@code slot} = indeks w ekwipunku gracza). Domyślnie nic. */
    public void onBottomClick(int slot, ClickType click) {}

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
