package ua.lpnu.homeappliances.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.util.SmtpEmailNotifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import ua.lpnu.homeappliances.dao.JdbcApplianceRepository;
import ua.lpnu.homeappliances.model.ClimateAppliance;
import ua.lpnu.homeappliances.model.EntertainmentAppliance;
import ua.lpnu.homeappliances.model.KitchenAppliance;
import ua.lpnu.homeappliances.model.LightingAppliance;
import ua.lpnu.homeappliances.model.Room;
import ua.lpnu.homeappliances.util.Generated;

/**
 * Manages the SQLite database connection and initialises the schema on first run.
 * Implemented as a singleton.
 */
@Generated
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
        seedSampleDataIfEmpty();
    }

    private void seedSampleDataIfEmpty() throws SQLException {
        String countSql = "SELECT COUNT(1) FROM appliance";
        try (Statement stmt = connection.createStatement();
             var rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                JdbcApplianceRepository repository = new JdbcApplianceRepository(connection);
                repository.persist(new KitchenAppliance("Холодильник", "Samsung", 150.0,
                        Room.KITCHEN, true, "Холодильник"));
                repository.persist(new KitchenAppliance("Мікрохвильовка", "LG", 1200.0,
                        Room.KITCHEN, false, "Мікрохвильовка"));
                repository.persist(new ClimateAppliance("Кондиціонер", "Daikin", 1500.0,
                        Room.LIVING_ROOM, true, 25.0, "Охолодження"));
                repository.persist(new EntertainmentAppliance("Телевізор", "Sony", 120.0,
                        Room.LIVING_ROOM, true, 55.0, "Телевізор"));
                repository.persist(new LightingAppliance("Лампа", "Philips", 9.0,
                        Room.BEDROOM, true, 800, 3000));
                logger.info("Seeded default appliance data into empty database");
            }
        }
    }
}
