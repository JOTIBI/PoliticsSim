package de.jotibi.politicssim.database;

import de.jotibi.politicssim.PoliticsSimPlugin;
import de.jotibi.politicssim.config.ConfigKeys;
import de.jotibi.politicssim.config.ConfigManager;
import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseManager {
    private final PoliticsSimPlugin plugin;
    private final ConfigManager configManager;
    private String jdbcUrl;
    private boolean connected;

    public DatabaseManager(PoliticsSimPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void connect() throws SQLException {
        String type = configManager.config().getString(ConfigKeys.DATABASE_TYPE, "sqlite");
        if (!"sqlite".equalsIgnoreCase(type)) {
            throw new IllegalStateException("Only sqlite is supported in v0.1.0");
        }

        String configuredFile = configManager.config().getString(ConfigKeys.DATABASE_SQLITE_FILE, "plugins/PoliticsSim/database.db");
        Path resolvedPath = Path.of(configuredFile);
        File databaseFile = resolvedPath.isAbsolute()
            ? resolvedPath.toFile()
            : new File(plugin.getServer().getWorldContainer(), configuredFile);

        File parent = databaseFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException("Could not create database directory: " + parent.getAbsolutePath());
        }

        this.jdbcUrl = "jdbc:sqlite:" + databaseFile.getAbsolutePath();
        try (Connection ignored = newConnection()) {
            this.connected = true;
        }
    }

    public Connection newConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public boolean hasInitializedCountry() {
        String sql = "SELECT 1 FROM countries LIMIT 1";
        try (Connection connection = newConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next();
        } catch (SQLException exception) {
            return false;
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void close() {
        this.connected = false;
    }
}
