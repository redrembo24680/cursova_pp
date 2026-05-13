package ua.lpnu.homeappliances.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC/SQLite implementation of {@link ApplianceRepository}.
 *
 * <p>Uses a single-table inheritance strategy with a {@code discriminator} column
 * and dedicated typed columns for each appliance subclass — unlike generic {@code extra}
 * columns, every field is stored in a semantically meaningful column.
 *
 * <p>Typed column layout:
 * <ul>
 *   <li>{@link KitchenAppliance}       – {@code kitchen_function}</li>
 *   <li>{@link ClimateAppliance}       – {@code coverage_area_m2}, {@code climate_mode}</li>
 *   <li>{@link EntertainmentAppliance} – {@code screen_diagonal_inch}, {@code entertainment_type}</li>
 *   <li>{@link LightingAppliance}      – {@code lumens}, {@code color_temperature_k}</li>
 * </ul>
 */
public class JdbcApplianceRepository implements ApplianceRepository {

    private static final Logger logger = LogManager.getLogger(JdbcApplianceRepository.class);

    private final Connection connection;

    public JdbcApplianceRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int persist(Appliance appliance) {
        String sql = """
                INSERT INTO appliance (
                    discriminator, name, brand, power_watts, room, is_plugged_in,
                    kitchen_function, coverage_area_m2, climate_mode,
                    screen_diagonal_inch, entertainment_type, lumens, color_temperature_k
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindColumns(ps, appliance);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                appliance.setId(id);
                logger.info("Persisted appliance id={}: {}", id, appliance.getName());
                return id;
            }
        } catch (SQLException e) {
            logger.error("Error persisting appliance '{}': {}", appliance.getName(), e.getMessage());
        }
        return -1;
    }

    @Override
    public Optional<Appliance> findById(int id) {
        String sql = "SELECT * FROM appliance WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(buildEntity(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding appliance by id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Appliance> loadAll() {
        List<Appliance> list = new ArrayList<>();
        String sql = "SELECT * FROM appliance ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(buildEntity(rs));
            }
            logger.debug("Loaded {} appliances from repository", list.size());
        } catch (SQLException e) {
            logger.error("Error loading all appliances", e);
        }
        return list;
    }

    @Override
    public void modify(Appliance appliance) {
        String sql = """
                UPDATE appliance SET
                    discriminator=?, name=?, brand=?, power_watts=?, room=?, is_plugged_in=?,
                    kitchen_function=?, coverage_area_m2=?, climate_mode=?,
                    screen_diagonal_inch=?, entertainment_type=?, lumens=?, color_temperature_k=?
                WHERE id=?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bindColumns(ps, appliance);
            ps.setInt(14, appliance.getId());
            ps.executeUpdate();
            logger.info("Modified appliance id={}: {}", appliance.getId(), appliance.getName());
        } catch (SQLException e) {
            logger.error("Error modifying appliance id={}", appliance.getId(), e);
        }
    }

    @Override
    public void remove(int id) {
        String sql = "DELETE FROM appliance WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Removed appliance id={}", id);
        } catch (SQLException e) {
            logger.error("Error removing appliance id={}", id, e);
        }
    }

    @Override
    public void removeAll() {
        String sql = "DELETE FROM appliance";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            logger.info("Removed all appliances from repository");
        } catch (SQLException e) {
            logger.error("Error removing all appliances", e);
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Binds all 13 positional parameters for INSERT and UPDATE statements.
     * Parameters 1-6 are common fields; 7-13 are type-specific typed columns.
     */
    private void bindColumns(PreparedStatement ps, Appliance a) throws SQLException {
        ps.setString(1, a.getApplianceType());   // discriminator
        ps.setString(2, a.getName());
        ps.setString(3, a.getBrand());
        ps.setDouble(4, a.getPowerWatts());
        ps.setString(5, a.getRoom().name());
        ps.setInt(6, a.isPluggedIn() ? 1 : 0);

        // Clear all type-specific columns first
        ps.setNull(7, Types.VARCHAR);  // kitchen_function
        ps.setNull(8, Types.REAL);     // coverage_area_m2
        ps.setNull(9, Types.VARCHAR);  // climate_mode
        ps.setNull(10, Types.REAL);    // screen_diagonal_inch
        ps.setNull(11, Types.VARCHAR); // entertainment_type
        ps.setNull(12, Types.INTEGER); // lumens
        ps.setNull(13, Types.INTEGER); // color_temperature_k

        if (a instanceof KitchenAppliance ka) {
            ps.setString(7, ka.getFunction());
        } else if (a instanceof ClimateAppliance ca) {
            ps.setDouble(8, ca.getCoverageAreaM2());
            ps.setString(9, ca.getClimateMode());
        } else if (a instanceof EntertainmentAppliance ea) {
            ps.setDouble(10, ea.getScreenDiagonalInch());
            ps.setString(11, ea.getEntertainmentType());
        } else if (a instanceof LightingAppliance la) {
            ps.setInt(12, la.getLumens());
            ps.setInt(13, la.getColorTemperatureK());
        }
    }

    /**
     * Builds an {@link Appliance} subclass instance from the current {@link ResultSet} row.
     */
    private Appliance buildEntity(ResultSet rs) throws SQLException {
        int    id          = rs.getInt("id");
        String discriminator = rs.getString("discriminator");
        String name        = rs.getString("name");
        String brand       = rs.getString("brand");
        double power       = rs.getDouble("power_watts");
        Room   room        = Room.valueOf(rs.getString("room"));
        boolean plugged    = rs.getInt("is_plugged_in") == 1;

        Appliance a = switch (discriminator) {
            case "Кухонний" -> {
                String fn = rs.getString("kitchen_function");
                yield new KitchenAppliance(name, brand, power, room, plugged,
                        fn != null ? fn : "");
            }
            case "Кліматичний" -> {
                double area = rs.getDouble("coverage_area_m2");
                String mode = rs.getString("climate_mode");
                yield new ClimateAppliance(name, brand, power, room, plugged,
                        area, mode != null ? mode : "");
            }
            case "Розважальний" -> {
                double diagonal = rs.getDouble("screen_diagonal_inch");
                String type     = rs.getString("entertainment_type");
                yield new EntertainmentAppliance(name, brand, power, room, plugged,
                        diagonal, type != null ? type : "");
            }
            case "Освітлення" -> {
                int lumens    = rs.getInt("lumens");
                int colorTemp = rs.getInt("color_temperature_k");
                yield new LightingAppliance(name, brand, power, room, plugged, lumens, colorTemp);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown appliance discriminator: " + discriminator);
        };
        a.setId(id);
        return a;
    }
}
