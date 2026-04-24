package kz.arslan.anticheat.database;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private final JavaPlugin plugin;
    private Connection connection;

    public DatabaseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void connect() {
        try {
            File folder = plugin.getDataFolder();

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File dbFile = new File(folder, "violations.db");
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

            connection = DriverManager.getConnection(url);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS violations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_name TEXT NOT NULL,
                        uuid TEXT NOT NULL,
                        check_name TEXT NOT NULL,
                        details TEXT,
                        vl INTEGER NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);
            }

            plugin.getLogger().info("SQLite database connected.");

        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite connection error: " + e.getMessage());
        }
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                plugin.getLogger().info("SQLite database disconnected.");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite disconnect error: " + e.getMessage());
        }
    }

    public void logViolation(Player player, String checkName, String details, int vl) {
        if (connection == null) return;

        String sql = """
            INSERT INTO violations (player_name, uuid, check_name, details, vl)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, player.getName());
            ps.setString(2, player.getUniqueId().toString());
            ps.setString(3, checkName);
            ps.setString(4, details);
            ps.setInt(5, vl);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite insert error: " + e.getMessage());
        }
    }

    public List<String> getHistory(String playerName, int limit) {
        List<String> history = new ArrayList<>();

        if (connection == null) {
            history.add("Database is not connected.");
            return history;
        }

        String sql = """
            SELECT check_name, details, vl, created_at
            FROM violations
            WHERE LOWER(player_name) = LOWER(?)
            ORDER BY id DESC
            LIMIT ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.setInt(2, limit);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String check = rs.getString("check_name");
                String details = rs.getString("details");
                int vl = rs.getInt("vl");
                String createdAt = rs.getString("created_at");

                history.add("§7[" + createdAt + "] §e" + check + " §7VL: §c" + vl + " §7| §f" + details);
            }

        } catch (SQLException e) {
            history.add("SQLite read error: " + e.getMessage());
        }

        return history;
    }

    public File exportToCsv() {
        File folder = plugin.getDataFolder();

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File exportFile = new File(folder, "violations-export.csv");

        if (connection == null) {
            return exportFile;
        }

        String sql = """
            SELECT id, player_name, uuid, check_name, details, vl, created_at
            FROM violations
            ORDER BY id DESC
        """;

        try (
                FileWriter writer = new FileWriter(exportFile);
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            writer.write("id,player_name,uuid,check_name,details,vl,created_at\n");

            while (rs.next()) {
                writer.write(csv(rs.getString("id")) + ",");
                writer.write(csv(rs.getString("player_name")) + ",");
                writer.write(csv(rs.getString("uuid")) + ",");
                writer.write(csv(rs.getString("check_name")) + ",");
                writer.write(csv(rs.getString("details")) + ",");
                writer.write(csv(rs.getString("vl")) + ",");
                writer.write(csv(rs.getString("created_at")) + "\n");
            }

        } catch (SQLException | IOException e) {
            plugin.getLogger().warning("CSV export error: " + e.getMessage());
        }

        return exportFile;
    }



    public int countAllViolations() {
        if (connection == null) return 0;

        String sql = "SELECT COUNT(*) FROM violations";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite count all error: " + e.getMessage());
            return 0;
        }
    }

    public int countViolationsLastHours(int hours) {
        if (connection == null) return 0;

        String sql = """
            SELECT COUNT(*)
            FROM violations
            WHERE created_at >= datetime('now', ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "-" + hours + " hours");

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite count last hours error: " + e.getMessage());
            return 0;
        }
    }

    public String getTopCheck() {
        if (connection == null) return "N/A";

        String sql = """
            SELECT check_name, COUNT(*) as total
            FROM violations
            GROUP BY check_name
            ORDER BY total DESC
            LIMIT 1
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("check_name") + " (" + rs.getInt("total") + ")";
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite top check error: " + e.getMessage());
        }

        return "N/A";
    }

    public String getTopPlayer() {
        if (connection == null) return "N/A";

        String sql = """
            SELECT player_name, COUNT(*) as total
            FROM violations
            GROUP BY player_name
            ORDER BY total DESC
            LIMIT 1
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("player_name") + " (" + rs.getInt("total") + ")";
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite top player error: " + e.getMessage());
        }

        return "N/A";
    }

    public int purgeOlderThanDays(int days) {
        if (connection == null) {
            return 0;
        }

        String sql = """
            DELETE FROM violations
            WHERE created_at < datetime('now', ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "-" + days + " days");
            return ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("SQLite purge error: " + e.getMessage());
            return 0;
        }
    }

    private String csv(String value) {
        if (value == null) return "\"\"";

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
