package pl.dcplugins.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.util.Placeholders;

import java.util.List;

/** Rozpoczęte zadania gracza ({@code menus/active.yml}) — te same kliknięcia co w menu kategorii. */
final class ActiveMenu extends Menu {

    private static final String MENU = "active";

    ActiveMenu(MenuContext ctx, MenuService menus, Player viewer, PlayerData data, int requestedPage) {
        GuiConfig gui = ctx.gui();
        List<Integer> slots = gui.slots(MENU, "item-slots");
        List<Quest> active = ctx.quests().activeQuests(data);
        int perPage = Math.max(1, slots.size());
        int pages = Math.max(1, (active.size() + perPage - 1) / perPage);
        int page = Math.max(0, Math.min(requestedPage, pages - 1));

        Placeholders values = Placeholders.create()
                .text("page", String.valueOf(page + 1)).text("pages", String.valueOf(pages))
                .text("active", ctx.formats().number(active.size()))
                .text("limit", ctx.formats().number(ctx.quests().limit(viewer)));
        create(gui.size(MENU), ctx.items().title(viewer, gui.title(MENU), values));
        Inventory inventory = getInventory();

        for (int i = 0; i < slots.size(); i++) {
            int index = page * perPage + i;
            if (index >= active.size()) break;
            Quest quest = active.get(index);
            int slot = slots.get(i);
            inventory.setItem(slot, ctx.renderer().render(viewer, data, quest));
            action(slot, click -> {
                if (ctx.renderer().click(viewer, data, quest, click)) menus.openActive(viewer, page);
            });
        }

        if (active.isEmpty()) button(ctx, viewer, "empty", values, null);
        button(ctx, viewer, "back", values, () -> menus.openMain(viewer));
        if (page > 0) button(ctx, viewer, "previous", values, () -> menus.openActive(viewer, page - 1));
        if (page < pages - 1) button(ctx, viewer, "next", values, () -> menus.openActive(viewer, page + 1));

        ctx.items().decorate(inventory, viewer, MENU);
        ctx.items().fill(inventory);
    }

    private void button(MenuContext ctx, Player viewer, String key, Placeholders values, Runnable onClick) {
        GuiConfig.Button button = ctx.gui().button(MENU + ".items." + key);
        if (button == null || button.slot() < 0 || button.slot() >= getInventory().getSize()) return;
        getInventory().setItem(button.slot(), ctx.items().button(viewer, button, null, values));
        if (onClick == null) return;
        action(button.slot(), click -> {
            ctx.sounds().play(viewer, button.sound() != null ? button.sound() : "click");
            onClick.run();
        });
    }
}
