package ua.lpnu.homeappliances.dao;

import ua.lpnu.homeappliances.model.Appliance;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link Appliance} entities.
 * Follows the Repository pattern: named methods reflect domain operations.
 */
public interface ApplianceRepository {

    /** Persists a new appliance and returns its generated id. */
    int persist(Appliance appliance);

    /** Finds a single appliance by its id. */
    Optional<Appliance> findById(int id);

    /** Returns all stored appliances. */
    List<Appliance> loadAll();

    /** Persists changes to an existing appliance. */
    void modify(Appliance appliance);

    /** Removes the appliance with the given id. */
    void remove(int id);

    /** Removes every appliance from storage. */
    void removeAll();
}
