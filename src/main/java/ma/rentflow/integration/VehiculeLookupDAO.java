package ma.rentflow.integration;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interface d'accès aux données véhicules pour le module Locations.
 * Implémentée par VehiculeLookupDAOImpl (ma.rentflow.integration.impl).
 */
public interface VehiculeLookupDAO {
    Optional<VehiculeInfo> findById(int id)       throws SQLException;
    List<VehiculeInfo>     findAll()               throws SQLException;
    /** Retourne uniquement les véhicules dont statut = 'DISPONIBLE'. */
    List<VehiculeInfo>     findDisponibles()       throws SQLException;
}
