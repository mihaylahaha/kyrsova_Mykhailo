package ua.lviv.tariffs.db;

import ua.lviv.tariffs.util.LoggerUtil;

import java.sql.*;

public final class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("db.path", "tariffs.db");
    private static DatabaseManager instance;
    private final Connection connection;

    private DatabaseManager(String url) {
        try {
            connection = DriverManager.getConnection(url);
            initSchema();
            LoggerUtil.userAction("Database connected: " + url);
        } catch (SQLException e) {
            LoggerUtil.error("Failed to connect to database", e);
            throw new RuntimeException(e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager(DB_URL);
        }
        return instance;
    }

    public static DatabaseManager createInMemory() {
        return new DatabaseManager("jdbc:sqlite::memory:");
    }

    public Connection getConnection() {
        return connection;
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS tariffs (
                    id       TEXT PRIMARY KEY,
                    type     TEXT NOT NULL,
                    name     TEXT NOT NULL,
                    monthly_fee REAL NOT NULL,
                    clients  INTEGER NOT NULL,
                    minutes  INTEGER NOT NULL,
                    data_gb  REAL NOT NULL,
                    sms      INTEGER NOT NULL,
                    network  TEXT NOT NULL,
                    extra1   TEXT DEFAULT '',
                    extra2   TEXT DEFAULT ''
                )
            """);
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            LoggerUtil.error("Error closing database connection", e);
        }
    }
}
