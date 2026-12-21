package autoecole.planning.service;

import autoecole.exceptions.AutoEcoleException;
import autoecole.planning.dao.EntretienDao;
import autoecole.planning.dao.VehiculeDao;
import autoecole.planning.modele.Entretien;
import autoecole.planning.modele.Vehicule;

import java.time.LocalDate;
import java.util.List;

/** Règles métier du parc automobile et de l'historique d'entretien. */
public class VehiculeService {

    private final VehiculeDao vehiculeDao = new VehiculeDao();
    private final EntretienDao entretienDao = new EntretienDao();

    public List<Vehicule> lister() throws Exception { return vehiculeDao.lister(); }
    public List<Vehicule> listerDisponibles() throws Exception { return vehiculeDao.listerDisponibles(); }
    public Vehicule trouver(int id) throws Exception { return vehiculeDao.trouver(id); }
    public List<Entretien> listerEntretiens() throws Exception { return entretienDao.lister(); }

    public void ajouter(Vehicule vehicule) throws Exception {
        verifier(vehicule);
        vehiculeDao.ajouter(vehicule);
    }

    public void modifier(Vehicule vehicule) throws Exception {
        if (vehicule.getId() <= 0 || vehiculeDao.trouver(vehicule.getId()) == null) {
            throw new AutoEcoleException("Véhicule introuvable.");
        }
        verifier(vehicule);
        vehiculeDao.modifier(vehicule);
    }

    public void supprimer(int id) throws Exception {
        if (vehiculeDao.trouver(id) == null) throw new AutoEcoleException("Véhicule introuvable.");
        vehiculeDao.supprimer(id);
    }

    public void enregistrerEntretien(Entretien entretien) throws Exception {
        if (vehiculeDao.trouver(entretien.getVehiculeId()) == null) {
            throw new AutoEcoleException("Sélectionnez un véhicule existant.");
        }
        if (entretien.getDateEntretien() == null || entretien.getDateEntretien().isAfter(LocalDate.now())) {
            throw new AutoEcoleException("La date de l'entretien doit être aujourd'hui ou dans le passé.");
        }
        if (entretien.getDescription() == null || entretien.getDescription().trim().isEmpty()) {
            throw new AutoEcoleException("La description de l'entretien est obligatoire.");
        }
        if (entretien.getMontant() < 0) throw new AutoEcoleException("Le montant ne peut pas être négatif.");
        if (entretien.getProchainEntretien() != null
                && !entretien.getProchainEntretien().isAfter(entretien.getDateEntretien())) {
            throw new AutoEcoleException("Le prochain entretien doit être après la date de l'intervention.");
        }
        entretienDao.ajouter(entretien);
    }

    private void verifier(Vehicule vehicule) throws AutoEcoleException {
        if (vide(vehicule.getImmatriculation()) || vide(vehicule.getMarque()) || vide(vehicule.getModele())) {
            throw new AutoEcoleException("L'immatriculation, la marque et le modèle sont obligatoires.");
        }
        if (vehicule.getCategoriePermis() == null || vehicule.getCategoriePermis().isBlank()) {
            throw new AutoEcoleException("La catégorie de permis du véhicule est obligatoire.");
        }
        if (vehicule.getKilometrage() < 0) throw new AutoEcoleException("Le kilométrage ne peut pas être négatif.");
    }

    private boolean vide(String valeur) { return valeur == null || valeur.trim().isEmpty(); }
}
