package ua.lpnu.homeappliances.model;

/**
 * Represents an apartment and delegates all power-limit enforcement
 * to an embedded {@link CircuitBreaker}.
 *
 * <p>Separation of concerns: power-budget logic lives in {@link CircuitBreaker}
 * while {@code Apartment} acts as the domain aggregate root.
 */
public class Apartment {

    private final CircuitBreaker circuitBreaker;

    public Apartment(double ratedCapacityWatts) {
        this.circuitBreaker = new CircuitBreaker(ratedCapacityWatts);
    }

    /** Delegates to the circuit breaker to check whether connecting is safe. */
    public boolean canPlugIn(Appliance appliance) {
        return circuitBreaker.canConnect(appliance);
    }

    /** Registers the appliance power draw on the circuit breaker. */
    public void plugIn(Appliance appliance) {
        circuitBreaker.connect(appliance);
    }

    /** Removes the appliance power draw from the circuit breaker. */
    public void unplug(Appliance appliance) {
        circuitBreaker.disconnect(appliance);
    }

    /** Returns watts remaining before the circuit breaker trips. */
    public double getRemainingPowerWatts() {
        return circuitBreaker.getRemainingCapacityWatts();
    }

    public double getMaxPowerWatts() {
        return circuitBreaker.getRatedCapacityWatts();
    }

    public void setMaxPowerWatts(double watts) {
        circuitBreaker.setRatedCapacityWatts(watts);
    }

    public double getCurrentPowerWatts() {
        return circuitBreaker.getActiveLoadWatts();
    }

    public void setCurrentPowerWatts(double watts) {
        circuitBreaker.setActiveLoadWatts(watts);
    }

    /** Direct access to the circuit breaker for advanced power analysis. */
    public CircuitBreaker getCircuitBreaker() {
        return circuitBreaker;
    }
}
