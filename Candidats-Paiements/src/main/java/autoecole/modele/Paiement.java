package autoecole.modele;

/** Un versement fait par un candidat. */
public class Paiement {

    private int id;
    private int candidatId;       // le candidat qui a payé
    private double montant;
    private String datePaiement;
    private String mode;          // Espèces, Wave, Orange Money...
    private String type;          // INSCRIPTION ou TRANCHE

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCandidatId() { return candidatId; }
    public void setCandidatId(int candidatId) { this.candidatId = candidatId; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public String getDatePaiement() { return datePaiement; }
    public void setDatePaiement(String datePaiement) { this.datePaiement = datePaiement; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
