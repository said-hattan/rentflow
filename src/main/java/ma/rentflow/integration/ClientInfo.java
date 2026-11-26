package ma.rentflow.integration;

/**
 * Contrat minimal d'un client pour l'intégration avec le module Locations.
 * Basé sur la table clients(id, nom, prenom, telephone, email, ...) de schema.sql.
 */
public class ClientInfo {

    private int    id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    public ClientInfo() {}

    public ClientInfo(int id, String nom, String prenom, String telephone, String email) {
        this.id        = id;
        this.nom       = nom;
        this.prenom    = prenom;
        this.telephone = telephone;
        this.email     = email;
    }

    public int    getId()        { return id; }
    public void   setId(int id)  { this.id = id; }

    public String getNom()             { return nom; }
    public void   setNom(String nom)   { this.nom = nom; }

    public String getPrenom()               { return prenom; }
    public void   setPrenom(String prenom)  { this.prenom = prenom; }

    public String getTelephone()                    { return telephone; }
    public void   setTelephone(String telephone)    { this.telephone = telephone; }

    public String getEmail()               { return email; }
    public void   setEmail(String email)   { this.email = email; }

    /** Retourne "Nom Prénom". */
    public String getNomComplet() {
        String n = nom    != null ? nom.trim()    : "";
        String p = prenom != null ? prenom.trim() : "";
        return (n + " " + p).trim();
    }
}
