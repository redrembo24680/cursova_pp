package ua.lpnu.homeappliances.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApartmentTest {

    private Apartment apartment;

    @BeforeEach
    void setUp() {
        apartment = new Apartment(3500.0);
    }

    @Test
    void constructor_setsMaxPowerAndZeroCurrent() {
        assertEquals(3500.0, apartment.getMaxPowerWatts(), 0.001);
        assertEquals(0.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void canPlugIn_whenFits_returnsTrue() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        assertTrue(apartment.canPlugIn(ka));
    }

    @Test
    void canPlugIn_whenExceeds_returnsFalse() {
        KitchenAppliance bigAppliance = new KitchenAppliance("Піч", "Bosch", 4000,
                Room.KITCHEN, false, "Духова шафа");
        assertFalse(apartment.canPlugIn(bigAppliance));
    }

    @Test
    void canPlugIn_exactlyAtLimit_returnsTrue() {
        KitchenAppliance ka = new KitchenAppliance("X", "Y", 3500, Room.KITCHEN, false, "Z");
        assertTrue(apartment.canPlugIn(ka));
    }

    @Test
    void canPlugIn_oneBeyondLimit_returnsFalse() {
        KitchenAppliance ka = new KitchenAppliance("X", "Y", 3500.1, Room.KITCHEN, false, "Z");
        assertFalse(apartment.canPlugIn(ka));
    }

    @Test
    void plugIn_increasesCurrent() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        apartment.plugIn(ka);
        assertEquals(2000.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void plugIn_multipleDevices_accumulatesPower() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        LightingAppliance la = new LightingAppliance("Лампа", "Philips", 9,
                Room.KITCHEN, false, 800, 4000);
        apartment.plugIn(ka);
        apartment.plugIn(la);
        assertEquals(2009.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void unplug_decreasesCurrent() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        apartment.plugIn(ka);
        apartment.unplug(ka);
        assertEquals(0.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void unplug_doesNotGoBelowZero() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        // Unplug without plugging in — should clamp to 0
        apartment.unplug(ka);
        assertEquals(0.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void getRemainingPowerWatts_afterPlugIn() {
        KitchenAppliance ka = new KitchenAppliance("Мікрохвильовка", "Samsung", 1000,
                Room.KITCHEN, false, "Мікрохвильовка");
        apartment.plugIn(ka);
        assertEquals(2500.0, apartment.getRemainingPowerWatts(), 0.001);
    }

    @Test
    void setCurrentPowerWatts_updatesValue() {
        apartment.setCurrentPowerWatts(1500.0);
        assertEquals(1500.0, apartment.getCurrentPowerWatts(), 0.001);
    }

    @Test
    void setMaxPowerWatts_updatesValue() {
        apartment.setMaxPowerWatts(5000.0);
        assertEquals(5000.0, apartment.getMaxPowerWatts(), 0.001);
    }

    @Test
    void canPlugIn_afterPartialLoad_respectsCurrent() {
        KitchenAppliance big = new KitchenAppliance("Пральна", "Bosch", 3000,
                Room.BATHROOM, false, "Пральна машина");
        apartment.plugIn(big);  // current = 3000
        KitchenAppliance kettle = new KitchenAppliance("Чайник", "Tefal", 600,
                Room.KITCHEN, false, "Чайник");
        assertFalse(apartment.canPlugIn(kettle));  // 3000 + 600 > 3500
    }

    @Test
    void getCircuitBreaker_returnsInstance() {
        assertNotNull(apartment.getCircuitBreaker());
    }
}
