package autoecole.planning.modele;

import java.time.LocalDate;

/** Véhicule de l'auto-école et informations utiles à son entretien. */
public class Vehicule {

    public enum Etat { DISPONIBLE, EN_ENTRETIEN, HORS_SERVICE }

    private int id;
    private String immatriculation;
    private String marque;
    private String modele;
    private String categoriePermis;
    private int kilometrage;
    private LocalDate prochainEntretien;
    private Etat etat = Etat.DISPONIBLE;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getCategoriePermis() { return categoriePermis; }
    public void setCategoriePermis(String categoriePermis) { this.categoriePermis = categoriePermis; }
    public int getKilometrage() { return kilometrage; }
    public void setKilometrage(int kilometrage) { this.kilometrage = kilometrage; }
    public LocalDate getProchainEntretien() { return prochainEntretien; }
    public void setProchainEntretien(LocalDate prochainEntretien) { this.prochainEntretien = prochainEntretien; }
    public Etat getEtat() { return etat; }
    public void setEtat(Etat etat) { this.etat = etat; }

    @Override
    public String toString() {
        return immatriculation + " - " + marque + " " + modele;
    }
}
