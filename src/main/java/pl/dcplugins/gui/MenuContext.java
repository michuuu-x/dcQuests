package pl.dcplugins.gui;

import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.service.Formats;
import pl.dcplugins.service.MessageService;
import pl.dcplugins.service.PlayerDataService;
import pl.dcplugins.service.QuestRegistry;
import pl.dcplugins.service.QuestService;
import pl.dcplugins.service.QuestTexts;
import pl.dcplugins.service.SoundService;
import pl.dcplugins.service.TopService;

/** Zależności wspólne dla wszystkich menu (żeby konstruktory menu nie miały po kilkanaście parametrów). */
public record MenuContext(GuiConfig gui, MenuItems items, QuestRenderer renderer, QuestService quests,
                          PlayerDataService players, QuestRegistry registry, QuestTexts texts, Formats formats,
                          MessageService messages, SoundService sounds, TopService top) {}
