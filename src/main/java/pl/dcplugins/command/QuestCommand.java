package pl.dcplugins.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.dcplugins.config.CommandSettings;
import pl.dcplugins.gui.MenuService;
import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.service.PlayerDataService;
import pl.dcplugins.service.QuestRegistry;
import pl.dcplugins.service.QuestService;
import pl.dcplugins.service.QuestTexts;
import pl.dcplugins.service.MessageService;
import pl.dcplugins.util.Placeholders;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/** Komenda /zadania (nazwy i aliasy z command-settings.yml). */
public final class QuestCommand {

    private static final String PERM_USE = "dcquests.use";
    private static final String PERM_ADMIN = "dcquests.admin";
    private static final String PERM_RELOAD = "dcquests.reload";

    private final MenuService menus;
    private final QuestService quests;
    private final QuestRegistry registry;
    private final PlayerDataService players;
    private final QuestTexts texts;
    private final MessageService messages;
    private final CommandSettings commands;
    private final Runnable reloadAction;

    public QuestCommand(MenuService menus, QuestService quests, QuestRegistry registry, PlayerDataService players,
                        QuestTexts texts, MessageService messages, CommandSettings commands, Runnable reloadAction) {
        this.menus = menus;
        this.quests = quests;
        this.registry = registry;
        this.players = players;
        this.texts = texts;
        this.messages = messages;
        this.commands = commands;
        this.reloadAction = reloadAction;
    }

    public void register(Commands registrar) {
        var main = Commands.literal(commands.name("main", "zadania"))
                .requires(src -> src.getSender().hasPermission(PERM_USE))
                .executes(ctx -> player(ctx.getSource().getSender(), menus::openMain));

        sub(main, "help", n -> Commands.literal(n).executes(ctx -> {
            messages.send(ctx.getSource().getSender(), "command.help");
            return Command.SINGLE_SUCCESS;
        }));
        sub(main, "active", n -> Commands.literal(n)
                .executes(ctx -> player(ctx.getSource().getSender(), p -> menus.openActive(p, 0))));
        sub(main, "category", n -> Commands.literal(n)
                .then(Commands.argument("kategoria", StringArgumentType.word())
                        .suggests(categorySuggestions())
                        .executes(ctx -> player(ctx.getSource().getSender(),
                                p -> openCategory(p, StringArgumentType.getString(ctx, "kategoria"))))));
        sub(main, "reload", n -> Commands.literal(n)
                .requires(src -> src.getSender().hasPermission(PERM_RELOAD))
                .executes(ctx -> {
                    reloadAction.run();
                    messages.send(ctx.getSource().getSender(), "command.reload");
                    return Command.SINGLE_SUCCESS;
                }));
        sub(main, "admin", n -> Commands.literal(n)
                .requires(src -> src.getSender().hasPermission(PERM_ADMIN))
                .then(Commands.literal(commands.subName("admin-reset"))
                        .then(Commands.argument("gracz", ArgumentTypes.player())
                                .executes(ctx -> {
                                    Player target = target(ctx.getSource(),
                                            ctx.getArgument("gracz", PlayerSelectorArgumentResolver.class));
                                    if (target != null) reset(ctx.getSource().getSender(), target);
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal(commands.subName("admin-complete"))
                        .then(Commands.argument("gracz", ArgumentTypes.player())
                                .then(Commands.argument("zadanie", StringArgumentType.greedyString())
                                        .suggests(questSuggestions())
                                        .executes(ctx -> {
                                            Player target = target(ctx.getSource(),
                                                    ctx.getArgument("gracz", PlayerSelectorArgumentResolver.class));
                                            if (target != null) complete(ctx.getSource().getSender(), target,
                                                    StringArgumentType.getString(ctx, "zadanie"));
                                            return Command.SINGLE_SUCCESS;
                                        })))));

        registrar.register(main.build(), commands.description("main"), commands.aliases("main"));
    }

    /** Podkomenda z nazwą i aliasami z command-settings.yml. */
    private void sub(LiteralArgumentBuilder<CommandSourceStack> parent, String key,
                     Function<String, LiteralArgumentBuilder<CommandSourceStack>> factory) {
        var built = factory.apply(commands.subName(key)).build();
        parent.then(built);
        for (String alias : commands.subAliases(key)) {
            parent.then(Commands.literal(alias).requires(built.getRequirement()).redirect(built)
                    .executes(built.getCommand()));
        }
    }

    private SuggestionProvider<CommandSourceStack> categorySuggestions() {
        return (ctx, builder) -> {
            String typed = builder.getRemainingLowerCase();
            for (QuestCategory category : registry.categories()) {
                if (category.id().startsWith(typed)) builder.suggest(category.id());
            }
            return builder.buildFuture();
        };
    }

    private SuggestionProvider<CommandSourceStack> questSuggestions() {
        return (ctx, builder) -> {
            String typed = builder.getRemainingLowerCase();
            for (String id : registry.questIds()) {
                if (id.startsWith(typed)) builder.suggest(id);
            }
            return builder.buildFuture();
        };
    }

    private int player(CommandSender sender, Consumer<Player> action) {
        if (sender instanceof Player player) action.accept(player);
        else messages.send(sender, "command.player-only");
        return Command.SINGLE_SUCCESS;
    }

    private void openCategory(Player player, String id) {
        QuestCategory category = registry.category(id.toLowerCase(Locale.ROOT));
        if (category == null) {
            messages.send(player, "command.unknown-category", Placeholders.create().text("category", id));
            return;
        }
        menus.openCategory(player, category, 0);
    }

    private Player target(CommandSourceStack source, PlayerSelectorArgumentResolver resolver) {
        try {
            List<Player> resolved = resolver.resolve(source);
            return resolved.isEmpty() ? null : resolved.getFirst();
        } catch (Exception e) {
            messages.send(source.getSender(), "command.player-not-found");
            return null;
        }
    }

    private void reset(CommandSender sender, Player target) {
        PlayerData data = players.get(target);
        Placeholders values = Placeholders.create().text("player", target.getName());
        if (data == null) {
            messages.send(sender, "command.player-not-loaded", values);
            return;
        }
        quests.reset(data);
        messages.send(sender, "command.admin-reset", values);
    }

    private void complete(CommandSender sender, Player target, String questId) {
        PlayerData data = players.get(target);
        Placeholders values = Placeholders.create().text("player", target.getName()).text("id", questId);
        if (data == null) {
            messages.send(sender, "command.player-not-loaded", values);
            return;
        }
        Quest quest = registry.quest(questId.trim().toLowerCase(Locale.ROOT));
        if (quest == null) {
            messages.send(sender, "command.unknown-quest", values);
            return;
        }
        quests.complete(target, data, quest);
        messages.send(sender, "command.admin-complete", values.raw("quest", texts.name(quest)));
    }
}
