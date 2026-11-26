package ma.rentflow.service;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.model.Location;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service métier pour les locations.
 * Toute règle métier doit passer par ce service, jamais directement par le DAO.
 */
public interface LocationService {

    /** Crée une nouvelle location. Recalcule le prix côté serveur. */
    Location creerLocation(Location location)   throws BusinessException;

    /** Modifie une location existante. Recalcule le prix côté serveur. */
    Location modifierLocation(Location location) throws BusinessException;

    /** Annule une location (passe le statut à ANNULEE). */
    void annulerLocation(int id)                throws BusinessException;

    /** Retourne toutes les locations (admin). */
    List<Location> listerLocations()            throws BusinessException;

    /** Retourne une location par son id. */
    Optional<Location> getLocationById(int id)  throws BusinessException;

    /** Historique complet (toutes locations, tous statuts). */
    List<Location> getHistoriqueLocations()     throws BusinessException;

    /** Historique d'un client. */
    List<Location> getHistoriqueByClient(int clientId)    throws BusinessException;

    /** Historique d'un véhicule. */
    List<Location> getHistoriqueByVehicule(int vehiculeId) throws BusinessException;

    /** Historique filtré (null = pas de filtre sur ce champ). */
    List<Location> getHistoriqueByFilters(Integer clientId, Integer vehiculeId, String statut)
            throws BusinessException;

    /**
     * Calcule le prix total à partir du véhicule et des dates (côté serveur).
     * nbJours = ChronoUnit.DAYS.between(dateDebut, dateFin)
     */
    BigDecimal calculerPrixTotal(int vehiculeId, LocalDate dateDebut, LocalDate dateFin)
            throws BusinessException;
}
