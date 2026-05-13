package ua.lpnu.homeappliances.model;

/**
 * Models a residential electrical circuit breaker (автоматичний вимикач).
 *
 * <p>A {@code CircuitBreaker} has a rated capacity in watts and tracks
 * the current active load.  It can decide whether a new appliance may
 * safely be connected without tripping the breaker.
 */
public class CircuitBreaker {

    private double ratedCapacityWatts;
    private double activeLoadWatts;

    public CircuitBreaker(double ratedCapacityWatts) {
        this.ratedCapacityWatts = ratedCapacityWatts;
        this.activeLoadWatts = 0.0;
    }

    /**
     * Returns {@code true} if the appliance can be connected without exceeding
     * the rated capacity.
     */
    public boolean canConnect(Appliance appliance) {
        return activeLoadWatts + appliance.getPowerWatts() <= ratedCapacityWatts;
    }

    /**
     * Registers the appliance's power draw as active load.
     */
    public void connect(Appliance appliance) {
        activeLoadWatts += appliance.getPowerWatts();
    }

    /**
     * Removes the appliance's power draw from the active load.
     * Clamps to zero to avoid floating-point drift below zero.
     */
    public void disconnect(Appliance appliance) {
        activeLoadWatts = Math.max(0.0, activeLoadWatts - appliance.getPowerWatts());
    }

    /** Returns watts still available before the breaker trips. */
    public double getRemainingCapacityWatts() {
        return ratedCapacityWatts - activeLoadWatts;
    }

    public double getRatedCapacityWatts() {
        return ratedCapacityWatts;
    }

    public void setRatedCapacityWatts(double ratedCapacityWatts) {
        this.ratedCapacityWatts = ratedCapacityWatts;
    }

    public double getActiveLoadWatts() {
        return activeLoadWatts;
    }

    public void setActiveLoadWatts(double activeLoadWatts) {
        this.activeLoadWatts = activeLoadWatts;
    }
}
