package ua.lpnu.homeappliances.model;

/**
 * Represents a kitchen electrical appliance (refrigerator, microwave, kettle, etc.).
 * Extra attribute: kitchen function describing what the appliance does.
 */
public class KitchenAppliance extends Appliance {

    private String function;

    public KitchenAppliance() {
    }

    public KitchenAppliance(String name, String brand, double powerWatts,
                            Room room, boolean pluggedIn, String function) {
        super(name, brand, powerWatts, room, pluggedIn);
        this.function = function;
    }

    @Override
    public String getApplianceType() {
        return "Кухонний";
    }

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Функція: %s", function);
    }
}
