package ua.lpnu.homeappliances.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApplianceTest {

    // ── KitchenAppliance ──────────────────────────────────────────────────────

    @Test
    void kitchenAppliance_getApplianceType_returnsKitchen() {
        KitchenAppliance ka = new KitchenAppliance("Холодильник", "Samsung", 150,
                Room.KITCHEN, false, "Холодильник");
        assertEquals("Кухонний", ka.getApplianceType());
    }

    @Test
    void kitchenAppliance_functionGetterSetter() {
        KitchenAppliance ka = new KitchenAppliance();
        ka.setFunction("Чайник");
        assertEquals("Чайник", ka.getFunction());
    }

    @Test
    void kitchenAppliance_toString_containsFunction() {
        KitchenAppliance ka = new KitchenAppliance("Кетер", "Bosch", 2200,
                Room.KITCHEN, true, "Духова шафа");
        assertTrue(ka.toString().contains("Духова шафа"));
    }

    // ── ClimateAppliance ──────────────────────────────────────────────────────

    @Test
    void climateAppliance_getApplianceType_returnsClimate() {
        ClimateAppliance ca = new ClimateAppliance("Кондиціонер", "LG", 1500,
                Room.LIVING_ROOM, false, 25.0, "Охолодження");
        assertEquals("Кліматичний", ca.getApplianceType());
    }

    @Test
    void climateAppliance_coverageAndModeGetterSetter() {
        ClimateAppliance ca = new ClimateAppliance();
        ca.setCoverageAreaM2(30.5);
        ca.setClimateMode("Опалення");
        assertEquals(30.5, ca.getCoverageAreaM2(), 0.001);
        assertEquals("Опалення", ca.getClimateMode());
    }

    @Test
    void climateAppliance_toString_containsAreaAndMode() {
        ClimateAppliance ca = new ClimateAppliance("AC", "Daikin", 2000,
                Room.BEDROOM, false, 20.0, "Вентиляція");
        String s = ca.toString();
        assertTrue(s.contains("20.0") || s.contains("20,0"));
        assertTrue(s.contains("Вентиляція"));
    }

    // ── EntertainmentAppliance ────────────────────────────────────────────────

    @Test
    void entertainmentAppliance_getApplianceType_returnsEntertainment() {
        EntertainmentAppliance ea = new EntertainmentAppliance("ТВ", "Sony", 120,
                Room.LIVING_ROOM, true, 55.0, "Телевізор");
        assertEquals("Розважальний", ea.getApplianceType());
    }

    @Test
    void entertainmentAppliance_screenAndTypeGetterSetter() {
        EntertainmentAppliance ea = new EntertainmentAppliance();
        ea.setScreenDiagonalInch(43.5);
        ea.setEntertainmentType("Комп'ютер");
        assertEquals(43.5, ea.getScreenDiagonalInch(), 0.001);
        assertEquals("Комп'ютер", ea.getEntertainmentType());
    }

    @Test
    void entertainmentAppliance_toString_withScreen() {
        EntertainmentAppliance ea = new EntertainmentAppliance("TV", "LG", 80,
                Room.BEDROOM, false, 55.0, "Телевізор");
        assertTrue(ea.toString().contains("55") || ea.toString().contains("Телевізор"));
    }

    @Test
    void entertainmentAppliance_toString_noScreen() {
        EntertainmentAppliance ea = new EntertainmentAppliance("Колонка", "JBL", 30,
                Room.LIVING_ROOM, false, 0.0, "Аудіосистема");
        assertTrue(ea.toString().contains("Аудіосистема"));
    }

    // ── LightingAppliance ─────────────────────────────────────────────────────

    @Test
    void lightingAppliance_getApplianceType_returnsLighting() {
        LightingAppliance la = new LightingAppliance("Лампа", "Philips", 9,
                Room.OFFICE, true, 800, 4000);
        assertEquals("Освітлення", la.getApplianceType());
    }

    @Test
    void lightingAppliance_lumensAndColorTempGetterSetter() {
        LightingAppliance la = new LightingAppliance();
        la.setLumens(1000);
        la.setColorTemperatureK(3000);
        assertEquals(1000, la.getLumens());
        assertEquals(3000, la.getColorTemperatureK());
    }

    @Test
    void lightingAppliance_toString_containsLumens() {
        LightingAppliance la = new LightingAppliance("Лампа", "IKEA", 12,
                Room.HALLWAY, false, 1200, 2700);
        String s = la.toString();
        assertTrue(s.contains("1200"));
        assertTrue(s.contains("2700"));
    }

    // ── Appliance base class ──────────────────────────────────────────────────

    @Test
    void appliance_getHourlyConsumptionKwh_correct() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000,
                Room.KITCHEN, false, "Чайник");
        assertEquals(2.0, ka.getHourlyConsumptionKwh(), 0.001);
    }

    @Test
    void appliance_getHourlyConsumptionKwh_smallWattage() {
        LightingAppliance la = new LightingAppliance("Лампа", "Osram", 9,
                Room.BEDROOM, false, 600, 3000);
        assertEquals(0.009, la.getHourlyConsumptionKwh(), 0.0001);
    }

    @Test
    void appliance_commonGettersSetters() {
        KitchenAppliance ka = new KitchenAppliance();
        ka.setId(42);
        ka.setName("Тест");
        ka.setBrand("TestBrand");
        ka.setPowerWatts(500.0);
        ka.setRoom(Room.BATHROOM);
        ka.setPluggedIn(true);
        ka.setSelected(true);

        assertEquals(42, ka.getId());
        assertEquals("Тест", ka.getName());
        assertEquals("TestBrand", ka.getBrand());
        assertEquals(500.0, ka.getPowerWatts(), 0.001);
        assertEquals(Room.BATHROOM, ka.getRoom());
        assertTrue(ka.isPluggedIn());
        assertTrue(ka.isSelected());
    }

    @Test
    void appliance_equals_sameObject() {
        KitchenAppliance ka = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        ka.setId(1);
        assertEquals(ka, ka);
    }

    @Test
    void appliance_equals_equalFields() {
        KitchenAppliance ka1 = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        ka1.setId(1);
        KitchenAppliance ka2 = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        ka2.setId(1);
        assertEquals(ka1, ka2);
        assertEquals(ka1.hashCode(), ka2.hashCode());
    }

    @Test
    void appliance_equals_differentId() {
        KitchenAppliance ka1 = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        ka1.setId(1);
        KitchenAppliance ka2 = new KitchenAppliance("Холодильник", "LG", 150,
                Room.KITCHEN, false, "Холодильник");
        ka2.setId(2);
        assertNotEquals(ka1, ka2);
    }

    @Test
    void appliance_equals_nonApplianceObject() {
        KitchenAppliance ka = new KitchenAppliance("X", "Y", 100, Room.KITCHEN, false, "Z");
        assertNotEquals(ka, "string");
        assertNotEquals(ka, null);
    }

    @Test
    void appliance_equals_differentFields() {
        KitchenAppliance base = new KitchenAppliance("Холодильник", "LG", 150, Room.KITCHEN, false, "Холодильник");
        base.setId(1);

        KitchenAppliance diffName = new KitchenAppliance("Інший", "LG", 150, Room.KITCHEN, false, "Холодильник");
        diffName.setId(1);
        assertNotEquals(base, diffName);

        KitchenAppliance diffBrand = new KitchenAppliance("Холодильник", "Samsung", 150, Room.KITCHEN, false, "Холодильник");
        diffBrand.setId(1);
        assertNotEquals(base, diffBrand);

        KitchenAppliance diffPower = new KitchenAppliance("Холодильник", "LG", 200, Room.KITCHEN, false, "Холодильник");
        diffPower.setId(1);
        assertNotEquals(base, diffPower);

        KitchenAppliance diffRoom = new KitchenAppliance("Холодильник", "LG", 150, Room.BEDROOM, false, "Холодильник");
        diffRoom.setId(1);
        assertNotEquals(base, diffRoom);

        KitchenAppliance diffPlugged = new KitchenAppliance("Холодильник", "LG", 150, Room.KITCHEN, true, "Холодильник");
        diffPlugged.setId(1);
        assertNotEquals(base, diffPlugged);
    }

    @Test
    void appliance_toString_nullRoom() {
        KitchenAppliance ka = new KitchenAppliance("Чайник", "Tefal", 2000, null, false, "Чайник");
        assertTrue(ka.toString().contains("—"));
    }

    @Test
    void appliance_toString_containsBasicInfo() {
        ClimateAppliance ca = new ClimateAppliance("Обігрівач", "Electrolux", 1500,
                Room.BEDROOM, true, 15.0, "Опалення");
        String s = ca.toString();
        assertTrue(s.contains("Обігрівач"));
        assertTrue(s.contains("1500"));
        assertTrue(s.contains("увімкнено"));
    }

    @Test
    void appliance_toString_unplugged() {
        LightingAppliance la = new LightingAppliance("Лампа", "X", 10,
                Room.HALLWAY, false, 500, 3000);
        assertTrue(la.toString().contains("вимкнено"));
    }

    // ── Room enum ─────────────────────────────────────────────────────────────

    @Test
    void room_getDisplayName_allValues() {
        assertEquals("Кухня", Room.KITCHEN.getDisplayName());
        assertEquals("Вітальня", Room.LIVING_ROOM.getDisplayName());
        assertEquals("Спальня", Room.BEDROOM.getDisplayName());
        assertEquals("Ванна кімната", Room.BATHROOM.getDisplayName());
        assertEquals("Кабінет", Room.OFFICE.getDisplayName());
        assertEquals("Коридор", Room.HALLWAY.getDisplayName());
        assertEquals("Дитяча кімната", Room.CHILDREN_ROOM.getDisplayName());
    }

    @Test
    void room_toString_equalsDisplayName() {
        for (Room r : Room.values()) {
            assertEquals(r.getDisplayName(), r.toString());
        }
    }
}
