package autoecole.planning.modele;

import java.time.LocalDateTime;

/** Séance de code ou de conduite planifiée pour un candidat. */
public class Seance {

    public enum Type { CODE, CONDUITE }
    public enum Statut { PLANIFIEE, TERMINEE, ANNULEE }

    private int id;
    private int candidatId;
    private int moniteurId;
    private Integer vehiculeId;
    private Type type;
    private LocalDateTime debut;
    private int dureeMinutes;
    private Statut statut = Statut.PLANIFIEE;
    private String notes;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCandidatId() { return candidatId; }
    public void setCandidatId(int candidatId) { this.candidatId = candidatId; }
    public int getMoniteurId() { return moniteurId; }
    public void setMoniteurId(int moniteurId) { this.moniteurId = moniteurId; }
    public Integer getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Integer vehiculeId) { this.vehiculeId = vehiculeId; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public LocalDateTime getDebut() { return debut; }
    public void setDebut(LocalDateTime debut) { this.debut = debut; }
    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getFin() {
        return debut.plusMinutes(dureeMinutes);
    }
}
