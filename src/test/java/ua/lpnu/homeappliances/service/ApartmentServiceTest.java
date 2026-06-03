package ua.lpnu.homeappliances.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lpnu.homeappliances.dao.ApplianceRepository;
import ua.lpnu.homeappliances.dao.ApartmentConfigRepository;
import ua.lpnu.homeappliances.model.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ApartmentServiceTest {

    // ── Stub repository implementations ───────────────────────────────────────

    static class StubApplianceRepository implements ApplianceRepository {
        final List<Appliance> store = new ArrayList<>();
        int nextId = 1;

        @Override
        public int persist(Appliance a) {
            a.setId(nextId++);
            store.add(a);
            return a.getId();
        }

        @Override
        public Optional<Appliance> findById(int id) {
            return store.stream().filter(a -> a.getId() == id).findFirst();
        }

        @Override
        public List<Appliance> loadAll() {
            return new ArrayList<>(store);
        }

        @Override
        public void modify(Appliance a) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId() == a.getId()) {
                    store.set(i, a);
                    return;
                }
            }
        }

        @Override
        public void remove(int id) {
            store.removeIf(a -> a.getId() == id);
        }

        @Override
        public void removeAll() {
            store.clear();
        }
    }

    static class StubApartmentConfigRepository implements ApartmentConfigRepository {
        private Apartment stored = new Apartment(3500.0);

        @Override
        public Apartment loadConfig() {
            return new Apartment(stored.getMaxPowerWatts());
        }

        @Override
        public void persistConfig(Apartment apartment) {
            stored = new Apartment(apartment.getMaxPowerWatts());
        }
    }

    // ── Test setup ────────────────────────────────────────────────────────────

    private StubApplianceRepository repository;
    private StubApartmentConfigRepository configRepository;
    private ApartmentService service;
    private PowerAnalysisService analysisService;

    @BeforeEach
    void setUp() {
        repository = new StubApplianceRepository();
        configRepository = new StubApartmentConfigRepository();
        service = new ApartmentService(repository, configRepository);
        analysisService = new PowerAnalysisService(repository);
    }

    private KitchenAppliance kettle(String name, double watts, boolean pluggedIn) {
        return new KitchenAppliance(name, "Brand", watts, Room.KITCHEN, pluggedIn, "Чайник");
    }

    private LightingAppliance lamp(String name, double watts, boolean pluggedIn) {
        return new LightingAppliance(name, "Brand", watts, Room.BEDROOM, pluggedIn, 800, 4000);
    }

    // ── register ──────────────────────────────────────────────────────────────

    @Test
    void register_notPluggedIn_savedAsIs() {
        KitchenAppliance ka = kettle("Чайник", 2000, false);
        service.register(ka);
        assertEquals(1, repository.store.size());
        assertFalse(repository.store.get(0).isPluggedIn());
    }

    @Test
    void register_pluggedInFits_savedPluggedIn() {
        KitchenAppliance ka = kettle("Чайник", 2000, true);
        service.register(ka);
        assertTrue(repository.store.get(0).isPluggedIn());
    }

    @Test
    void register_pluggedInExceedsLimit_savedUnplugged() {
        KitchenAppliance ka = kettle("Велике", 4000, true);
        service.register(ka);
        assertFalse(repository.store.get(0).isPluggedIn());
    }

    // ── deregister ────────────────────────────────────────────────────────────

    @Test
    void deregister_notPluggedIn_removesFromRepository() {
        KitchenAppliance ka = kettle("Холодильник", 150, false);
        service.register(ka);
        service.deregister(ka);
        assertTrue(repository.store.isEmpty());
    }

    @Test
    void deregister_pluggedIn_reducesActiveLoad() {
        KitchenAppliance ka = kettle("Чайник", 2000, true);
        service.register(ka);
        double before = analysisService.getTotalActiveConsumptionWatts();
        service.deregister(ka);
        assertTrue(analysisService.getTotalActiveConsumptionWatts() < before);
    }

    // ── connect / disconnect ──────────────────────────────────────────────────

    @Test
    void connect_fits_returnsTrue() {
        KitchenAppliance ka = kettle("Чайник", 2000, false);
        service.register(ka);
        assertTrue(service.connect(ka));
        assertTrue(ka.isPluggedIn());
    }

    @Test
    void connect_doesNotFit_returnsFalse() {
        KitchenAppliance big = kettle("Піч", 3400, true);
        service.register(big);  // active load = 3400 W
        KitchenAppliance another = kettle("Чайник", 200, false);
        service.register(another);
        assertFalse(service.connect(another));
        assertFalse(another.isPluggedIn());
    }

    @Test
    void disconnect_setsUnplugged() {
        KitchenAppliance ka = kettle("Чайник", 2000, true);
        service.register(ka);
        service.disconnect(ka);
        assertFalse(ka.isPluggedIn());
    }

    // ── PowerAnalysisService — getTotalActiveConsumptionWatts ─────────────────

    @Test
    void getTotalActive_empty_returnsZero() {
        assertEquals(0.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    @Test
    void getTotalActive_mixedPlugged_sumsOnlyPlugged() {
        service.register(kettle("A", 2000, true));
        service.register(kettle("B", 500, false));
        service.register(lamp("C", 9, true));
        assertEquals(2009.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    // ── PowerAnalysisService — sortByPower ────────────────────────────────────

    @Test
    void sortByPower_returnsAscendingOrder() {
        service.register(kettle("Heavy", 3000, false));
        service.register(kettle("Light", 100, false));
        service.register(kettle("Medium", 500, false));
        List<Appliance> sorted = analysisService.sortByPower();
        assertEquals(100.0, sorted.get(0).getPowerWatts(), 0.001);
        assertEquals(500.0, sorted.get(1).getPowerWatts(), 0.001);
        assertEquals(3000.0, sorted.get(2).getPowerWatts(), 0.001);
    }

    @Test
    void sortByPower_empty_returnsEmpty() {
        assertTrue(analysisService.sortByPower().isEmpty());
    }

    // ── PowerAnalysisService — findByPowerRange ───────────────────────────────

    @Test
    void findByPowerRange_returnsMatchingAppliances() {
        service.register(kettle("A", 100, false));
        service.register(kettle("B", 500, false));
        service.register(kettle("C", 1500, false));
        List<Appliance> result = analysisService.findByPowerRange(200, 600);
        assertEquals(1, result.size());
        assertEquals("B", result.get(0).getName());
    }

    @Test
    void findByPowerRange_inclusiveBounds() {
        service.register(kettle("A", 200, false));
        service.register(kettle("B", 600, false));
        List<Appliance> result = analysisService.findByPowerRange(200, 600);
        assertEquals(2, result.size());
    }

    @Test
    void findByPowerRange_noMatches_returnsEmpty() {
        service.register(kettle("A", 100, false));
        assertTrue(analysisService.findByPowerRange(200, 500).isEmpty());
    }

    // ── PowerAnalysisService — filterBy ───────────────────────────────────────

    @Test
    void filterBy_allNull_returnsAll() {
        service.register(kettle("A", 100, false));
        service.register(lamp("B", 9, true));
        List<Appliance> result = analysisService.filterBy(null, null, null);
        assertEquals(2, result.size());
    }

    @Test
    void filterBy_byType_returnsOnlyThatType() {
        service.register(kettle("A", 100, false));
        service.register(lamp("B", 9, false));
        List<Appliance> result = analysisService.filterBy("Кухонний", null, null);
        assertEquals(1, result.size());
        assertEquals("Кухонний", result.get(0).getApplianceType());
    }

    @Test
    void filterBy_byRoom_returnsMatchingRoom() {
        service.register(kettle("A", 100, false));  // KITCHEN
        service.register(lamp("B", 9, false));      // BEDROOM
        List<Appliance> result = analysisService.filterBy(null, Room.KITCHEN, null);
        assertEquals(1, result.size());
        assertEquals(Room.KITCHEN, result.get(0).getRoom());
    }

    @Test
    void filterBy_byPluggedInTrue_returnsOnlyPlugged() {
        service.register(kettle("A", 100, true));
        service.register(kettle("B", 200, false));
        List<Appliance> result = analysisService.filterBy(null, null, true);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isPluggedIn());
    }

    @Test
    void filterBy_byPluggedInFalse_returnsOnlyUnplugged() {
        service.register(kettle("A", 100, true));
        service.register(kettle("B", 200, false));
        List<Appliance> result = analysisService.filterBy(null, null, false);
        assertEquals(1, result.size());
        assertFalse(result.get(0).isPluggedIn());
    }

    // ── modify ────────────────────────────────────────────────────────────────

    @Test
    void modify_changesPersistToRepository() {
        KitchenAppliance ka = kettle("Старий", 1000, false);
        service.register(ka);

        KitchenAppliance updated = kettle("Новий", 1500, false);
        updated.setId(ka.getId());
        service.modify(ka, updated);

        Optional<Appliance> found = repository.findById(ka.getId());
        assertTrue(found.isPresent());
        assertEquals("Новий", found.get().getName());
    }

    @Test
    void modify_fromUnpluggedToPlugged_increasesActiveLoad() {
        KitchenAppliance ka = kettle("Чайник", 2000, false);
        service.register(ka);
        KitchenAppliance updated = kettle("Чайник", 2000, true);
        updated.setId(ka.getId());
        service.modify(ka, updated);
        assertEquals(2000.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    @Test
    void modify_fromPluggedToUnplugged_decreasesActiveLoad() {
        KitchenAppliance ka = kettle("Чайник", 2000, true);
        service.register(ka);
        KitchenAppliance updated = kettle("Чайник", 2000, false);
        updated.setId(ka.getId());
        service.modify(ka, updated);
        assertEquals(0.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    @Test
    void modify_pluggedInExceedsLimit_savedUnplugged() {
        KitchenAppliance ka = kettle("Чайник", 2000, false);
        service.register(ka);
        KitchenAppliance updated = kettle("Чайник", 4000, true);
        updated.setId(ka.getId());
        service.modify(ka, updated);
        assertFalse(updated.isPluggedIn());
        assertEquals(0.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    @Test
    void constructor_recalculatesActiveLoadFromRepository() {
        KitchenAppliance ka = kettle("Чайник", 2000, true);
        repository.persist(ka);
        ApartmentService newService = new ApartmentService(repository, configRepository);
        assertEquals(2000.0, newService.getApartment().getCurrentPowerWatts(), 0.001);
    }

    @Test
    void listAll_returnsAllAppliances() {
        KitchenAppliance ka = kettle("A", 100, false);
        service.register(ka);
        List<Appliance> list = service.listAll();
        assertEquals(1, list.size());
        assertEquals(ka, list.get(0));
    }

    // ── getApartment / saveConfiguration ──────────────────────────────────────

    @Test
    void getApartment_returnsNonNull() {
        assertNotNull(service.getApartment());
    }

    @Test
    void saveConfiguration_persistsNewLimit() {
        service.getApartment().setMaxPowerWatts(5000.0);
        service.saveConfiguration();
        Apartment reloaded = configRepository.loadConfig();
        assertEquals(5000.0, reloaded.getMaxPowerWatts(), 0.001);
    }

    // ── clearAll ──────────────────────────────────────────────────────────────

    @Test
    void clearAll_removesAllAppliancesAndResetsLoad() {
        service.register(kettle("A", 2000, true));
        service.register(kettle("B", 500, false));
        service.clearAll();
        assertTrue(repository.store.isEmpty());
        assertEquals(0.0, analysisService.getTotalActiveConsumptionWatts(), 0.001);
    }

    // ── PowerAnalysisService — estimateMonthlyConsumptionKwh ─────────────────

    @Test
    void estimateMonthly_onlyCountsPluggedIn() {
        service.register(kettle("A", 1000, true));  // 1 kWh/h
        service.register(kettle("B", 1000, false)); // not plugged in
        // 8h/day * 30 days = 240 kWh
        assertEquals(240.0, analysisService.estimateMonthlyConsumptionKwh(8), 0.001);
    }
}
