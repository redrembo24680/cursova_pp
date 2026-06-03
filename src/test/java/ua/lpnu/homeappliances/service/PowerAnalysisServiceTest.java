package ua.lpnu.homeappliances.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.lpnu.homeappliances.dao.ApplianceRepository;
import ua.lpnu.homeappliances.model.Appliance;
import ua.lpnu.homeappliances.model.EntertainmentAppliance;
import ua.lpnu.homeappliances.model.KitchenAppliance;
import ua.lpnu.homeappliances.model.Room;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PowerAnalysisServiceTest {

    private ApplianceRepository repository;
    private PowerAnalysisService service;

    private Appliance tv;
    private Appliance microwave;
    private Appliance fridge;

    @BeforeEach
    public void setUp() {
        repository = mock(ApplianceRepository.class);
        service = new PowerAnalysisService(repository);

        tv = new EntertainmentAppliance("TV", "Sony", 150.0, Room.LIVING_ROOM, true, 55.0, "Телевізор");
        tv.setId(1);
        
        microwave = new KitchenAppliance("Microwave", "LG", 1200.0, Room.KITCHEN, false, "Мікрохвильовка");
        microwave.setId(2);

        fridge = new KitchenAppliance("Fridge", "Samsung", 300.0, Room.KITCHEN, true, "Холодильник");
        fridge.setId(3);
    }

    @Test
    public void testSortByPowerAscending() {
        when(repository.loadAll()).thenReturn(Arrays.asList(microwave, tv, fridge));

        List<Appliance> sorted = service.sortByPower(true);
        assertEquals(3, sorted.size());
        assertEquals(tv, sorted.get(0));       // 150.0 W
        assertEquals(fridge, sorted.get(1));   // 300.0 W
        assertEquals(microwave, sorted.get(2)); // 1200.0 W
    }

    @Test
    public void testSortByPowerDescending() {
        when(repository.loadAll()).thenReturn(Arrays.asList(microwave, tv, fridge));

        List<Appliance> sorted = service.sortByPower(false);
        assertEquals(3, sorted.size());
        assertEquals(microwave, sorted.get(0)); // 1200.0 W
        assertEquals(fridge, sorted.get(1));    // 300.0 W
        assertEquals(tv, sorted.get(2));        // 150.0 W
    }

    @Test
    public void testSortByPowerDefault() {
        when(repository.loadAll()).thenReturn(Arrays.asList(microwave, tv, fridge));

        List<Appliance> sorted = service.sortByPower();
        assertEquals(3, sorted.size());
        assertEquals(tv, sorted.get(0));       // 150.0 W
        assertEquals(fridge, sorted.get(1));   // 300.0 W
        assertEquals(microwave, sorted.get(2)); // 1200.0 W
    }

    @Test
    public void testFindByPowerRange() {
        when(repository.loadAll()).thenReturn(Arrays.asList(microwave, tv, fridge));

        List<Appliance> result = service.findByPowerRange(200.0, 1000.0);
        assertEquals(1, result.size());
        assertEquals(fridge, result.get(0)); // 300.0 W is the only one in [200, 1000]

        List<Appliance> resultEmpty = service.findByPowerRange(2000.0, 3000.0);
        assertTrue(resultEmpty.isEmpty());
    }

    @Test
    public void testFilterByAllNull() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        List<Appliance> result = service.filterBy(null, null, null);
        assertEquals(3, result.size());
    }

    @Test
    public void testFilterByType() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        List<Appliance> result = service.filterBy("Розважальний", null, null);
        assertEquals(1, result.size());
        assertEquals(tv, result.get(0));
    }

    @Test
    public void testFilterByRoom() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        List<Appliance> result = service.filterBy(null, Room.KITCHEN, null);
        assertEquals(2, result.size());
        assertTrue(result.contains(microwave));
        assertTrue(result.contains(fridge));
    }

    @Test
    public void testFilterByPluggedIn() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        List<Appliance> result = service.filterBy(null, null, true);
        assertEquals(2, result.size());
        assertTrue(result.contains(tv));
        assertTrue(result.contains(fridge));

        List<Appliance> resultUnplugged = service.filterBy(null, null, false);
        assertEquals(1, resultUnplugged.size());
        assertEquals(microwave, resultUnplugged.get(0));
    }

    @Test
    public void testFilterByMultipleCriteria() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        List<Appliance> result1 = service.filterBy("Кухонний", Room.KITCHEN, true);
        assertEquals(1, result1.size());
        assertEquals(fridge, result1.get(0));

        List<Appliance> result2 = service.filterBy("Кухонний", Room.KITCHEN, false);
        assertEquals(1, result2.size());
        assertEquals(microwave, result2.get(0));

        List<Appliance> result3 = service.filterBy("Розважальний", Room.KITCHEN, true);
        assertTrue(result3.isEmpty());
    }

    @Test
    public void testGetTotalActiveConsumptionWatts() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        double total = service.getTotalActiveConsumptionWatts();
        assertEquals(450.0, total, 0.001);
    }

    @Test
    public void testEstimateMonthlyConsumptionKwh() {
        when(repository.loadAll()).thenReturn(Arrays.asList(tv, microwave, fridge));

        double estimate = service.estimateMonthlyConsumptionKwh(4.0);
        assertEquals(54.0, estimate, 0.001);
    }
}
