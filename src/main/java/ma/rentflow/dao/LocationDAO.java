package ma.rentflow.dao;

import ma.rentflow.model.Location;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interface DAO pour les locations.
 * Chaque méthode "avec Connection" est destinée à être appelée
 * dans le cadre d'une transaction gérée par LocationServiceImpl.
 */
public interface LocationDAO {

    // --- Lecture ---
    Optional<Location> findById(int id)                                              throws SQLException;
    Optional<Location> findById(Connection conn, int id)                             throws SQLException;
    List<Location>     findAll()                                                     throws SQLException;
    List<Location>     findByClientId(int clientId)                                  throws SQLException;
    List<Location>     findByVehiculeId(int vehiculeId)                              throws SQLException;
    List<Location>     findByStatut(String statut)                                   throws SQLException;
    List<Location>     findByFilters(Integer clientId, Integer vehiculeId,
                                     String statut)                                  throws SQLException;

    // --- Vérification de disponibilité ---

    /**
     * Vérifie si une période chevauche une location existante du véhicule.
     * Ignore les statuts ANNULEE et TERMINEE.
     * @param excludeLocationId id à exclure (utile lors d'une modification)
     */
    boolean hasOverlap(int vehiculeId, LocalDate dateDebut, LocalDate dateFin,
                       Integer excludeLocationId)                                     throws SQLException;

    boolean hasOverlap(Connection conn, int vehiculeId, LocalDate dateDebut,
                       LocalDate dateFin, Integer excludeLocationId)                 throws SQLException;

    /** Pose un verrou FOR UPDATE sur la ligne véhicule (prévention double réservation). */
    boolean lockVehicule(Connection conn, int vehiculeId)                            throws SQLException;

    // --- Écriture ---
    Location insert(Location location)                   throws SQLException;
    Location insert(Connection conn, Location location)  throws SQLException;

    boolean update(Location location)                    throws SQLException;
    boolean update(Connection conn, Location location)   throws SQLException;

    boolean updateStatut(int id, String statut)                       throws SQLException;
    boolean updateStatut(Connection conn, int id, String statut)      throws SQLException;
}
