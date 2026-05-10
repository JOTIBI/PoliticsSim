package de.jotibi.politicssim.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class MigrationManager {
    private final DatabaseManager databaseManager;

    public MigrationManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void migrate() throws SQLException {
        List<String> statements = List.of(
            "CREATE TABLE IF NOT EXISTS countries (id TEXT PRIMARY KEY, name TEXT NOT NULL, currency TEXT NOT NULL, budget REAL NOT NULL, approval REAL NOT NULL, trust REAL NOT NULL, economy REAL NOT NULL, inflation REAL NOT NULL, stability REAL NOT NULL, security REAL NOT NULL, education REAL NOT NULL, healthcare REAL NOT NULL, unemployment REAL NOT NULL, created_at INTEGER, updated_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS player_profiles (uuid TEXT PRIMARY KEY, name TEXT NOT NULL, country_id TEXT, role TEXT NOT NULL, party_id TEXT, created_at INTEGER, updated_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS parties (id TEXT PRIMARY KEY, country_id TEXT NOT NULL, name TEXT NOT NULL, color TEXT NOT NULL, ideology_json TEXT NOT NULL, budget REAL NOT NULL, created_at INTEGER, updated_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS party_memberships (player_uuid TEXT NOT NULL, party_id TEXT NOT NULL, joined_at INTEGER, PRIMARY KEY(player_uuid, party_id))",
            "CREATE TABLE IF NOT EXISTS ministries (id TEXT PRIMARY KEY, country_id TEXT NOT NULL, type TEXT NOT NULL, display_name TEXT NOT NULL, minister_uuid TEXT, budget REAL NOT NULL, created_at INTEGER, updated_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS ministry_candidates (id TEXT PRIMARY KEY, country_id TEXT NOT NULL, ministry_type TEXT NOT NULL, player_uuid TEXT NOT NULL, party_id TEXT NOT NULL, status TEXT NOT NULL, created_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS pending_laws (id TEXT PRIMARY KEY, country_id TEXT NOT NULL, author_uuid TEXT NOT NULL, original_text TEXT NOT NULL, analysis_json TEXT, effects_json TEXT, status TEXT NOT NULL, created_at INTEGER, expires_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS law_history (id TEXT PRIMARY KEY, country_id TEXT NOT NULL, author_uuid TEXT NOT NULL, original_text TEXT NOT NULL, summary TEXT, effects_json TEXT, status TEXT NOT NULL, created_at INTEGER, applied_at INTEGER)",
            "CREATE TABLE IF NOT EXISTS transaction_logs (id TEXT PRIMARY KEY, source_type TEXT, source_id TEXT, target_type TEXT, target_id TEXT, amount REAL, reason TEXT, created_at INTEGER)"
        );

        try (Connection connection = databaseManager.newConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }
}
