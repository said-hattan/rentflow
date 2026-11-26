package ma.rentflow.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/**
 * Entité représentant une location (réservation) de véhicule.
 *
 * <p>Convention de période : intervalle semi-ouvert [dateDebut, dateFin).
 * Le jour dateDebut est inclus, le jour dateFin est exclu (jour de retour libre).
 * Durée en jours : {@code ChronoUnit.DAYS.between(dateDebut, dateFin)}.
 *
 * <p>Statuts valides : EN_ATTENTE, CONFIRMEE, TERMINEE, ANNULEE
 * (EN_COURS supprimé pour correspondre au schéma central).
 */
public class Location {

    // --- Constantes de statut (correspond aux CHECK du schema.sql central) ---
    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_CONFIRMEE  = "CONFIRMEE";
    public static final String STATUT_TERMINEE   = "TERMINEE";
    public static final String STATUT_ANNULEE    = "ANNULEE";

    public static final Set<String> STATUTS_VALIDES = Set.of(
            STATUT_EN_ATTENTE, STATUT_CONFIRMEE, STATUT_TERMINEE, STATUT_ANNULEE
    );

    /** Statuts qui bloquent la disponibilité d'un véhicule. */
    public static final Set<String> STATUTS_BLOQUANTS = Set.of(
            STATUT_EN_ATTENTE, STATUT_CONFIRMEE
    );

    // --- Champs persistés (colonnes de la table locations) ---
    private int           id;
    private int           clientId;
    private int           vehiculeId;
    private LocalDate     dateDebut;
    private LocalDate     dateFin;
    private BigDecimal    prixTotal;
    private String        statut   = STATUT_EN_ATTENTE;
    private LocalDateTime dateCreation;

    // --- Champs de jointure (affichage uniquement, non persistés) ---
    private String     clientNom;
    private String     vehiculeModele;
    private String     vehiculeImmatriculation;
    private BigDecimal prixJournalier;

    public Location() {}

    public Location(int id, int clientId, int vehiculeId,
                    LocalDate dateDebut, LocalDate dateFin,
                    BigDecimal prixTotal, String statut) {
        this.id         = id;
        this.clientId   = clientId;
        this.vehiculeId = vehiculeId;
        this.dateDebut  = dateDebut;
        this.dateFin    = dateFin;
        this.prixTotal  = prixTotal;
        this.statut     = statut;
    }

    // --- Méthode métier ---

    /**
     * Nombre de jours de location selon la convention semi-ouverte.
     * Exemple : [2026-12-01, 2026-12-05) = 4 jours.
     * Retourne 0 si les dates sont nulles ou incohérentes.
     */
    public long getNbJours() {
        if (dateDebut == null || dateFin == null || !dateFin.isAfter(dateDebut)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    // --- Getters / Setters ---

    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }

    public int getClientId()                        { return clientId; }
    public void setClientId(int clientId)           { this.clientId = clientId; }

    public int getVehiculeId()                      { return vehiculeId; }
    public void setVehiculeId(int vehiculeId)       { this.vehiculeId = vehiculeId; }

    public LocalDate getDateDebut()                 { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut)   { this.dateDebut = dateDebut; }

    public LocalDate getDateFin()                   { return dateFin; }
    public void setDateFin(LocalDate dateFin)       { this.dateFin = dateFin; }

    public BigDecimal getPrixTotal()                { return prixTotal; }
    public void setPrixTotal(BigDecimal prixTotal)  { this.prixTotal = prixTotal; }

    public String getStatut()                       { return statut; }
    public void setStatut(String statut)            { this.statut = statut; }

    public LocalDateTime getDateCreation()                      { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation)     { this.dateCreation = dateCreation; }

    public String getClientNom()                            { return clientNom; }
    public void setClientNom(String clientNom)              { this.clientNom = clientNom; }

    public String getVehiculeModele()                       { return vehiculeModele; }
    public void setVehiculeModele(String vehiculeModele)    { this.vehiculeModele = vehiculeModele; }

    public String getVehiculeImmatriculation()                              { return vehiculeImmatriculation; }
    public void setVehiculeImmatriculation(String vehiculeImmatriculation)  { this.vehiculeImmatriculation = vehiculeImmatriculation; }

    public BigDecimal getPrixJournalier()                       { return prixJournalier; }
    public void setPrixJournalier(BigDecimal prixJournalier)    { this.prixJournalier = prixJournalier; }

    @Override
    public String toString() {
        return "Location{id=" + id + ", clientId=" + clientId + ", vehiculeId=" + vehiculeId
                + ", dateDebut=" + dateDebut + ", dateFin=" + dateFin
                + ", prixTotal=" + prixTotal + ", statut='" + statut + "'}";
    }
}
