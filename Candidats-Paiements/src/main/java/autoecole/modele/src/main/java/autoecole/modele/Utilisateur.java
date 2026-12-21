package autoecole.modele;

public class Utilisateur {

    private int id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasseHash;
    private String sel;
    private RoleUtilisateur role;
    private boolean actif;
    private String dateCreation;
    private String derniereConnexion;

    public Utilisateur() {
        this.actif = true;
    }

    public Utilisateur(int id, String nom, String prenom, String login,
                       String motDePasseHash, String sel, RoleUtilisateur role,
                       boolean actif, String dateCreation, String derniereConnexion) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasseHash = motDePasseHash;
        this.sel = sel;
        this.role = role;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.derniereConnexion = derniereConnexion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public String getSel() { return sel; }
    public void setSel(String sel) { this.sel = sel; }

    public RoleUtilisateur getRole() { return role; }
    public void setRole(RoleUtilisateur role) { this.role = role; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    public String getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(String derniereConnexion) { this.derniereConnexion = derniereConnexion; }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + login + " - " + role + ")";
    }
}
