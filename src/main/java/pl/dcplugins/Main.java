package pl.dcplugins;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.command.QuestCommand;
import pl.dcplugins.config.CommandSettings;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.config.MessagesManager;
import pl.dcplugins.config.QuestLoader;
import pl.dcplugins.gui.MenuContext;
import pl.dcplugins.gui.MenuItems;
import pl.dcplugins.gui.MenuService;
import pl.dcplugins.gui.QuestRenderer;
import pl.dcplugins.hook.NexoHook;
import pl.dcplugins.hook.NexoObjectiveListener;
import pl.dcplugins.hook.PlaceholderApiHook;
import pl.dcplugins.hook.VaultHook;
import pl.dcplugins.listener.BlockObjectiveListener;
import pl.dcplugins.listener.EntityObjectiveListener;
import pl.dcplugins.listener.ItemObjectiveListener;
import pl.dcplugins.listener.MenuListener;
import pl.dcplugins.listener.MovementObjectiveListener;
import pl.dcplugins.listener.PlayerListener;
import pl.dcplugins.listener.PlayerObjectiveListener;
import pl.dcplugins.service.Formats;
import pl.dcplugins.service.MessageService;
import pl.dcplugins.service.ObjectKeys;
import pl.dcplugins.service.PlacedBlockTracker;
import pl.dcplugins.service.PlayerDataService;
import pl.dcplugins.service.QuestPlaceholders;
import pl.dcplugins.service.QuestRegistry;
import pl.dcplugins.service.QuestService;
import pl.dcplugins.service.QuestTexts;
import pl.dcplugins.service.RewardService;
import pl.dcplugins.service.SoundService;
import pl.dcplugins.service.TopService;
import pl.dcplugins.service.TrackingService;
import pl.dcplugins.storage.Database;
import pl.dcplugins.storage.PlayerRepository;
import pl.dcplugins.util.PluginLogger;

public final class Main extends JavaPlugin {

    private static final String DETECTED_FORMAT =
            "<#FFAC27>Detected<dark_gray>:</dark_gray> <color:#05fa11><plugin> <dark_gray>(</dark_gray><white><version><dark_gray>)</dark_gray>";

    private PluginLogger logger;
    private ConfigManager config;
    private MessagesManager messagesManager;
    private GuiConfig gui;
    private Formats formats;
    private PlaceholderApiHook papi;
    private Database database;
    private QuestRegistry registry;
    private PlayerDataService players;
    private TrackingService tracking;
    private TopService top;
    private MenuService menus;

    @Override
    public void onEnable() {
        logger = new PluginLogger(getComponentLogger());

        config = new ConfigManager(this, logger);
        config.load();
        CommandSettings commandSettings = new CommandSettings(this, logger);
        commandSettings.load();
        messagesManager = new MessagesManager(this, logger);
        messagesManager.load();
        gui = new GuiConfig(this, logger);
        gui.load();
        formats = new Formats(config, logger);

        database = new Database(this, logger);
        if (!database.open(config.databaseFile())) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        PlayerRepository repository = new PlayerRepository(database);

        VaultHook economy = new VaultHook(this);
        papi = new PlaceholderApiHook(this, logger, config);
        NexoHook nexo = new NexoHook(getServer().getPluginManager());
        ObjectKeys keys = new ObjectKeys(nexo);
        MessageService messages = new MessageService(messagesManager, papi, logger);
        SoundService sounds = new SoundService(config, logger);
        QuestTexts texts = new QuestTexts(messagesManager, formats);

        registry = new QuestRegistry(new QuestLoader(this, logger, config, formats));
        registry.reload();

        players = new PlayerDataService(this, repository, config, logger);
        players.start();
        tracking = new TrackingService(this, config, players, registry, texts, messages);
        tracking.start();
        QuestService quests = new QuestService(registry, players, new RewardService(economy, logger), tracking, texts,
                messages, sounds, formats, config, logger);
        top = new TopService(this, repository, players, config);
        top.start();

        papi.registerExpansion(new QuestPlaceholders(players, registry, quests, texts, top, formats));
        logDetectedIntegrations(economy, papi, nexo);

        MenuItems items = new MenuItems(gui, papi, nexo);
        QuestRenderer renderer = new QuestRenderer(gui, items, quests, texts, formats, sounds);
        menus = new MenuService(new MenuContext(gui, items, renderer, quests, players, registry, texts, formats,
                messages, sounds, top));

        QuestCommand command = new QuestCommand(menus, quests, registry, players, texts, messages, commandSettings,
                this::reloadPlugin);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> command.register(event.registrar()));

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new MenuListener(config), this);
        pm.registerEvents(new PlayerListener(players), this);
        PlacedBlockTracker placed = new PlacedBlockTracker(this);
        BlockObjectiveListener blocks = new BlockObjectiveListener(quests, placed, config, keys);
        pm.registerEvents(blocks, this);
        // Klasy zdarzeń Nexo istnieją tylko z Nexo — listener ładowany wyłącznie, gdy hook się połączył
        if (nexo.available()) pm.registerEvents(new NexoObjectiveListener(this, quests, blocks, config), this);
        pm.registerEvents(new EntityObjectiveListener(quests, keys), this);
        pm.registerEvents(new ItemObjectiveListener(quests, placed, config, keys), this);
        pm.registerEvents(new PlayerObjectiveListener(quests), this);
        pm.registerEvents(new MovementObjectiveListener(quests), this);

        // Gracze już online (np. włączenie pluginu bez restartu)
        for (Player player : getServer().getOnlinePlayers()) players.load(player);
    }

    @Override
    public void onDisable() {
        if (menus != null) menus.closeAll();
        if (tracking != null) tracking.stop();
        if (top != null) top.stop();
        if (players != null) players.stop();
        if (database != null) database.close();
    }

    /** Przeładowanie config.yml, messages.yml, menus/*.yml i quests/. Komendy i plik bazy wymagają restartu. */
    private void reloadPlugin() {
        menus.closeAll();
        config.load();
        formats.reload();
        messagesManager.load();
        gui.load();
        papi.reload();
        registry.reload();
        players.start();
        tracking.start();
        top.start();
        logger.debug("Konfiguracja przeładowana.");
    }

    /** Wypisuje w konsoli integracje, z których plugin faktycznie korzysta. */
    private void logDetectedIntegrations(VaultHook economy, PlaceholderApiHook papi, NexoHook nexo) {
        if (economy.available()) logDetected(VaultHook.PLUGIN_NAME);
        if (papi.available()) logDetected(PlaceholderApiHook.PLUGIN_NAME);
        if (nexo.available()) logDetected(NexoHook.PLUGIN_NAME);
    }

    private void logDetected(String name) {
        Plugin plugin = getServer().getPluginManager().getPlugin(name);
        if (plugin == null) return;
        logger.info(MiniMessage.miniMessage().deserialize(DETECTED_FORMAT,
                Placeholder.unparsed("plugin", plugin.getName()),
                Placeholder.unparsed("version", plugin.getPluginMeta().getVersion())));
    }
}
