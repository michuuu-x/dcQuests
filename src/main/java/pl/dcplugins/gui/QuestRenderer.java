package pl.dcplugins.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestState;
import pl.dcplugins.service.Formats;
import pl.dcplugins.service.QuestService;
import pl.dcplugins.service.QuestTexts;
import pl.dcplugins.service.SoundService;
import pl.dcplugins.util.Placeholders;

import java.util.ArrayList;
import java.util.List;

/**
 * Przedmiot zadania w menu (sekcja {@code quest} w {@code menus/category.yml}) i obsługa kliknięć w niego.
 * Wspólne dla menu kategorii i menu rozpoczętych zadań.
 */
public final class QuestRenderer {

    private static final String SECTION = "category.quest";

    private final GuiConfig gui;
    private final MenuItems items;
    private final QuestService quests;
    private final QuestTexts texts;
    private final Formats formats;
    private final SoundService sounds;

    public QuestRenderer(GuiConfig gui, MenuItems items, QuestService quests, QuestTexts texts, Formats formats,
                         SoundService sounds) {
        this.gui = gui;
        this.items = items;
        this.quests = quests;
        this.texts = texts;
        this.formats = formats;
        this.sounds = sounds;
    }

    public ItemStack render(Player viewer, PlayerData data, Quest quest) {
        QuestState state = quests.state(data, quest);
        Placeholders values = values(data, quest, state);
        return switch (state) {
            case AVAILABLE, ACTIVE -> {
                String key = state == QuestState.ACTIVE ? "active" : "available";
                yield items.build(viewer, quest.icon(), null,
                        gui.string(SECTION + ".name", "<quest>"), gui.lines(SECTION + ".lore." + key), values);
            }
            case LOCKED -> stateButton(viewer, "locked", quest, values);
            case COOLDOWN -> stateButton(viewer, "cooldown", quest, values);
            case COMPLETED -> stateButton(viewer, "completed", quest, values);
        };
    }

    private ItemStack stateButton(Player viewer, String key, Quest quest, Placeholders values) {
        GuiConfig.Button button = gui.button(SECTION + "." + key);
        if (button == null) return items.build(viewer, quest.icon(), null, "<quest>", List.of(), values);
        return items.button(viewer, button, quest.iconMaterial(), values);
    }

    private Placeholders values(PlayerData data, Quest quest, QuestState state) {
        long progress = data.progress(quest.id());
        Placeholders values = texts.placeholders(quest, progress);
        int times = data.completedCount(quest.id());
        values.raw("completion-status", times == 0
                ? gui.string(SECTION + ".completion-status.never", "")
                : gui.string(SECTION + ".completion-status.done", "").replace("<times>", formats.number(times)));

        String rewardLine = gui.string(SECTION + ".reward-line", "<reward>");
        List<String> rewards = new ArrayList<>();
        if (quest.reward().display().isEmpty()) rewards.addAll(gui.lines(SECTION + ".no-rewards"));
        for (String reward : quest.reward().display()) rewards.add(rewardLine.replace("<reward>", reward));
        values.lines("rewards", rewards);

        if (state == QuestState.ACTIVE) {
            boolean tracked = quest.id().equals(data.tracked());
            values.lines("track-lines", gui.lines(SECTION + ".track-lines." + (tracked ? "tracked" : "untracked")));
        }
        if (state == QuestState.LOCKED && quest.previous() != null) {
            values.raw("required-quest", texts.name(quest.previous()));
        }
        if (state == QuestState.COOLDOWN) {
            values.text("time", formats.duration(quests.cooldownLeft(data, quest)));
        }
        return values;
    }

    /**
     * Kliknięcie w zadanie: lewy = rozpocznij, scroll / Shift + lewy = śledź, prawy = anuluj.
     *
     * @return {@code true}, gdy coś się zmieniło i menu trzeba odświeżyć
     */
    public boolean click(Player player, PlayerData data, Quest quest, ClickType click) {
        QuestState state = quests.state(data, quest);
        if (state == QuestState.ACTIVE) {
            if (click == ClickType.MIDDLE || click == ClickType.SHIFT_LEFT) {
                quests.toggleTrack(player, data, quest);
                return true;
            }
            if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                quests.cancel(player, data, quest);
                return true;
            }
            return false;
        }
        if (click == ClickType.LEFT || click == ClickType.SHIFT_LEFT) {
            quests.start(player, data, quest);
            return true;
        }
        if (state == QuestState.LOCKED) sounds.play(player, "error");
        return false;
    }
}
