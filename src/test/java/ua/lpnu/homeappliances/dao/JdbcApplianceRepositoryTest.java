package ua.lpnu.homeappliances.dao;

import org.junit.jupiter.api.*;
import ua.lpnu.homeappliances.model.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JdbcApplianceRepositoryTest {

    private static Connection connection;
    private static JdbcApplianceRepository repository;

    @BeforeAll
    static void setUpDb() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        // Use the same schema as DatabaseManager — typed columns, no generic extra1/extra2
        String sql = """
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
        connection.createStatement().execute(sql);
        repository = new JdbcApplianceRepository(connection);
    }

    @AfterAll
    static void tearDown() throws SQLException {
        connection.close();
    }

    @BeforeEach
    void clearTable() {
        repository.removeAll();
    }

    // ── persist ───────────────────────────────────────────────────────────────

    @Test @Order(1)
    void persist_kitchenAppliance_returnsValidId() {
        KitchenAppliance ka = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        int id = repository.persist(ka);
        assertTrue(id > 0);
        assertEquals(id, ka.getId());
    }

    @Test @Order(2)
    void persist_climateAppliance_canBeFoundById() {
        ClimateAppliance ca = new ClimateAppliance("Кондиціонер", "Daikin", 1500,
                Room.LIVING_ROOM, false, 25.0, "Охолодження");
        int id = repository.persist(ca);
        Optional<Appliance> found = repository.findById(id);
        assertTrue(found.isPresent());
        assertInstanceOf(ClimateAppliance.class, found.get());
        assertEquals("Кондиціонер", found.get().getName());
        assertEquals(25.0, ((ClimateAppliance) found.get()).getCoverageAreaM2(), 0.001);
        assertEquals("Охолодження", ((ClimateAppliance) found.get()).getClimateMode());
    }

    @Test @Order(3)
    void persist_entertainmentAppliance_canBeFoundById() {
        EntertainmentAppliance ea = new EntertainmentAppliance("ТВ", "Samsung", 120,
                Room.LIVING_ROOM, true, 55.0, "Телевізор");
        int id = repository.persist(ea);
        Optional<Appliance> found = repository.findById(id);
        assertTrue(found.isPresent());
        assertInstanceOf(EntertainmentAppliance.class, found.get());
        assertEquals(55.0, ((EntertainmentAppliance) found.get()).getScreenDiagonalInch(), 0.001);
        assertEquals("Телевізор", ((EntertainmentAppliance) found.get()).getEntertainmentType());
    }

    @Test @Order(4)
    void persist_lightingAppliance_canBeFoundById() {
        LightingAppliance la = new LightingAppliance("Лампа", "Philips", 9,
                Room.OFFICE, true, 800, 4000);
        int id = repository.persist(la);
        Optional<Appliance> found = repository.findById(id);
        assertTrue(found.isPresent());
        assertInstanceOf(LightingAppliance.class, found.get());
        assertEquals(800, ((LightingAppliance) found.get()).getLumens());
        assertEquals(4000, ((LightingAppliance) found.get()).getColorTemperatureK());
    }

    @Test @Order(5)
    void persist_pluggedIn_persistsState() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, true, "Чайник");
        int id = repository.persist(ka);
        Optional<Appliance> found = repository.findById(id);
        assertTrue(found.isPresent());
        assertTrue(found.get().isPluggedIn());
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test @Order(6)
    void findById_nonExistent_returnsEmpty() {
        Optional<Appliance> found = repository.findById(999);
        assertTrue(found.isEmpty());
    }

    // ── loadAll ───────────────────────────────────────────────────────────────

    @Test @Order(7)
    void loadAll_emptyTable_returnsEmptyList() {
        List<Appliance> all = repository.loadAll();
        assertTrue(all.isEmpty());
    }

    @Test @Order(8)
    void loadAll_multipleItems_returnsAll() {
        repository.persist(new KitchenAppliance("A", "B", 100, Room.KITCHEN, false, "X"));
        repository.persist(new LightingAppliance("C", "D", 10, Room.BEDROOM, false, 500, 3000));
        List<Appliance> all = repository.loadAll();
        assertEquals(2, all.size());
    }

    // ── modify ────────────────────────────────────────────────────────────────

    @Test @Order(9)
    void modify_changesNameAndPower() {
        KitchenAppliance ka = new KitchenAppliance("Старий", "LG", 100,
                Room.KITCHEN, false, "Холодильник");
        repository.persist(ka);
        ka.setName("Новий");
        ka.setPowerWatts(200);
        repository.modify(ka);
        Optional<Appliance> found = repository.findById(ka.getId());
        assertTrue(found.isPresent());
        assertEquals("Новий", found.get().getName());
        assertEquals(200.0, found.get().getPowerWatts(), 0.001);
    }

    @Test @Order(10)
    void modify_climateAppliance_changesTypedColumns() {
        ClimateAppliance ca = new ClimateAppliance("AC", "LG", 1200,
                Room.BEDROOM, false, 20.0, "Охолодження");
        repository.persist(ca);
        ca.setClimateMode("Опалення");
        ca.setCoverageAreaM2(30.0);
        repository.modify(ca);
        Optional<Appliance> found = repository.findById(ca.getId());
        assertTrue(found.isPresent());
        assertEquals("Опалення", ((ClimateAppliance) found.get()).getClimateMode());
        assertEquals(30.0, ((ClimateAppliance) found.get()).getCoverageAreaM2(), 0.001);
    }

    @Test @Order(11)
    void modify_entertainmentAppliance_changesTypedColumns() {
        EntertainmentAppliance ea = new EntertainmentAppliance("TV", "Sony", 100,
                Room.LIVING_ROOM, false, 40.0, "Телевізор");
        repository.persist(ea);
        ea.setScreenDiagonalInch(55.0);
        ea.setEntertainmentType("Проектор");
        repository.modify(ea);
        Optional<Appliance> found = repository.findById(ea.getId());
        assertTrue(found.isPresent());
        assertEquals(55.0, ((EntertainmentAppliance) found.get()).getScreenDiagonalInch(), 0.001);
    }

    @Test @Order(12)
    void modify_lightingAppliance_changesTypedColumns() {
        LightingAppliance la = new LightingAppliance("Лампа", "Philips", 9,
                Room.OFFICE, false, 800, 4000);
        repository.persist(la);
        la.setLumens(1000);
        la.setColorTemperatureK(5000);
        repository.modify(la);
        Optional<Appliance> found = repository.findById(la.getId());
        assertTrue(found.isPresent());
        assertEquals(1000, ((LightingAppliance) found.get()).getLumens());
        assertEquals(5000, ((LightingAppliance) found.get()).getColorTemperatureK());
    }

    // ── remove ────────────────────────────────────────────────────────────────

    @Test @Order(13)
    void remove_deletesRecord() {
        KitchenAppliance ka = new KitchenAppliance("X", "Y", 100, Room.KITCHEN, false, "Z");
        repository.persist(ka);
        repository.remove(ka.getId());
        assertTrue(repository.findById(ka.getId()).isEmpty());
    }

    // ── removeAll ─────────────────────────────────────────────────────────────

    @Test @Order(14)
    void removeAll_clearsTable() {
        repository.persist(new KitchenAppliance("A", "B", 100, Room.KITCHEN, false, "X"));
        repository.persist(new LightingAppliance("C", "D", 10, Room.BEDROOM, false, 500, 3000));
        repository.removeAll();
        assertTrue(repository.loadAll().isEmpty());
    }

    // ── Room persistence ──────────────────────────────────────────────────────

    @Test @Order(15)
    void persist_roomPersisted_allRooms() {
        for (Room room : Room.values()) {
            repository.removeAll();
            KitchenAppliance ka = new KitchenAppliance("X", "Y", 100, room, false, "Z");
            int id = repository.persist(ka);
            Optional<Appliance> found = repository.findById(id);
            assertTrue(found.isPresent(), "Room " + room + " not persisted");
            assertEquals(room, found.get().getRoom());
        }
    }

    @Test
    @Order(16)
    void loadAll_unknownDiscriminator_throwsIllegalArgumentException() throws SQLException {
        String sql = """
                INSERT INTO appliance (
                    discriminator, name, brand, power_watts, room, is_plugged_in
                ) VALUES ('UnknownType', 'TestName', 'TestBrand', 100.0, 'KITCHEN', 0)
                """;
        connection.createStatement().execute(sql);
        assertThrows(IllegalArgumentException.class, () -> repository.loadAll());
    }

    @Test
    @Order(17)
    void repository_onSQLException_handlesGracefully() throws SQLException {
        Connection badConnection = (Connection) java.lang.reflect.Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, method, args) -> {
                throw new SQLException("Mock DB error");
            }
        );

        JdbcApplianceRepository badRepo = new JdbcApplianceRepository(badConnection);
        KitchenAppliance ka = new KitchenAppliance("X", "Y", 100, Room.KITCHEN, false, "Z");
        ka.setId(1);

        assertEquals(-1, badRepo.persist(ka));
        assertTrue(badRepo.findById(1).isEmpty());
        assertTrue(badRepo.loadAll().isEmpty());
        assertDoesNotThrow(() -> badRepo.modify(ka));
        assertDoesNotThrow(() -> badRepo.remove(1));
        assertDoesNotThrow(() -> badRepo.removeAll());
    }
}
