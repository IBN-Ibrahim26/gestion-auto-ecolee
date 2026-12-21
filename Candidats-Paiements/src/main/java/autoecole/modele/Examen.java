package autoecole.modele;

/** Un examen passé par un candidat. */
public class Examen {

    private int id;
    private int candidatId;
    private String type;          // CODE ou CONDUITE
    private String dateExamen;
    private String resultat;      // ADMIS ou AJOURNE

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCandidatId() { return candidatId; }
    public void setCandidatId(int candidatId) { this.candidatId = candidatId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDateExamen() { return dateExamen; }
    public void setDateExamen(String dateExamen) { this.dateExamen = dateExamen; }

    public String getResultat() { return resultat; }
    public void setResultat(String resultat) { this.resultat = resultat; }
}
