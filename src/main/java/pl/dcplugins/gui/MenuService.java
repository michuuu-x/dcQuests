package pl.dcplugins.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.QuestCategory;

/** Otwieranie menu pluginu. */
public final class MenuService {

    private final MenuContext context;

    public MenuService(MenuContext context) {
        this.context = context;
    }

    public void openMain(Player player) {
        PlayerData data = data(player);
        if (data == null) return;
        open(player, new MainMenu(context, this, player, data).getInventory());
    }

    public void openCategory(Player player, QuestCategory category, int page) {
        PlayerData data = data(player);
        if (data == null) return;
        open(player, new CategoryMenu(context, this, player, data, category, page).getInventory());
    }

    public void openActive(Player player, int page) {
        PlayerData data = data(player);
        if (data == null) return;
        open(player, new ActiveMenu(context, this, player, data, page).getInventory());
    }

    /** Zamyka menu pluginu wszystkim (przeładowanie / wyłączenie). */
    public void closeAll() {
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder(false) instanceof Menu) player.closeInventory();
        }
    }

    private @Nullable PlayerData data(Player player) {
        PlayerData data = context.players().get(player);
        if (data == null) context.messages().send(player, "quest.not-loaded");
        return data;
    }

    private void open(Player player, Inventory inventory) {
        player.openInventory(inventory);
    }
}
