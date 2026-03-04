package nl.phoenixdev.cIVITASRP.database;

import nl.phoenixdev.cIVITASRP.CIVITASRP;
import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.enums.Role;
import nl.phoenixdev.cIVITASRP.models.Call;
import nl.phoenixdev.cIVITASRP.models.Fine;
import nl.phoenixdev.cIVITASRP.models.RPPlayer;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {

    private final CIVITASRP plugin;
    private Connection connection;

    public DatabaseManager(CIVITASRP plugin) {
        this.plugin = plugin;
    }

    public void init() {
        try {
            Class.forName("org.sqlite.JDBC");
            File dbFile = new File(plugin.getDataFolder(), "civitasrp.db");
            dbFile.getParentFile().mkdirs();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            createTables();
            plugin.getLogger().info("Database verbonden!");
        } catch (ClassNotFoundException | SQLException e) {
            plugin.getLogger().severe("Database fout: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    role TEXT NOT NULL DEFAULT 'BURGER',
                    reputation INTEGER NOT NULL DEFAULT 0,
                    status TEXT NOT NULL DEFAULT 'NORMAAL'
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS fines (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_uuid TEXT NOT NULL,
                    issued_by TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    reason TEXT NOT NULL,
                    paid INTEGER NOT NULL DEFAULT 0,
                    issued_at INTEGER NOT NULL
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS calls (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_uuid TEXT NOT NULL,
                    player_name TEXT NOT NULL,
                    message TEXT NOT NULL,
                    world TEXT NOT NULL,
                    x REAL NOT NULL,
                    y REAL NOT NULL,
                    z REAL NOT NULL,
                    claimed_by TEXT,
                    active INTEGER NOT NULL DEFAULT 1,
                    created_at INTEGER NOT NULL
                )
            """);
        }
    }

    public RPPlayer loadPlayer(UUID uuid, String name) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM players WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new RPPlayer(
                        uuid,
                        rs.getString("name"),
                        Role.valueOf(rs.getString("role")),
                        rs.getInt("reputation"),
                        PlayerStatus.valueOf(rs.getString("status"))
                );
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij laden speler: " + e.getMessage());
        }
        RPPlayer newPlayer = new RPPlayer(uuid, name);
        savePlayer(newPlayer);
        return newPlayer;
    }

    public void savePlayer(RPPlayer player) {
        try (PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO players (uuid, name, role, reputation, status)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(uuid) DO UPDATE SET
                    name = excluded.name,
                    role = excluded.role,
                    reputation = excluded.reputation,
                    status = excluded.status
            """)) {
            ps.setString(1, player.getUuid().toString());
            ps.setString(2, player.getName());
            ps.setString(3, player.getRole().name());
            ps.setInt(4, player.getReputation());
            ps.setString(5, player.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij opslaan speler: " + e.getMessage());
        }
    }

    public Fine createFine(UUID playerUuid, UUID issuedBy, int amount, String reason) {
        long now = System.currentTimeMillis();
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO fines (player_uuid, issued_by, amount, reason, paid, issued_at) VALUES (?, ?, ?, ?, 0, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, playerUuid.toString());
            ps.setString(2, issuedBy.toString());
            ps.setInt(3, amount);
            ps.setString(4, reason);
            ps.setLong(5, now);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return new Fine(keys.getInt(1), playerUuid, issuedBy, amount, reason, false, now);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij aanmaken boete: " + e.getMessage());
        }
        return null;
    }

    public void payFine(int fineId) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE fines SET paid = 1 WHERE id = ?")) {
            ps.setInt(1, fineId);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij betalen boete: " + e.getMessage());
        }
    }

    public List<Fine> getUnpaidFines(UUID playerUuid) {
        List<Fine> fines = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM fines WHERE player_uuid = ? AND paid = 0")) {
            ps.setString(1, playerUuid.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fines.add(mapFine(rs));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij ophalen boetes: " + e.getMessage());
        }
        return fines;
    }

    public List<Fine> getAllFines(UUID playerUuid) {
        List<Fine> fines = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM fines WHERE player_uuid = ? ORDER BY issued_at DESC LIMIT 10")) {
            ps.setString(1, playerUuid.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fines.add(mapFine(rs));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij ophalen boetes: " + e.getMessage());
        }
        return fines;
    }

    private Fine mapFine(ResultSet rs) throws SQLException {
        return new Fine(
                rs.getInt("id"),
                UUID.fromString(rs.getString("player_uuid")),
                UUID.fromString(rs.getString("issued_by")),
                rs.getInt("amount"),
                rs.getString("reason"),
                rs.getInt("paid") == 1,
                rs.getLong("issued_at")
        );
    }

    public Call createCall(UUID playerUuid, String playerName, String message,
                           String world, double x, double y, double z) {
        long now = System.currentTimeMillis();
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO calls (player_uuid, player_name, message, world, x, y, z, active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, 1, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, playerUuid.toString());
            ps.setString(2, playerName);
            ps.setString(3, message);
            ps.setString(4, world);
            ps.setDouble(5, x);
            ps.setDouble(6, y);
            ps.setDouble(7, z);
            ps.setLong(8, now);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return new Call(keys.getInt(1), playerUuid, playerName, message,
                        world, x, y, z, null, true, now);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij aanmaken melding: " + e.getMessage());
        }
        return null;
    }

    public void claimCall(int callId, UUID claimedBy) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE calls SET claimed_by = ? WHERE id = ?")) {
            ps.setString(1, claimedBy.toString());
            ps.setInt(2, callId);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij claimen melding: " + e.getMessage());
        }
    }

    public void clearFines(UUID playerUuid) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE fines SET paid = 1 WHERE player_uuid = ? AND paid = 0")) {
            ps.setString(1, playerUuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij kwijtschelden boetes: " + e.getMessage());
        }
    }

    public void closeCall(int callId) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE calls SET active = 0 WHERE id = ?")) {
            ps.setInt(1, callId);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij sluiten melding: " + e.getMessage());
        }
    }

    public List<Call> getActiveCalls() {
        List<Call> calls = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM calls WHERE active = 1 ORDER BY created_at DESC")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String claimedByStr = rs.getString("claimed_by");
                calls.add(new Call(
                        rs.getInt("id"),
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getString("player_name"),
                        rs.getString("message"),
                        rs.getString("world"),
                        rs.getDouble("x"),
                        rs.getDouble("y"),
                        rs.getDouble("z"),
                        claimedByStr != null ? UUID.fromString(claimedByStr) : null,
                        rs.getInt("active") == 1,
                        rs.getLong("created_at")
                ));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Fout bij ophalen meldingen: " + e.getMessage());
        }
        return calls;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().warning("Fout bij sluiten database: " + e.getMessage());
            }
        }
    }
}
