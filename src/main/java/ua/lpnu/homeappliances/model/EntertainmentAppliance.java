package ua.lpnu.homeappliances.model;

/**
 * Represents an entertainment appliance (TV, computer, game console, audio system, etc.).
 * Extra attributes: screen diagonal in inches (0 if no screen) and appliance sub-type.
 */
public class EntertainmentAppliance extends Appliance {

    private double screenDiagonalInch;
    private String entertainmentType;

    public EntertainmentAppliance() {
    }

    public EntertainmentAppliance(String name, String brand, double powerWatts,
                                  Room room, boolean pluggedIn,
                                  double screenDiagonalInch, String entertainmentType) {
        super(name, brand, powerWatts, room, pluggedIn);
        this.screenDiagonalInch = screenDiagonalInch;
        this.entertainmentType = entertainmentType;
    }

    @Override
    public String getApplianceType() {
        return "Розважальний";
    }

    public double getScreenDiagonalInch() {
        return screenDiagonalInch;
    }

    public void setScreenDiagonalInch(double screenDiagonalInch) {
        this.screenDiagonalInch = screenDiagonalInch;
    }

    public String getEntertainmentType() {
        return entertainmentType;
    }

    public void setEntertainmentType(String entertainmentType) {
        this.entertainmentType = entertainmentType;
    }

    @Override
    public String toString() {
        String diagonal = screenDiagonalInch > 0
                ? String.format(" | Діагональ: %.1f\"", screenDiagonalInch)
                : "";
        return super.toString() + String.format(" | Вид: %s%s", entertainmentType, diagonal);
    }
}
