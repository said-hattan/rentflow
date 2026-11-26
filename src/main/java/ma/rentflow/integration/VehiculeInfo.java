package ma.rentflow.integration;

import java.math.BigDecimal;

/**
 * Contrat minimal d'un véhicule pour l'intégration avec le module Locations.
 * Basé sur la table vehicules(id, marque, modele, immatriculation,
 * prix_journalier, statut) de schema.sql.
 *
 * <p>disponible = true uniquement si statut = 'DISPONIBLE' (côté physique).
 * La disponibilité réelle sur une période se vérifie dans LocationService.
 */
public class VehiculeInfo {

    private int        id;
    private String     marque;
    private String     modele;
    private String     immatriculation;
    private BigDecimal prixJournalier;
    private boolean    disponible = true;

    public VehiculeInfo() {}

    public VehiculeInfo(int id, String marque, String modele,
                        String immatriculation, BigDecimal prixJournalier,
                        boolean disponible) {
        this.id              = id;
        this.marque          = marque;
        this.modele          = modele;
        this.immatriculation = immatriculation;
        this.prixJournalier  = prixJournalier;
        this.disponible      = disponible;
    }

    public int        getId()                          { return id; }
    public void       setId(int id)                    { this.id = id; }

    public String     getMarque()                      { return marque; }
    public void       setMarque(String marque)         { this.marque = marque; }

    public String     getModele()                      { return modele; }
    public void       setModele(String modele)         { this.modele = modele; }

    public String     getImmatriculation()                         { return immatriculation; }
    public void       setImmatriculation(String immatriculation)   { this.immatriculation = immatriculation; }

    public BigDecimal getPrixJournalier()                          { return prixJournalier; }
    public void       setPrixJournalier(BigDecimal prixJournalier) { this.prixJournalier = prixJournalier; }

    public boolean    isDisponible()                   { return disponible; }
    public void       setDisponible(boolean disponible){ this.disponible = disponible; }

    /** Retourne "Marque Modele". */
    public String getLibelle() {
        String ma = marque != null ? marque.trim() : "";
        String mo = modele != null ? modele.trim() : "";
        return (ma + " " + mo).trim();
    }
}
