package pl.dcplugins.service;

import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.util.PluginLogger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Wygląd liczb, kwot i czasu ({@code number-formatting}, {@code time}) oraz odczyt czasów odnowy z plików zadań.
 * Każda liczba pokazywana graczom przechodzi przez tę klasę.
 */
public final class Formats {

    private static final long SECOND = 1000L;
    private static final long MINUTE = 60 * SECOND;
    private static final long HOUR = 60 * MINUTE;
    private static final long DAY = 24 * HOUR;
    private static final Pattern DURATION_PART = Pattern.compile("(\\d+)\\s*([dhms])");

    private static final int MODE_FORMATTED = 0;
    private static final int MODE_SHORT = 1;
    private static final int MODE_RAW = 2;
    private static final String DEFAULT_PATTERN = "#,###.##";
    /** Miejsca po przecinku w trybie short (np. 1.25K). */
    private static final int SHORT_FRACTION_DIGITS = 2;

    /** Odnowa „jednorazowe” — zadania nie da się powtórzyć. */
    public static final long NEVER = -1;

    private final ConfigManager config;
    private final PluginLogger logger;
    private int mode = MODE_SHORT;
    private DecimalFormat formatted = new DecimalFormat(DEFAULT_PATTERN, DecimalFormatSymbols.getInstance(Locale.US));
    private NumberFormat compact = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);

    public Formats(ConfigManager config, PluginLogger logger) {
        this.config = config;
        this.logger = logger;
        reload();
    }

    /** Odczyt sekcji {@code number-formatting} (start i przeładowanie). */
    public void reload() {
        mode = config.numberMode();
        if (mode < MODE_FORMATTED || mode > MODE_RAW) {
            logger.warn("config.yml number-formatting.mode: nieznany tryb " + mode + ", użyto 1 (short).");
            mode = MODE_SHORT;
        }
        try {
            formatted = new DecimalFormat(config.numberPattern(), DecimalFormatSymbols.getInstance(Locale.US));
        } catch (IllegalArgumentException e) {
            logger.warn("config.yml number-formatting.formatted: nieprawidłowy wzór " + config.numberPattern()
                    + ", użyto " + DEFAULT_PATTERN + ".");
            formatted = new DecimalFormat(DEFAULT_PATTERN, DecimalFormatSymbols.getInstance(Locale.US));
        }
        formatted.setRoundingMode(RoundingMode.HALF_UP);
        Locale locale = Locale.forLanguageTag(config.shortLocale().replace('_', '-'));
        compact = NumberFormat.getCompactNumberInstance(locale, NumberFormat.Style.SHORT);
        compact.setMaximumFractionDigits(SHORT_FRACTION_DIGITS);
        compact.setRoundingMode(RoundingMode.HALF_UP);
    }

    /** Kwota: liczba w trybie z {@code number-formatting} i symbol waluty, np. {@code 1.5K⛃}. */
    public String money(double amount) {
        return number(amount) + config.currencySymbol();
    }

    /** Liczba w trybie z {@code number-formatting.mode}. */
    public String number(double value) {
        return switch (mode) {
            case MODE_FORMATTED -> formatted.format(value);
            case MODE_RAW -> BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
            default -> compact.format(value);
        };
    }

    /** Czas w jednostkach z sekcji {@code time}, np. {@code 119h 59m}. Pokazuje dwie największe jednostki. */
    public String duration(long millis) {
        long left = Math.max(0, millis);
        long[] sizes = {DAY, HOUR, MINUTE, SECOND};
        String[] units = {"day", "hour", "minute", "second"};
        int first = sizes.length - 1;
        for (int i = 0; i < sizes.length; i++) {
            if (left >= sizes[i]) {
                first = i;
                break;
            }
        }
        // time.hours-only = true: bez dni, np. 119h 59m zamiast 4d 23h
        if (first == 0 && config.timeHoursOnly()) first = 1;
        long major = left / sizes[first];
        String text = major + config.timeUnit(units[first]);
        if (first + 1 < sizes.length) {
            long minor = (left % sizes[first]) / sizes[first + 1];
            if (minor > 0) text += config.timeSeparator() + minor + config.timeUnit(units[first + 1]);
        }
        return text;
    }

    /**
     * Czas odnowy z pliku zadań: {@code 120h}, {@code 2d 12h}, {@code 30m}, {@code 0} (od razu) albo {@code -1}
     * (jednorazowe). Zwraca milisekundy, {@link #NEVER} albo {@code fallback} przy błędzie.
     */
    public long parseCooldown(String text, long fallback, String where) {
        if (text == null || text.isBlank()) return fallback;
        String value = text.trim().toLowerCase(Locale.ROOT);
        if (value.equals("-1")) return NEVER;
        if (value.equals("0")) return 0;
        Matcher matcher = DURATION_PART.matcher(value);
        long total = 0;
        int matchedLength = 0;
        while (matcher.find()) {
            long amount = Long.parseLong(matcher.group(1));
            total += amount * switch (matcher.group(2)) {
                case "d" -> DAY;
                case "h" -> HOUR;
                case "m" -> MINUTE;
                default -> SECOND;
            };
            matchedLength += matcher.group().length();
        }
        if (matchedLength == 0 || matchedLength < value.replace(" ", "").length()) {
            logger.warn(where + ": nieprawidłowy czas odnowy " + text + " (np. 120h, 2d 12h, 0, -1)");
            return fallback;
        }
        return total;
    }
}
