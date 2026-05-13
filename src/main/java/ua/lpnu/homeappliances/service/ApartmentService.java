package ua.lpnu.homeappliances.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.dao.ApplianceRepository;
import ua.lpnu.homeappliances.dao.ApartmentConfigRepository;
import ua.lpnu.homeappliances.model.Apartment;
import ua.lpnu.homeappliances.model.Appliance;

import java.util.List;

/**
 * Application service for the Home Appliances domain.
 * Responsible for CRUD operations and plug state management.
 *
 * <p>Power analysis operations (sorting, range search, consumption estimates)
 * are intentionally delegated to {@link PowerAnalysisService} to keep
 * this service focused on a single responsibility.
 */
public class ApartmentService {

    private static final Logger logger = LogManager.getLogger(ApartmentService.class);

    private final ApplianceRepository repository;
    private final ApartmentConfigRepository configRepository;
    private Apartment apartment;

    public ApartmentService(ApplianceRepository repository, ApartmentConfigRepository configRepository) {
        this.repository = repository;
        this.configRepository = configRepository;
        this.apartment = configRepository.loadConfig();
        recalculateActiveLoad();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Registers a new appliance.  If it is flagged as plugged in but the
     * circuit breaker would trip, it is stored as unplugged instead.
     */
    public void register(Appliance appliance) {
        if (appliance.isPluggedIn() && !apartment.canPlugIn(appliance)) {
            logger.warn("Circuit-breaker limit — registering '{}' as unplugged", appliance.getName());
            appliance.setPluggedIn(false);
        }
        repository.persist(appliance);
        if (appliance.isPluggedIn()) {
            apartment.plugIn(appliance);
        }
        logger.info("Registered appliance '{}'", appliance.getName());
    }

    /**
     * Removes an appliance.  Its power draw is removed from the active load
     * if it was plugged in.
     */
    public void deregister(Appliance appliance) {
        if (appliance.isPluggedIn()) {
            apartment.unplug(appliance);
        }
        repository.remove(appliance.getId());
        logger.info("Deregistered appliance id={}", appliance.getId());
    }

    /**
     * Saves changes to an existing appliance and adjusts the active load
     * for any plug-state transition.
     */
    public void modify(Appliance original, Appliance updated) {
        if (original.isPluggedIn()) {
            apartment.unplug(original);
        }
        if (updated.isPluggedIn() && !apartment.canPlugIn(updated)) {
            logger.warn("Circuit-breaker limit — modifying '{}' as unplugged", updated.getName());
            updated.setPluggedIn(false);
        }
        repository.modify(updated);
        if (updated.isPluggedIn()) {
            apartment.plugIn(updated);
        }
        logger.info("Modified appliance id={}", updated.getId());
    }

    /** Returns all stored appliances. */
    public List<Appliance> listAll() {
        return repository.loadAll();
    }

    // ── Plug management ───────────────────────────────────────────────────────

    /**
     * Connects an appliance to the power grid if the circuit breaker allows it.
     *
     * @return {@code true} on success; {@code false} when the limit would be exceeded
     */
    public boolean connect(Appliance appliance) {
        if (!apartment.canPlugIn(appliance)) {
            logger.warn("Cannot connect '{}': circuit breaker ({} W) would trip",
                    appliance.getName(), apartment.getMaxPowerWatts());
            return false;
        }
        appliance.setPluggedIn(true);
        repository.modify(appliance);
        apartment.plugIn(appliance);
        logger.info("Connected '{}' ({} W)", appliance.getName(), appliance.getPowerWatts());
        return true;
    }

    /** Disconnects an appliance from the power grid. */
    public void disconnect(Appliance appliance) {
        appliance.setPluggedIn(false);
        repository.modify(appliance);
        apartment.unplug(appliance);
        logger.info("Disconnected '{}'", appliance.getName());
    }

    // ── Settings ──────────────────────────────────────────────────────────────

    public Apartment getApartment() {
        return apartment;
    }

    /** Persists the current apartment circuit-breaker configuration. */
    public void saveConfiguration() {
        configRepository.persistConfig(apartment);
        logger.info("Configuration saved: ratedCapacity={} W", apartment.getMaxPowerWatts());
    }

    /** Removes all appliances and resets the active load counter. */
    public void clearAll() {
        repository.removeAll();
        apartment.setCurrentPowerWatts(0);
        logger.info("All appliances removed");
    }

    // ── Private ───────────────────────────────────────────────────────────────

    private void recalculateActiveLoad() {
        double total = repository.loadAll().stream()
                .filter(Appliance::isPluggedIn)
                .mapToDouble(Appliance::getPowerWatts)
                .sum();
        apartment.setCurrentPowerWatts(total);
    }
}
