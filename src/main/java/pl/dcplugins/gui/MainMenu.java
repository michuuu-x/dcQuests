package pl.dcplugins.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.model.TopEntry;
import pl.dcplugins.util.Placeholders;

import java.util.ArrayList;
import java.util.List;

/** Menu główne „SERWEROWE ZADANIA”: kategorie, topka i rozpoczęte zadania ({@code menus/main.yml}). */
final class MainMenu extends Menu {

    private static final String MENU = "main";

    MainMenu(MenuContext ctx, MenuService menus, Player viewer, PlayerData data) {
        GuiConfig gui = ctx.gui();
        create(gui.size(MENU), ctx.items().title(viewer, gui.title(MENU), Placeholders.create()));
        Inventory inventory = getInventory();

        for (QuestCategory category : ctx.registry().categories()) {
            int slot = category.slot();
            if (slot < 0 || slot >= inventory.getSize()) continue;
            Placeholders values = Placeholders.create()
                    .raw("category", category.name())
                    .text("total", ctx.formats().number(category.questCount()))
                    .text("completed", ctx.formats().number(ctx.quests().completedIn(data, category)));
            inventory.setItem(slot, ctx.items().build(viewer, category.icon(), null, category.itemName(),
                    category.lore(), values));
            action(slot, click -> {
                ctx.sounds().play(viewer, "click");
                menus.openCategory(viewer, category, 0);
            });
        }

        GuiConfig.Button top = gui.button(MENU + ".items.top");
        if (top != null && top.slot() >= 0) {
            Placeholders values = Placeholders.create()
                    .text("total", ctx.formats().number(data.total()))
                    .lines("top", topLines(ctx));
            inventory.setItem(top.slot(), ctx.items().button(viewer, top, null, values));
        }

        GuiConfig.Button active = gui.button(MENU + ".items.active");
        if (active != null && active.slot() >= 0) {
            Placeholders values = Placeholders.create()
                    .text("active", ctx.formats().number(ctx.quests().activeQuests(data).size()))
                    .text("limit", ctx.formats().number(ctx.quests().limit(viewer)));
            inventory.setItem(active.slot(), ctx.items().button(viewer, active, null, values));
            action(active.slot(), click -> {
                ctx.sounds().play(viewer, "click");
                menus.openActive(viewer, 0);
            });
        }

        GuiConfig.Button close = gui.button(MENU + ".items.close");
        if (close != null && close.slot() >= 0) {
            inventory.setItem(close.slot(), ctx.items().button(viewer, close, null, Placeholders.create()));
            action(close.slot(), click -> viewer.closeInventory());
        }

        ctx.items().decorate(inventory, viewer, MENU);
        ctx.items().fill(inventory);
    }

    /** Linie topki: {@code top.line} dla każdego miejsca, {@code top.empty}, gdy topka jest pusta. */
    private static List<String> topLines(MenuContext ctx) {
        GuiConfig gui = ctx.gui();
        List<TopEntry> entries = ctx.top().top();
        if (entries.isEmpty()) return gui.lines(MENU + ".top.empty");
        List<String> positions = gui.lines(MENU + ".top.positions");
        String format = gui.string(MENU + ".top.line", "<position>. <name> - <total>");
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            TopEntry entry = entries.get(i);
            String position = i < positions.size() ? positions.get(i) : String.valueOf(i + 1);
            lines.add(format.replace("<position>", position)
                    .replace("<name>", entry.name())
                    .replace("<total>", ctx.formats().number(entry.total())));
        }
        return lines;
    }
}
