package ua.lpnu.homeappliances.dao;

import ua.lpnu.homeappliances.model.Apartment;

/**
 * Repository interface for persisting {@link Apartment} circuit-breaker configuration.
 */
public interface ApartmentConfigRepository {

    /**
     * Loads the apartment configuration from storage.
     * Returns a default instance (3500 W) when no record exists yet.
     */
    Apartment loadConfig();

    /**
     * Persists the apartment configuration (circuit-breaker capacity).
     */
    void persistConfig(Apartment apartment);
}
