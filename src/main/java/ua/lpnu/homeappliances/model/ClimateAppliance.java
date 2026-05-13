package ua.lpnu.homeappliances.model;

/**
 * Represents a climate control appliance (air conditioner, heater, fan, etc.).
 * Extra attributes: coverage area in square metres and operating mode.
 */
public class ClimateAppliance extends Appliance {

    private double coverageAreaM2;
    private String climateMode;

    public ClimateAppliance() {
    }

    public ClimateAppliance(String name, String brand, double powerWatts,
                            Room room, boolean pluggedIn,
                            double coverageAreaM2, String climateMode) {
        super(name, brand, powerWatts, room, pluggedIn);
        this.coverageAreaM2 = coverageAreaM2;
        this.climateMode = climateMode;
    }

    @Override
    public String getApplianceType() {
        return "Кліматичний";
    }

    public double getCoverageAreaM2() {
        return coverageAreaM2;
    }

    public void setCoverageAreaM2(double coverageAreaM2) {
        this.coverageAreaM2 = coverageAreaM2;
    }

    public String getClimateMode() {
        return climateMode;
    }

    public void setClimateMode(String climateMode) {
        this.climateMode = climateMode;
    }

    @Override
    public String toString() {
        return super.toString()
                + String.format(" | Площа: %.1f м² | Режим: %s", coverageAreaM2, climateMode);
    }
}
