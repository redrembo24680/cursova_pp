package ua.lpnu.homeappliances.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.model.Apartment;

import java.sql.*;

/**
 * JDBC/SQLite implementation of {@link ApartmentConfigRepository}.
 * Persists the circuit-breaker rated capacity for the apartment.
 */
public class JdbcApartmentConfigRepository implements ApartmentConfigRepository {

    private static final Logger logger = LogManager.getLogger(JdbcApartmentConfigRepository.class);
    private static final double DEFAULT_RATED_CAPACITY_WATTS = 3500.0;

    private final Connection connection;

    public JdbcApartmentConfigRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Apartment loadConfig() {
        String sql = "SELECT max_power_watts FROM apartment_settings WHERE id = 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double capacity = rs.getDouble("max_power_watts");
                logger.debug("Loaded apartment config: ratedCapacity={} W", capacity);
                return new Apartment(capacity);
            }
        } catch (SQLException e) {
            logger.error("Error loading apartment configuration", e);
        }
        logger.info("No apartment config found — using default {} W", DEFAULT_RATED_CAPACITY_WATTS);
        return new Apartment(DEFAULT_RATED_CAPACITY_WATTS);
    }

    @Override
    public void persistConfig(Apartment apartment) {
        String sql = "INSERT OR REPLACE INTO apartment_settings (id, max_power_watts) VALUES (1, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, apartment.getMaxPowerWatts());
            ps.executeUpdate();
            logger.info("Persisted apartment config: ratedCapacity={} W", apartment.getMaxPowerWatts());
        } catch (SQLException e) {
            logger.error("Error persisting apartment configuration", e);
        }
    }
}
