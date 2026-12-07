package pl.dcplugins.storage;

import org.bukkit.plugin.java.JavaPlugin;
import pl.dcplugins.util.PluginLogger;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Jeden plik SQLite dla całego pluginu: połączenie, tabele i kolejka zadań w tle (jeden wątek, po kolei).
 * Wszystkie odczyty i zapisy podczas gry idą przez {@link #run}, więc połączenie nigdy nie jest używane równolegle.
 */
public final class Database {

    private static final int SCHEMA_VERSION = 1;
    private static final int CLOSE_TIMEOUT_SECONDS = 10;

    @FunctionalInterface
    public interface SqlTask {
        void run(Connection connection) throws SQLException;
    }

    private final JavaPlugin plugin;
    private final PluginLogger logger;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "dcQuests-DB");
        thread.setDaemon(true);
        return thread;
    });
    private Connection connection;

    public Database(JavaPlugin plugin, PluginLogger logger) {
        this.plugin = plugin;
        this.logger = logger;
    }

    public boolean open(String fileName) {
        try {
            File folder = plugin.getDataFolder();
            if (!folder.exists() && !folder.mkdirs()) {
                logger.error("Nie udało się utworzyć folderu pluginu.");
                return false;
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + new File(folder, fileName).getAbsolutePath());
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS players (
                            uuid TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            total INTEGER NOT NULL DEFAULT 0,
                            tracked TEXT
                        )""");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS quest_progress (
                            uuid TEXT NOT NULL,
                            quest TEXT NOT NULL,
                            progress INTEGER NOT NULL,
                            PRIMARY KEY (uuid, quest)
                        )""");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS quest_completions (
                            uuid TEXT NOT NULL,
                            quest TEXT NOT NULL,
                            times INTEGER NOT NULL,
                            last_completed INTEGER NOT NULL,
                            PRIMARY KEY (uuid, quest)
                        )""");
                st.execute("CREATE INDEX IF NOT EXISTS idx_players_total ON players(total DESC)");
                st.execute("PRAGMA user_version=" + SCHEMA_VERSION);
            }
            return true;
        } catch (SQLException e) {
            logger.error("Nie udało się otworzyć bazy danych " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    /** Zadanie w tle — wykonują się po kolei w jednym wątku. */
    public void run(String description, SqlTask task) {
        if (worker.isShutdown()) return;
        worker.execute(() -> {
            try {
                task.run(connection);
            } catch (SQLException e) {
                logger.error("Błąd bazy danych (" + description + "): " + e.getMessage());
            }
        });
    }

    /** Czeka na zapisanie zaległych zmian i zamyka bazę. */
    public void close() {
        worker.shutdown();
        try {
            if (!worker.awaitTermination(CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                logger.warn("Nie wszystkie zmiany zostały zapisane w bazie przed wyłączeniem.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            logger.warn("Błąd zamykania bazy: " + e.getMessage());
        }
    }
}
