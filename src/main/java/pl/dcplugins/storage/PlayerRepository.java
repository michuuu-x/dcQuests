package pl.dcplugins.storage;

import pl.dcplugins.model.PlayerData;
import pl.dcplugins.model.TopEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Odczyt i zapis danych zadań graczy. Wszystko wykonuje się w wątku bazy ({@link Database#run}). */
public final class PlayerRepository {

    private final Database database;

    public PlayerRepository(Database database) {
        this.database = database;
    }

    /** Wczytuje dane gracza w tle; {@code callback} dostaje gotowe dane (nadal w wątku bazy). */
    public void load(UUID uuid, String name, Consumer<PlayerData> callback) {
        database.run("wczytanie gracza " + name, connection -> {
            PlayerData data = new PlayerData(uuid, name);
            String id = uuid.toString();
            try (PreparedStatement ps = connection.prepareStatement("SELECT tracked, total FROM players WHERE uuid = ?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.loadPlayer(rs.getString("tracked"), rs.getInt("total"));
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT quest, progress FROM quest_progress WHERE uuid = ?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) data.loadActive(rs.getString("quest"), rs.getLong("progress"));
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT quest, times, last_completed FROM quest_completions WHERE uuid = ?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        data.loadCompletion(rs.getString("quest"), rs.getInt("times"), rs.getLong("last_completed"));
                    }
                }
            }
            callback.accept(data);
        });
    }

    /** Zapisuje zmiany gracza w tle (jedna transakcja). */
    public void save(PlayerData.Snapshot snapshot) {
        database.run("zapis gracza " + snapshot.name(), connection -> {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                write(connection, snapshot);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        });
    }

    private void write(Connection connection, PlayerData.Snapshot s) throws SQLException {
        String id = s.uuid().toString();
        if (s.player()) {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO players (uuid, name, total, tracked) VALUES (?, ?, ?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, total = excluded.total,
                    tracked = excluded.tracked""")) {
                ps.setString(1, id);
                ps.setString(2, s.name());
                ps.setInt(3, s.total());
                ps.setString(4, s.tracked());
                ps.executeUpdate();
            }
        }
        for (Map.Entry<String, Long> entry : s.progress().entrySet()) {
            if (entry.getValue() == null) {
                delete(connection, "quest_progress", id, entry.getKey());
                continue;
            }
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO quest_progress (uuid, quest, progress) VALUES (?, ?, ?)
                    ON CONFLICT(uuid, quest) DO UPDATE SET progress = excluded.progress""")) {
                ps.setString(1, id);
                ps.setString(2, entry.getKey());
                ps.setLong(3, entry.getValue());
                ps.executeUpdate();
            }
        }
        for (Map.Entry<String, PlayerData.Completion> entry : s.completions().entrySet()) {
            if (entry.getValue() == null) {
                delete(connection, "quest_completions", id, entry.getKey());
                continue;
            }
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO quest_completions (uuid, quest, times, last_completed) VALUES (?, ?, ?, ?)
                    ON CONFLICT(uuid, quest) DO UPDATE SET times = excluded.times,
                    last_completed = excluded.last_completed""")) {
                ps.setString(1, id);
                ps.setString(2, entry.getKey());
                ps.setInt(3, entry.getValue().times());
                ps.setLong(4, entry.getValue().lastCompleted());
                ps.executeUpdate();
            }
        }
    }

    private static void delete(Connection connection, String table, String uuid, String quest) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM " + table + " WHERE uuid = ? AND quest = ?")) {
            ps.setString(1, uuid);
            ps.setString(2, quest);
            ps.executeUpdate();
        }
    }

    /** Topka graczy z największą liczbą wykonanych zadań (w tle). */
    public void top(int limit, Consumer<List<TopEntry>> callback) {
        database.run("topka", connection -> {
            List<TopEntry> result = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT name, total FROM players WHERE total > 0 ORDER BY total DESC, name ASC LIMIT ?")) {
                ps.setInt(1, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) result.add(new TopEntry(rs.getString("name"), rs.getInt("total")));
                }
            }
            callback.accept(List.copyOf(result));
        });
    }
}
