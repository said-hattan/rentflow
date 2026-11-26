package ma.rentflow.dao.impl;

import ma.rentflow.dao.LocationDAO;
import ma.rentflow.model.Location;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Simple in‑memory implementation of {@link LocationDAO} used only for unit tests.
 * It does not interact with a real database; all data is kept in a {@link List}.
 */
public class InMemoryLocationDAO implements LocationDAO {
    private final List<Location> storage = new ArrayList<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    // ---------------------------------------------------------------------
    // Helper methods (ignore Connection parameters – not used in memory)
    // ---------------------------------------------------------------------
    @Override
    public Optional<Location> findById(int id) throws SQLException {
        return storage.stream().filter(l -> l.getId() == id).findFirst();
    }

    @Override
    public Optional<Location> findById(Connection conn, int id) throws SQLException {
        return findById(id);
    }

    @Override
    public List<Location> findAll() throws SQLException {
        return new ArrayList<>(storage);
    }

    @Override
    public List<Location> findByClientId(int clientId) throws SQLException {
        return storage.stream().filter(l -> l.getClientId() == clientId).collect(Collectors.toList());
    }

    @Override
    public List<Location> findByVehiculeId(int vehiculeId) throws SQLException {
        return storage.stream().filter(l -> l.getVehiculeId() == vehiculeId).collect(Collectors.toList());
    }

    @Override
    public List<Location> findByStatut(String statut) throws SQLException {
        return storage.stream().filter(l -> statut.equals(l.getStatut())).collect(Collectors.toList());
    }

    @Override
    public List<Location> findByFilters(Integer clientId, Integer vehiculeId, String statut) throws SQLException {
        return storage.stream()
                .filter(l -> clientId == null || l.getClientId() == clientId)
                .filter(l -> vehiculeId == null || l.getVehiculeId() == vehiculeId)
                .filter(l -> statut == null || statut.equals(l.getStatut()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasOverlap(int vehiculeId, LocalDate dateDebut, LocalDate dateFin, Integer excludeLocationId) throws SQLException {
        return storage.stream()
                .filter(l -> l.getVehiculeId() == vehiculeId)
                .filter(l -> !Location.STATUT_ANNULEE.equals(l.getStatut()) && !Location.STATUT_TERMINEE.equals(l.getStatut()))
                .filter(l -> excludeLocationId == null || l.getId() != excludeLocationId)
                .anyMatch(l -> l.getDateDebut().isBefore(dateFin) && l.getDateFin().isAfter(dateDebut));
    }

    @Override
    public boolean hasOverlap(Connection conn, int vehiculeId, LocalDate dateDebut, LocalDate dateFin, Integer excludeLocationId) throws SQLException {
        return hasOverlap(vehiculeId, dateDebut, dateFin, excludeLocationId);
    }

    @Override
    public boolean lockVehicule(Connection conn, int vehiculeId) throws SQLException {
        // No locking needed for in‑memory version – always true.
        return true;
    }

    @Override
    public Location insert(Location location) throws SQLException {
        // Not used in tests (the version with Connection is called). Delegates to the other method.
        return insert(null, location);
    }

    @Override
    public Location insert(Connection conn, Location location) throws SQLException {
        location.setId(idGenerator.getAndIncrement());
        storage.add(location);
        return location;
    }

    @Override
    public boolean update(Location location) throws SQLException {
        return update(null, location);
    }

    @Override
    public boolean update(Connection conn, Location location) throws SQLException {
        for (int i = 0; i < storage.size(); i++) {
            if (storage.get(i).getId() == location.getId()) {
                storage.set(i, location);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean updateStatut(int id, String statut) throws SQLException {
        return updateStatut(null, id, statut);
    }

    @Override
    public boolean updateStatut(Connection conn, int id, String statut) throws SQLException {
        for (Location l : storage) {
            if (l.getId() == id) {
                l.setStatut(statut);
                return true;
            }
        }
        return false;
    }
}
