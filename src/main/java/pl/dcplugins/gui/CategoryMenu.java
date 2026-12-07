package pl.dcplugins.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.model.QuestChain;
import pl.dcplugins.util.Placeholders;

import java.util.List;

/**
 * Zadania jednej kategorii ({@code menus/category.yml}). Każde zadanie (łańcuch poziomów) zajmuje jedną grupę slotów
 * z {@code chain-slots} — poziomy idą po kolei od lewej. Gdy poziomów jest więcej niż slotów w grupie, widoczne
 * jest „okno” zaczynające się od pierwszego niewykonanego poziomu.
 */
final class CategoryMenu extends Menu {

    private static final String MENU = "category";

    CategoryMenu(MenuContext ctx, MenuService menus, Player viewer, PlayerData data, QuestCategory category,
                 int requestedPage) {
        GuiConfig gui = ctx.gui();
        List<List<Integer>> groups = gui.slotGroups(MENU, "chain-slots");
        List<QuestChain> chains = category.chains();
        int perPage = Math.max(1, groups.size());
        int pages = Math.max(1, (chains.size() + perPage - 1) / perPage);
        int page = Math.max(0, Math.min(requestedPage, pages - 1));

        Placeholders titleValues = Placeholders.create().raw("category", category.name())
                .text("page", String.valueOf(page + 1)).text("pages", String.valueOf(pages));
        String title = category.title().isBlank() ? gui.title(MENU) : category.title();
        create(gui.size(MENU), ctx.items().title(viewer, title, titleValues));
        Inventory inventory = getInventory();

        for (int g = 0; g < groups.size(); g++) {
            int index = page * perPage + g;
            if (index >= chains.size()) break;
            QuestChain chain = chains.get(index);
            List<Integer> slots = groups.get(g);
            List<Quest> levels = chain.levels();
            int start = windowStart(data, levels, slots.size());
            for (int i = 0; i < slots.size() && start + i < levels.size(); i++) {
                Quest quest = levels.get(start + i);
                int slot = slots.get(i);
                inventory.setItem(slot, ctx.renderer().render(viewer, data, quest));
                action(slot, click -> {
                    if (ctx.renderer().click(viewer, data, quest, click)) {
                        menus.openCategory(viewer, category, page);
                    }
                });
            }
        }

        button(ctx, viewer, "back", titleValues, () -> menus.openMain(viewer));
        if (page > 0) button(ctx, viewer, "previous", titleValues, () -> menus.openCategory(viewer, category, page - 1));
        if (page < pages - 1) button(ctx, viewer, "next", titleValues, () -> menus.openCategory(viewer, category, page + 1));
        button(ctx, viewer, "page", titleValues, null);

        ctx.items().decorate(inventory, viewer, MENU);
        ctx.items().fill(inventory);
    }

    /** Pierwszy widoczny poziom: tak, żeby pierwszy jeszcze niewykonany poziom był w oknie. */
    private static int windowStart(PlayerData data, List<Quest> levels, int size) {
        if (levels.size() <= size) return 0;
        int firstOpen = levels.size() - 1;
        for (int i = 0; i < levels.size(); i++) {
            if (data.completedCount(levels.get(i).id()) == 0) {
                firstOpen = i;
                break;
            }
        }
        return Math.max(0, Math.min(firstOpen, levels.size() - size));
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
