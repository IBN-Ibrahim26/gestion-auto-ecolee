package autoecole.planning.modele;

import java.time.LocalDate;

/** Intervention d'entretien enregistrée dans l'historique d'un véhicule. */
public class Entretien {

    private int id;
    private int vehiculeId;
    private LocalDate dateEntretien;
    private String description;
    private double montant;
    private LocalDate prochainEntretien;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(int vehiculeId) { this.vehiculeId = vehiculeId; }
    public LocalDate getDateEntretien() { return dateEntretien; }
    public void setDateEntretien(LocalDate dateEntretien) { this.dateEntretien = dateEntretien; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public LocalDate getProchainEntretien() { return prochainEntretien; }
    public void setProchainEntretien(LocalDate prochainEntretien) { this.prochainEntretien = prochainEntretien; }
}
