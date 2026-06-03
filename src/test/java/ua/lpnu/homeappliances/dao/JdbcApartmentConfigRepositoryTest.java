package ua.lpnu.homeappliances.dao;

import org.junit.jupiter.api.*;
import ua.lpnu.homeappliances.model.Apartment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class JdbcApartmentConfigRepositoryTest {

    private static Connection connection;
    private JdbcApartmentConfigRepository repository;

    @BeforeAll
    static void setUpDb() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        connection.createStatement().execute("""
                CREATE TABLE IF NOT EXISTS apartment_settings (
                    id              INTEGER PRIMARY KEY,
                    max_power_watts REAL    NOT NULL DEFAULT 3500.0
                );
                """);
    }

    @AfterAll
    static void tearDown() throws SQLException {
        connection.close();
    }

    @BeforeEach
    void setUp() throws SQLException {
        connection.createStatement().execute("DELETE FROM apartment_settings");
        repository = new JdbcApartmentConfigRepository(connection);
    }

    @Test
    void loadConfig_noRecord_returnsDefault() {
        Apartment apt = repository.loadConfig();
        assertNotNull(apt);
        assertEquals(3500.0, apt.getMaxPowerWatts(), 0.001);
    }

    @Test
    void persistConfig_thenLoad_returnsNewValue() {
        Apartment apt = new Apartment(5000.0);
        repository.persistConfig(apt);

        Apartment loaded = repository.loadConfig();
        assertEquals(5000.0, loaded.getMaxPowerWatts(), 0.001);
    }

    @Test
    void persistConfig_twice_updatesExistingRecord() {
        repository.persistConfig(new Apartment(4000.0));
        repository.persistConfig(new Apartment(6000.0));

        Apartment loaded = repository.loadConfig();
        assertEquals(6000.0, loaded.getMaxPowerWatts(), 0.001);
    }

    @Test
    void loadConfig_returnsCurrentPowerZero() {
        repository.persistConfig(new Apartment(3500.0));
        Apartment loaded = repository.loadConfig();
        assertEquals(0.0, loaded.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void loadConfig_onSQLException_returnsDefault() throws SQLException {
        Connection badConnection = (Connection) java.lang.reflect.Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, method, args) -> {
                throw new SQLException("Database error");
            }
        );

        JdbcApartmentConfigRepository badRepo = new JdbcApartmentConfigRepository(badConnection);
        Apartment apt = badRepo.loadConfig();
        assertNotNull(apt);
        assertEquals(3500.0, apt.getMaxPowerWatts(), 0.001);
    }

    @Test
    void persistConfig_onSQLException_logsErrorAndDoesNotThrow() throws SQLException {
        Connection badConnection = (Connection) java.lang.reflect.Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, method, args) -> {
                throw new SQLException("Database error");
            }
        );

        JdbcApartmentConfigRepository badRepo = new JdbcApartmentConfigRepository(badConnection);
        Apartment apt = new Apartment(5000.0);
        assertDoesNotThrow(() -> badRepo.persistConfig(apt));
    }
}
