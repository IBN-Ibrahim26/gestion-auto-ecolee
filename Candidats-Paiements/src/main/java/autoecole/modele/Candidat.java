package autoecole.modele;

/** Un candidat au permis. */
public class Candidat extends Personne {

    private String categoriePermis;   // A, B, C ou D
    private String dateInscription;
    private double montantTotal;      // prix de la formation en FCFA
    private String statut;            // EN_FORMATION, CODE_OBTENU ou PERMIS_OBTENU

    public String getCategoriePermis() { return categoriePermis; }
    public void setCategoriePermis(String categoriePermis) { this.categoriePermis = categoriePermis; }

    public String getDateInscription() { return dateInscription; }
    public void setDateInscription(String dateInscription) { this.dateInscription = dateInscription; }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    /** Texte affiché dans les listes déroulantes. */
    public String toString() {
        return getId() + " - " + getPrenom() + " " + getNom();
    }
}
