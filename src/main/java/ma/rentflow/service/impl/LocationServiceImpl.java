package ma.rentflow.service.impl;

import ma.rentflow.dao.LocationDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.integration.ClientLookupDAO;
import ma.rentflow.integration.DBConnectionProvider;
import ma.rentflow.integration.VehiculeInfo;
import ma.rentflow.integration.VehiculeLookupDAO;
import ma.rentflow.model.Location;
import ma.rentflow.service.LocationService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implémentation de {@link LocationService}.
 *
 * <h3>Règles métier respectées :</h3>
 * <ul>
 *   <li>Validation des dates côté serveur (non-null, dateFin > dateDebut).</li>
 *   <li>Prix calculé côté serveur : prixTotal = prixJournalier × nbJours,
 *       jamais accepté du navigateur.</li>
 *   <li>Vérification d'overlap dans une transaction avec verrou FOR UPDATE
 *       (empêche la double réservation simultanée).</li>
 *   <li>ANNULEE et TERMINEE n'entrent pas dans le calcul d'overlap.</li>
 * </ul>
 */
public class LocationServiceImpl implements LocationService {

    private final LocationDAO         locationDAO;
    private final ClientLookupDAO     clientLookupDAO;
    private final VehiculeLookupDAO   vehiculeLookupDAO;
    private final DBConnectionProvider dbConnectionProvider;

    public LocationServiceImpl(LocationDAO locationDAO,
                               ClientLookupDAO clientLookupDAO,
                               VehiculeLookupDAO vehiculeLookupDAO,
                               DBConnectionProvider dbConnectionProvider) {
        this.locationDAO          = Objects.requireNonNull(locationDAO);
        this.clientLookupDAO      = Objects.requireNonNull(clientLookupDAO);
        this.vehiculeLookupDAO    = Objects.requireNonNull(vehiculeLookupDAO);
        this.dbConnectionProvider = Objects.requireNonNull(dbConnectionProvider);
    }

    // =====================================================================
    // creerLocation
    // =====================================================================
    @Override
    public Location creerLocation(Location location) throws BusinessException {
        Objects.requireNonNull(location, "La location ne doit pas être null");
        validateDates(location.getDateDebut(), location.getDateFin());
        validateClientExists(location.getClientId());

        VehiculeInfo vehicule = fetchVehicule(location.getVehiculeId());

        // Recalcul du prix côté serveur — la valeur du navigateur est ignorée
        long nbJours = ChronoUnit.DAYS.between(location.getDateDebut(), location.getDateFin());
        location.setPrixTotal(vehicule.getPrixJournalier().multiply(BigDecimal.valueOf(nbJours)));
        location.setStatut(Location.STATUT_EN_ATTENTE);

        try (Connection conn = dbConnectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Verrouillage de la ligne véhicule (FOR UPDATE) → empêche 2 insertions simultanées
                if (!locationDAO.lockVehicule(conn, location.getVehiculeId())) {
                    throw new BusinessException("Véhicule introuvable (id=" + location.getVehiculeId() + ").");
                }
                // 2. Vérification d'overlap dans la transaction (après le verrou)
                if (locationDAO.hasOverlap(conn, location.getVehiculeId(),
                        location.getDateDebut(), location.getDateFin(), null)) {
                    throw new BusinessException(
                            "Ce véhicule est déjà réservé pour la période du "
                                    + location.getDateDebut() + " au " + location.getDateFin()
                                    + ". Choisissez des dates disponibles.");
                }
                // 3. Insertion
                Location created = locationDAO.insert(conn, location);
                conn.commit();
                return created;
            } catch (BusinessException be) {
                conn.rollback();
                throw be;
            } catch (Exception e) {
                conn.rollback();
                throw new BusinessException("Erreur lors de la création de la réservation : " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new BusinessException("Erreur de base de données : " + e.getMessage(), e);
        }
    }

    // =====================================================================
    // modifierLocation
    // =====================================================================
    @Override
    public Location modifierLocation(Location location) throws BusinessException {
        Objects.requireNonNull(location, "La location ne doit pas être null");
        if (location.getId() <= 0)
            throw new BusinessException("Identifiant de location invalide.");

        validateDates(location.getDateDebut(), location.getDateFin());
        validateClientExists(location.getClientId());
        VehiculeInfo vehicule = fetchVehicule(location.getVehiculeId());

        // Validation du statut (si fourni)
        if (location.getStatut() != null && !Location.STATUTS_VALIDES.contains(location.getStatut())) {
            throw new BusinessException("Statut invalide : " + location.getStatut()
                    + ". Valeurs autorisées : " + Location.STATUTS_VALIDES);
        }

        // Recalcul du prix côté serveur
        long nbJours = ChronoUnit.DAYS.between(location.getDateDebut(), location.getDateFin());
        location.setPrixTotal(vehicule.getPrixJournalier().multiply(BigDecimal.valueOf(nbJours)));

        try (Connection conn = dbConnectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!locationDAO.lockVehicule(conn, location.getVehiculeId())) {
                    throw new BusinessException("Véhicule introuvable (id=" + location.getVehiculeId() + ").");
                }
                // Exclure la location elle-même de la vérification d'overlap
                if (locationDAO.hasOverlap(conn, location.getVehiculeId(),
                        location.getDateDebut(), location.getDateFin(), location.getId())) {
                    throw new BusinessException(
                            "Modification impossible : le véhicule est déjà réservé pour cette période.");
                }
                boolean updated = locationDAO.update(conn, location);
                if (!updated) throw new BusinessException("Location introuvable (id=" + location.getId() + ").");
                conn.commit();
                return locationDAO.findById(conn, location.getId()).orElse(location);
            } catch (BusinessException be) {
                conn.rollback();
                throw be;
            } catch (Exception e) {
                conn.rollback();
                throw new BusinessException("Erreur lors de la modification : " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new BusinessException("Erreur de base de données : " + e.getMessage(), e);
        }
    }

    // =====================================================================
    // annulerLocation
    // =====================================================================
    @Override
    public void annulerLocation(int id) throws BusinessException {
        try {
            Optional<Location> opt = locationDAO.findById(id);
            if (opt.isEmpty())
                throw new BusinessException("Location introuvable (id=" + id + ").");
            Location loc = opt.get();
            if (Location.STATUT_ANNULEE.equals(loc.getStatut()))
                throw new BusinessException("Cette réservation est déjà annulée.");
            if (Location.STATUT_TERMINEE.equals(loc.getStatut()))
                throw new BusinessException("Impossible d'annuler une location déjà terminée.");
            locationDAO.updateStatut(id, Location.STATUT_ANNULEE);
        } catch (SQLException e) {
            throw new BusinessException("Erreur lors de l'annulation : " + e.getMessage(), e);
        }
    }

    // =====================================================================
    // Lecture
    // =====================================================================
    @Override
    public List<Location> listerLocations() throws BusinessException {
        try { return locationDAO.findAll(); }
        catch (SQLException e) { throw new BusinessException("Erreur de lecture : " + e.getMessage(), e); }
    }

    @Override
    public Optional<Location> getLocationById(int id) throws BusinessException {
        try { return locationDAO.findById(id); }
        catch (SQLException e) { throw new BusinessException("Erreur de lecture : " + e.getMessage(), e); }
    }

    @Override
    public List<Location> getHistoriqueLocations() throws BusinessException {
        return listerLocations();
    }

    @Override
    public List<Location> getHistoriqueByClient(int clientId) throws BusinessException {
        try { return locationDAO.findByClientId(clientId); }
        catch (SQLException e) { throw new BusinessException("Erreur de lecture : " + e.getMessage(), e); }
    }

    @Override
    public List<Location> getHistoriqueByVehicule(int vehiculeId) throws BusinessException {
        try { return locationDAO.findByVehiculeId(vehiculeId); }
        catch (SQLException e) { throw new BusinessException("Erreur de lecture : " + e.getMessage(), e); }
    }

    @Override
    public List<Location> getHistoriqueByFilters(Integer clientId, Integer vehiculeId, String statut)
            throws BusinessException {
        try { return locationDAO.findByFilters(clientId, vehiculeId, statut); }
        catch (SQLException e) { throw new BusinessException("Erreur de lecture : " + e.getMessage(), e); }
    }

    // =====================================================================
    // Calcul du prix (utilitaire public pour l'affichage dans les JSP via Command)
    // =====================================================================
    @Override
    public BigDecimal calculerPrixTotal(int vehiculeId, LocalDate dateDebut, LocalDate dateFin)
            throws BusinessException {
        validateDates(dateDebut, dateFin);
        VehiculeInfo vehicule = fetchVehicule(vehiculeId);
        long nbJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        return vehicule.getPrixJournalier().multiply(BigDecimal.valueOf(nbJours));
    }

    // =====================================================================
    // Méthodes privées
    // =====================================================================

    private void validateDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null) throw new BusinessException("La date de début est obligatoire.");
        if (dateFin   == null) throw new BusinessException("La date de fin est obligatoire.");
        if (!dateFin.isAfter(dateDebut))
            throw new BusinessException(
                    "La date de fin (" + dateFin + ") doit être strictement postérieure "
                            + "à la date de début (" + dateDebut + ").");
    }

    private void validateClientExists(int clientId) {
        try {
            if (clientLookupDAO.findById(clientId).isEmpty())
                throw new BusinessException("Client introuvable (id=" + clientId + ").");
        } catch (SQLException e) {
            throw new BusinessException("Erreur lors de la vérification du client : " + e.getMessage(), e);
        }
    }

    private VehiculeInfo fetchVehicule(int vehiculeId) {
        try {
            return vehiculeLookupDAO.findById(vehiculeId)
                    .orElseThrow(() -> new BusinessException(
                            "Véhicule introuvable (id=" + vehiculeId + ")."));
        } catch (SQLException e) {
            throw new BusinessException("Erreur lors de la récupération du véhicule : " + e.getMessage(), e);
        }
    }
}
