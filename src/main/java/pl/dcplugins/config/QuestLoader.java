package pl.dcplugins.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.hook.NexoHook;
import pl.dcplugins.model.Icon;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.model.Quest;
import pl.dcplugins.model.QuestCategory;
import pl.dcplugins.model.QuestChain;
import pl.dcplugins.model.Reward;
import pl.dcplugins.service.Formats;
import pl.dcplugins.util.PluginLogger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Wczytuje zadania z folderu {@code quests/}:
 * <pre>
 * quests/&lt;kategoria&gt;/category.yml   — ustawienia kategorii (nazwa, przycisk w menu głównym)
 * quests/&lt;kategoria&gt;/&lt;zadanie&gt;.yml  — jedno zadanie (łańcuch poziomów)
 * </pre>
 * Domyślne kategorie i zadania z jara zapisuje raz (pierwsze uruchomienie i nowe zadania z aktualizacji).
 */
public final class QuestLoader {

    private static final String FOLDER = "quests";
    /** Zarezerwowana nazwa pliku z ustawieniami kategorii. */
    public static final String CATEGORY_FILE = "category.yml";
    private static final String FALLBACK_MATERIAL = "PAPER";
    private static final String HEAD_MATERIAL = "PLAYER_HEAD";
    private static final int NO_ORDER = Integer.MAX_VALUE;

    /** Domyślne pliki z jara: kategoria → zadania. */
    private static final List<List<String>> DEFAULTS = List.of(
            List.of("gornik", "ziemia", "kamien", "wegiel", "zelazo", "zloto", "diament",
                    "miedz", "redstone", "lapis", "szmaragd", "kwarc", "netheryt",
                    "piasek", "netherrack", "obsydian", "ametyst",
                    "granit", "dioryt", "andezyt", "tuf", "kalcyt", "zwir", "glina", "lod",
                    "jasnoglaz", "bazalt", "czernit", "piasek-dusz", "kamien-endu", "terakota",
                    "sztabki-zelaza", "sztabki-zlota", "sztabki-miedzi", "szklo", "zaklety-kilof",
                    "zuzyte-kilofy", "pochodnie", "piaskowiec", "magma", "tnt",
                    "kamienne-cegly", "piece", "kamieniarz", "cegielnia", "netherowe-cegly", "zelazne-wyroby",
                    "szyny", "wagoniki", "kowadla", "latarnie", "lawa", "oswietlenie", "wytrzymaly-kilof",
                    "naprawa-kilofa", "zuzyte-lopaty", "zakleta-lopata", "wytrzymala-lopata", "zapasy-wegla",
                    "geody", "nacieki", "bujne-jaskinie", "sculk", "purpur", "zlocony-czernit", "forteca",
                    "snieg", "bloto", "darn", "nylium", "saper", "bloki-miedzi", "leje", "kowal-kilofow",
                    "kowal-lopat", "recykling", "odlamki-netherytu", "sztabki-netherytu", "zyly-rud",
                    "skamienialosci", "spawnery"),
            List.of("rolnik", "borowik", "pszenica", "marchew", "ziemniaki", "krowy", "mleko",
                    "buraki", "arbuz", "dynia", "trzcina", "owce", "kurczaki",
                    "kakao", "brodawki", "jagody", "swinie",
                    "kaktus", "muchomor", "chleb", "ciasto", "ciastka", "placek-dyniowy", "cukier",
                    "lisy", "zupa-grzybowa", "zlota-marchew", "lampiony", "pieczone-ziemniaki", "stek",
                    "wieprzowina", "pieczony-kurczak", "lamy", "zlote-jablka", "owce-rozmnazanie",
                    "kroliki", "kozy", "pszczoly", "konie", "glodomor", "handlarz",
                    "rzut-jajkami", "zbieranie-jajek", "jezdziec", "swinski-jezdziec", "dosiadanie",
                    "nawadnianie", "siew-pszenicy", "siew-marchwi", "siew-ziemniakow", "siew-burakow",
                    "kawalki-arbuza", "tajemnicza-zupa", "pradawne-rosliny", "zielarz", "miod", "ule", "zlota-uczta",
                    "barszcz", "potrawka-z-krolika", "pieczona-baranina", "pieczony-krolik", "nawoz",
                    "papiernia", "mleko-kozie", "muuuchomory", "hodowla-koni", "wielblady", "pandy",
                    "pancerniki", "weszyciele", "targ-rolny", "chleb-powszedni", "sadownik", "swiecace-jagody",
                    "zapas-nasion", "miesozerca", "marchewka-na-patyku", "wielkie-zniwa", "zuzyta-motyka",
                    "zaklete-motyki"),
            List.of("drwal", "dab", "brzoza", "swierk", "ciemny-dab", "sadzonki",
                    "dzungla", "akacja", "wisnia", "namorzyn", "karmazyn", "deski",
                    "blady-dab", "bambus", "wegiel-drzewny", "skrzynie",
                    "liscie", "pulpity", "patyki", "plotki", "furtki", "drzwi", "klapy", "schody",
                    "polplyty", "stoly-rzemieslnicze", "lodki", "polki-na-ksiazki", "drabiny",
                    "tabliczki", "kompostery", "warsztaty", "miski", "lukarz", "zaklety-topor",
                    "zuzyte-topory", "plyty-naciskowe", "netherowe-liscie", "winorosl",
                    "korzenie-namorzynu", "guziki",
                    "tepa-siekiera", "naprawa-siekiery", "kowal-siekier", "egzotyczne-sadzonki",
                    "netherowe-grzyby", "okorowane-pnie", "bambusowe-deski", "netherowe-deski",
                    "deski-bladego-debu", "drewno", "lodki-ze-skrzynia", "wiszace-tabliczki", "rzezbione-regaly",
                    "instrumenty", "tarcze", "ciesla", "budowniczy-chat", "ogniska", "lozka", "obrazy", "stojaki",
                    "drewniane-narzedzia", "olbrzymie-grzyby", "blady-mech", "skrzypiace-serca", "dzikie-ule",
                    "zbieracz-sadzonek", "mistrz-drwali", "rusztowania", "ogrodzenia", "nozyce", "drzewa-kresu",
                    "netherowe-pnacza", "azalie", "montaz-drzwi", "montaz-schodow", "zbieracz-patykow",
                    "wisniowe-platki", "magazyny", "skrzynie-pulapki"),
            List.of("rybak", "polow", "dorsz", "losos", "wedka",
                    "tropikalna", "rozdymka", "skarby", "pieczona-ryba", "smakosz",
                    "smieci", "kalamarnice", "straznik", "zolwie",
                    "wodorosty", "trawa-morska", "ogorki-morskie", "koralowce", "pryzmaryn",
                    "suszone-wodorosty", "latarnie-morskie", "wedkarz", "zuzyte-wedki",
                    "naprawa-wedki", "surowe-ryby", "aksolotle", "zaby", "utopce", "lowca-ryb",
                    "trojzab", "swiecace-kalamarnice", "wodorostowy-przysmak", "zolwia-skorupa",
                    "pryzmarynowe-cegly", "ksiegi", "muszle", "siodla", "znaczniki",
                    "tropikalny-przysmak", "przewodnik", "prastary-straznik",
                    "plywak", "zeglarz", "fala-plywowa", "akwarysta", "opiekun-aksolotli", "kijanki",
                    "zmeczona-wedka", "wysluzony-trojzab", "naprawa-trojzebu", "morski-wojownik", "atrament",
                    "sadzenie-korali", "koralowe-ogrody", "gabki", "suszenie-gabek", "odwazny-smakosz",
                    "morskie-rany", "odlamki-pryzmarynu", "skorupy-zolwi", "wiadra", "mistrz-polowu",
                    "zatopione-luki", "zatopione-wedki", "stare-buty", "lilie-wodne", "kosci-z-dna", "ogrod-wodny",
                    "targ-rybny", "zabie-swiatla", "zbieracz-wodorostow", "oswietlenie-monumentu",
                    "oblezenie-monumentu", "splatane-zylki", "butelki-w-wodzie", "swiecace-ramki",
                    "sadzenie-wodorostow", "podwodne-oswietlenie", "budowniczy-atlantydy", "zolwi-helm",
                    "zaklety-helm"),
            List.of("lowca", "swinia", "zombie", "szkielet", "pajak", "creeper", "enderman",
                    "slime", "czarownica", "blaze", "wither-szkielet", "fantom", "lucznik",
                    "piglin", "ghast", "rozbojnik", "shulker",
                    "rybik", "dreczyciel", "hoglin", "breeze", "warden", "wither", "smok",
                    "skrzypiel", "rzeznik", "owce", "kurczaki", "kroliki", "wilki", "koty", "papugi",
                    "zadawanie-obrazen", "zaklety-miecz", "zuzyte-miecze", "strzaly", "nocny-patrol",
                    "zaklety-luk", "naprawa-broni", "doswiadczenie", "pogromca",
                    "twardziel", "niesmiertelny", "poscig", "skradanie", "zahartowane-ostrze", "napieta-cieciwa",
                    "pancerny", "tarczownik", "kusznik", "pustynne-zombie", "tulacze", "bagienne-szkielety",
                    "jaskiniowe-pajaki", "kostki-magmy", "brutale", "zombifikowane-pigliny", "przywolywacze",
                    "bestie", "obroncy", "grabiezcy", "niedzwiedzie-polarne", "lowca-glow", "bossowie",
                    "gladiator", "wybuchowy", "pod-ostrzalem", "zatrute-groty", "platnerz", "zbrojmistrz",
                    "zakleta-zbroja", "naprawa-zbroi", "zniszczona-zbroja", "zgnile-mieso", "proch",
                    "perly-kresu", "rozdzki-plomyka", "lzy-ghasta", "czaszki-withera", "totemy",
                    "podniebny-lowca"));

    /** Lista domyślnych plików, które już raz zapisano — usunięte przez właściciela nie wracają. */
    private static final String INSTALLED_FILE = ".defaults";

    private record LoadedChain(int order, String fileName, QuestChain chain) {}

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private final ConfigManager config;
    private final Formats formats;

    public QuestLoader(JavaPlugin plugin, PluginLogger logger, ConfigManager config, Formats formats) {
        this.plugin = plugin;
        this.logger = logger;
        this.config = config;
        this.formats = formats;
    }

    public List<QuestCategory> load() {
        File root = new File(plugin.getDataFolder(), FOLDER);
        saveDefaults(root);
        File[] folders = root.listFiles(File::isDirectory);
        if (folders == null) return List.of();
        Arrays.sort(folders, Comparator.comparing(File::getName));

        long defaultCooldown = formats.parseCooldown(config.defaultCooldown(), 0, "config.yml quests.default-cooldown");
        List<QuestCategory> categories = new ArrayList<>();
        for (File folder : folders) {
            QuestCategory category = readCategory(folder, defaultCooldown);
            if (category == null) continue;
            if (category.chains().isEmpty()) {
                logger.warn(FOLDER + "/" + folder.getName() + ": kategoria nie ma żadnych zadań — pominięta.");
                continue;
            }
            categories.add(category);
        }
        int quests = categories.stream().mapToInt(QuestCategory::questCount).sum();
        logger.debug("Wczytano " + categories.size() + " kategorii i " + quests + " zadań.");
        return List.copyOf(categories);
    }

    /**
     * Zapisuje domyślne pliki z jara, których jeszcze nigdy nie zapisano (pierwsze uruchomienie albo nowe
     * zadania z aktualizacji). Zapisane trafiają do {@code quests/.defaults}, więc plik usunięty przez
     * właściciela serwera nie wraca przy kolejnym starcie.
     */
    private void saveDefaults(File root) {
        File installedFile = new File(root, INSTALLED_FILE);
        Set<String> installed = new LinkedHashSet<>();
        try {
            if (installedFile.exists()) {
                for (String line : Files.readAllLines(installedFile.toPath(), StandardCharsets.UTF_8)) {
                    if (!line.isBlank()) installed.add(line.trim());
                }
            }
        } catch (IOException e) {
            logger.warn("Nie udało się odczytać " + FOLDER + "/" + INSTALLED_FILE + ": " + e.getMessage());
            return; // bez listy nie wiadomo, co właściciel usunął — lepiej nic nie zapisywać
        }

        boolean changed = false;
        for (List<String> entry : DEFAULTS) {
            String category = entry.getFirst();
            String categoryFile = category + "/" + CATEGORY_FILE;
            // Kategoria usunięta przez właściciela — nie odtwarzaj jej folderu przez nowe zadania
            if (installed.contains(categoryFile) && !new File(root, categoryFile).exists()) continue;
            List<String> files = new ArrayList<>();
            files.add(categoryFile);
            for (String chain : entry.subList(1, entry.size())) files.add(category + "/" + chain + ".yml");
            for (String path : files) {
                if (installed.contains(path)) continue;
                if (!new File(root, path).exists()) {
                    plugin.saveResource(FOLDER + "/" + path, false);
                    logger.debug("Zapisano domyślny plik " + FOLDER + "/" + path + ".");
                }
                installed.add(path);
                changed = true;
            }
        }
        if (!changed) return;
        try {
            Files.write(installedFile.toPath(), installed, StandardCharsets.UTF_8);
        } catch (IOException e) {
            logger.warn("Nie udało się zapisać " + FOLDER + "/" + INSTALLED_FILE + ": " + e.getMessage());
        }
    }

    // --- kategoria ---

    private @Nullable QuestCategory readCategory(File folder, long defaultCooldown) {
        String id = folder.getName().toLowerCase(Locale.ROOT);
        String where = FOLDER + "/" + folder.getName() + "/" + CATEGORY_FILE;
        if (!new File(folder, CATEGORY_FILE).exists()) {
            logger.warn(where + ": brak pliku ustawień kategorii — folder pominięty.");
            return null;
        }
        YamlConfiguration yaml = loadYaml(where, "menu.lore");
        ConfigurationSection menu = yaml.getConfigurationSection("menu");
        Icon icon = menu == null ? new Icon(FALLBACK_MATERIAL, null, -1, null)
                : Icons.read(menu, FALLBACK_MATERIAL, where + " menu", logger);
        QuestCategory category = new QuestCategory(id,
                yaml.getString("name", id.toUpperCase(Locale.ROOT)),
                menu == null ? -1 : menu.getInt("slot", -1),
                icon,
                menu == null ? id : menu.getString("name", id),
                menu == null ? List.of() : menu.getStringList("lore"),
                yaml.getString("title", ""));

        long categoryCooldown = formats.parseCooldown(yaml.getString("cooldown"), defaultCooldown, where + " cooldown");
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml")
                && !name.equalsIgnoreCase(CATEGORY_FILE));
        if (files == null) return category;

        List<LoadedChain> chains = new ArrayList<>();
        for (File file : files) {
            String chainId = file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT);
            String chainWhere = FOLDER + "/" + folder.getName() + "/" + file.getName();
            YamlConfiguration chainYaml = loadYaml(chainWhere, "levels", "filter");
            QuestChain chain = readChain(category, chainId, chainYaml, chainWhere, categoryCooldown);
            if (chain != null && !chain.levels().isEmpty()) {
                chains.add(new LoadedChain(chainYaml.getInt("order", NO_ORDER), file.getName(), chain));
            }
        }
        chains.sort(Comparator.comparingInt(LoadedChain::order).thenComparing(LoadedChain::fileName));
        for (LoadedChain loaded : chains) category.addChain(loaded.chain());
        return category;
    }

    /**
     * Plik z jara (domyślny) dostaje brakujące klucze i migrację; własne pliki właściciela serwera są czytane
     * bez zmian. Sekcje {@code freeSections} (np. poziomy) są w pełni w rękach właściciela.
     */
    private YamlConfiguration loadYaml(String resource, String... freeSections) {
        if (plugin.getResource(resource) != null) {
            return YamlFiles.load(plugin, logger, resource, null, freeSections);
        }
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(new File(plugin.getDataFolder(), resource));
        } catch (Exception e) {
            logger.warn("Błąd składni w " + resource + ": " + e.getMessage());
        }
        return yaml;
    }

    // --- zadanie (łańcuch poziomów) ---

    private @Nullable QuestChain readChain(QuestCategory category, String id, YamlConfiguration yaml, String where,
                                           long categoryCooldown) {
        ObjectiveType type;
        try {
            type = ObjectiveType.valueOf(yaml.getString("type", "").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            logger.warn(where + " type: nieznany typ " + yaml.getString("type") + " — zadanie pominięte. Typy: "
                    + Arrays.toString(ObjectiveType.values()));
            return null;
        }
        String head = yaml.getString("head", "").trim();
        String material = head.isEmpty()
                ? material(yaml.getString("material"), FALLBACK_MATERIAL, where + " material")
                : HEAD_MATERIAL;
        QuestChain chain = new QuestChain(id, category, yaml.getString("name", id.toUpperCase(Locale.ROOT)), type,
                filter(type, yaml.getStringList("filter"), where + " filter"),
                yaml.getString("description", ""), material, head.isEmpty() ? null : head);

        long chainCooldown = formats.parseCooldown(yaml.getString("cooldown"), categoryCooldown, where + " cooldown");
        ConfigurationSection levels = yaml.getConfigurationSection("levels");
        if (levels == null) {
            logger.warn(where + ": brak sekcji levels — zadanie pominięte.");
            return chain;
        }
        int level = 0;
        for (String key : levels.getKeys(false)) {
            ConfigurationSection lvl = levels.getConfigurationSection(key);
            if (lvl == null) continue;
            String lvlWhere = where + " levels." + key;
            long amount = lvl.getLong("amount", 0);
            if (amount <= 0) {
                logger.warn(lvlWhere + ".amount: musi być większe od 0 — poziom pominięty.");
                continue;
            }
            level++;
            String levelMaterial = lvl.contains("material")
                    ? material(lvl.getString("material"), material, lvlWhere + ".material") : null;
            Reward reward = new Reward(Math.max(0, lvl.getDouble("money", 0)), lvl.getStringList("commands"),
                    lvl.getStringList("rewards"));
            chain.addLevel(new Quest(category.id() + ":" + id + ":" + level, chain, level, amount,
                    formats.parseCooldown(lvl.getString("cooldown"), chainCooldown, lvlWhere + ".cooldown"),
                    reward, levelMaterial));
        }
        return chain;
    }

    private Set<String> filter(ObjectiveType type, List<String> values, String where) {
        Set<String> result = new LinkedHashSet<>();
        for (String raw : values) {
            String value = raw.trim();
            switch (type.filterKind()) {
                case MATERIAL -> {
                    if (NexoHook.isNexoId(value)) {
                        // Przedmiot / blok / mebel Nexo — Nexo wczytuje je asynchronicznie, więc bez sprawdzania id
                        result.add(NexoHook.normalize(value));
                        continue;
                    }
                    Material material = Material.matchMaterial(value);
                    if (material == null) logger.warn(where + ": nieznany materiał " + raw);
                    else result.add(material.name());
                }
                case ENTITY -> {
                    try {
                        result.add(EntityType.valueOf(value.toUpperCase(Locale.ROOT)).name());
                    } catch (IllegalArgumentException e) {
                        logger.warn(where + ": nieznany mob " + raw);
                    }
                }
                case TEXT -> result.add(value.toLowerCase(Locale.ROOT));
                case NONE -> logger.warn(where + ": typ " + type + " nie używa filtra — wpis " + raw + " pominięty.");
            }
        }
        return result;
    }

    private String material(@Nullable String name, String fallback, String where) {
        if (name == null || name.isBlank()) return fallback;
        if (NexoHook.isNexoId(name.trim())) return NexoHook.normalize(name.trim()); // sprawdzane przy budowaniu ikony
        Material material = Material.matchMaterial(name.trim());
        if (material == null || !material.isItem()) {
            logger.warn(where + ": nieznany materiał " + name + ", użyto " + fallback);
            return fallback;
        }
        return material.name();
    }
}
