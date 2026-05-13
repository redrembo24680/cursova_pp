package ua.lpnu.homeappliances.model;

/**
 * Represents a lighting appliance (LED lamp, floor lamp, chandelier, etc.).
 * Extra attributes: brightness in lumens and color temperature in Kelvin.
 */
public class LightingAppliance extends Appliance {

    private int lumens;
    private int colorTemperatureK;

    public LightingAppliance() {
    }

    public LightingAppliance(String name, String brand, double powerWatts,
                             Room room, boolean pluggedIn,
                             int lumens, int colorTemperatureK) {
        super(name, brand, powerWatts, room, pluggedIn);
        this.lumens = lumens;
        this.colorTemperatureK = colorTemperatureK;
    }

    @Override
    public String getApplianceType() {
        return "Освітлення";
    }

    public int getLumens() {
        return lumens;
    }

    public void setLumens(int lumens) {
        this.lumens = lumens;
    }

    public int getColorTemperatureK() {
        return colorTemperatureK;
    }

    public void setColorTemperatureK(int colorTemperatureK) {
        this.colorTemperatureK = colorTemperatureK;
    }

    @Override
    public String toString() {
        return super.toString()
                + String.format(" | Яскравість: %d лм | Колірна температура: %d K",
                lumens, colorTemperatureK);
    }
}
