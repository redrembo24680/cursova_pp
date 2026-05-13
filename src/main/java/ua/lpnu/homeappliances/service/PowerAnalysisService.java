package ua.lpnu.homeappliances.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.lpnu.homeappliances.dao.ApplianceRepository;
import ua.lpnu.homeappliances.model.Appliance;
import ua.lpnu.homeappliances.model.Room;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for power consumption analysis, sorting and range searches.
 *
 * <p>Intentionally separate from {@link ApartmentService} so that the two
 * services each have a single well-defined responsibility:
 * {@link ApartmentService} manages the appliance lifecycle;
 * {@code PowerAnalysisService} answers analytical queries about consumption.
 */
public class PowerAnalysisService {

    private static final Logger logger = LogManager.getLogger(PowerAnalysisService.class);

    private final ApplianceRepository repository;

    public PowerAnalysisService(ApplianceRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns all appliances sorted by power consumption.
     *
     * @param ascending true for ascending, false for descending
     */
    public List<Appliance> sortByPower(boolean ascending) {
        Comparator<Appliance> comparator = Comparator.comparingDouble(Appliance::getPowerWatts);
        if (!ascending) {
            comparator = comparator.reversed();
        }

        List<Appliance> sorted = repository.loadAll().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
        logger.info("Sorted {} appliances by power ({})", sorted.size(), ascending ? "ascending" : "descending");
        return sorted;
    }

    /**
     * Backward-compatible overload: ascending sort.
     */
    public List<Appliance> sortByPower() {
        return sortByPower(true);
    }

    /**
     * Returns all appliances whose rated power falls in [{@code minWatts}, {@code maxWatts}].
     */
    public List<Appliance> findByPowerRange(double minWatts, double maxWatts) {
        List<Appliance> result = repository.loadAll().stream()
                .filter(a -> a.getPowerWatts() >= minWatts && a.getPowerWatts() <= maxWatts)
                .collect(Collectors.toList());
        logger.info("Power-range query [{}, {}] W → {} result(s)", minWatts, maxWatts, result.size());
        return result;
    }

    /**
     * Filters appliances by type, room, and plug state.
     * Any parameter may be {@code null} to indicate "match all".
     */
    public List<Appliance> filterBy(String type, Room room, Boolean pluggedIn) {
        return repository.loadAll().stream()
                .filter(a -> type == null || a.getApplianceType().equals(type))
                .filter(a -> room == null || a.getRoom() == room)
                .filter(a -> pluggedIn == null || a.isPluggedIn() == pluggedIn)
                .collect(Collectors.toList());
    }

    /**
     * Returns the sum of power drawn by all currently connected appliances (watts).
     */
    public double getTotalActiveConsumptionWatts() {
        return repository.loadAll().stream()
                .filter(Appliance::isPluggedIn)
                .mapToDouble(Appliance::getPowerWatts)
                .sum();
    }

    /**
     * Estimates monthly electricity consumption in kWh for connected appliances.
     *
     * @param avgHoursPerDay average number of hours per day each appliance is active
     * @return estimated monthly consumption in kWh (30-day month)
     */
    public double estimateMonthlyConsumptionKwh(double avgHoursPerDay) {
        return repository.loadAll().stream()
                .filter(Appliance::isPluggedIn)
                .mapToDouble(a -> a.getHourlyConsumptionKwh() * avgHoursPerDay * 30)
                .sum();
    }
}
