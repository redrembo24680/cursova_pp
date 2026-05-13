package ua.lpnu.homeappliances.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.util.SmtpEmailNotifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection and initialises the schema on first run.
 * Implemented as a singleton.
 */
public class DatabaseManager {

    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);
    private static final String DB_URL = "jdbc:sqlite:home_appliances.db";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            // Explicitly load SQLite JDBC driver for JPMS compatibility
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                logger.warn("SQLite JDBC driver not found in class loader", e);
            }
            connection = DriverManager.getConnection(DB_URL);
            logger.info("Connected to SQLite database: {}", DB_URL);
            initSchema();
        } catch (SQLException e) {
            logger.fatal("Cannot connect to database", e);
            SmtpEmailNotifier.sendCriticalAlert(
                    "HomeAppliances: Критична помилка БД",
                    "Неможливо підключитися до бази даних: " + e.getMessage()
            );
            throw new RuntimeException("Cannot connect to database", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }

    private void initSchema() throws SQLException {
        // Single-table inheritance with semantically typed columns per appliance subclass.
        // The 'discriminator' column holds the appliance category name.
        String createAppliance = """
                CREATE TABLE IF NOT EXISTS appliance (
                    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
                    discriminator        TEXT    NOT NULL,
                    name                 TEXT    NOT NULL,
                    brand                TEXT    NOT NULL,
                    power_watts          REAL    NOT NULL,
                    room                 TEXT    NOT NULL,
                    is_plugged_in        INTEGER NOT NULL DEFAULT 0,
                    kitchen_function     TEXT,
                    coverage_area_m2     REAL,
                    climate_mode         TEXT,
                    screen_diagonal_inch REAL,
                    entertainment_type   TEXT,
                    lumens               INTEGER,
                    color_temperature_k  INTEGER
                );
                """;
        String createSettings = """
                CREATE TABLE IF NOT EXISTS apartment_settings (
                    id              INTEGER PRIMARY KEY,
                    max_power_watts REAL    NOT NULL DEFAULT 3500.0
                );
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createAppliance);
            stmt.execute(createSettings);
            logger.debug("Database schema initialised");
        }
    }
}
