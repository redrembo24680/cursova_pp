package ua.lpnu.homeappliances.model;

import java.util.Objects;

/**
 * Abstract base class representing a home electrical appliance.
 * Stores common attributes shared by all appliance types.
 */
public abstract class Appliance {

    private int id;
    private String name;
    private String brand;
    private double powerWatts;
    private Room room;
    private boolean pluggedIn;
    private boolean selected;

    protected Appliance() {
    }

    protected Appliance(String name, String brand, double powerWatts, Room room, boolean pluggedIn) {
        this.name = name;
        this.brand = brand;
        this.powerWatts = powerWatts;
        this.room = room;
        this.pluggedIn = pluggedIn;
    }

    /**
     * Returns the human-readable type of the appliance (e.g. "Кухонний").
     */
    public abstract String getApplianceType();

    /**
     * Returns hourly power consumption in kWh (regardless of plug state).
     */
    public double getHourlyConsumptionKwh() {
        return powerWatts / 1000.0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getPowerWatts() {
        return powerWatts;
    }

    public void setPowerWatts(double powerWatts) {
        this.powerWatts = powerWatts;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public boolean isPluggedIn() {
        return pluggedIn;
    }

    public void setPluggedIn(boolean pluggedIn) {
        this.pluggedIn = pluggedIn;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appliance that)) return false;
        return id == that.id
                && Double.compare(that.powerWatts, powerWatts) == 0
                && pluggedIn == that.pluggedIn
                && Objects.equals(name, that.name)
                && Objects.equals(brand, that.brand)
                && room == that.room;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, brand, powerWatts, room, pluggedIn);
    }

    @Override
    public String toString() {
        return String.format("%s [%s, %s, %.1f Вт, %s, %s]",
                name, getApplianceType(), brand, powerWatts,
                room != null ? room.getDisplayName() : "—",
                pluggedIn ? "увімкнено" : "вимкнено");
    }
}
