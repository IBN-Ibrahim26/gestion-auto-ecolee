package autoecole.planning.service;

import autoecole.exceptions.AutoEcoleException;
import autoecole.modele.Candidat;
import autoecole.planning.dao.MoniteurDao;
import autoecole.planning.dao.SeanceDao;
import autoecole.planning.dao.VehiculeDao;
import autoecole.planning.modele.Moniteur;
import autoecole.planning.modele.Seance;
import autoecole.planning.modele.Vehicule;
import autoecole.service.CandidatService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Planification des séances et prévention des conflits de ressources. */
public class SeanceService {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final SeanceDao seanceDao = new SeanceDao();
    private final MoniteurDao moniteurDao = new MoniteurDao();
    private final VehiculeDao vehiculeDao = new VehiculeDao();
    private final CandidatService candidatService = new CandidatService();

    public List<Seance> lister() throws Exception { return seanceDao.lister(); }

    public void enregistrer(Seance seance) throws Exception {
        verifier(seance);
        if (seance.getStatut() == Seance.Statut.PLANIFIEE) verifierConflits(seance);
        if (seance.getId() > 0) seanceDao.modifier(seance);
        else seanceDao.ajouter(seance);
    }

    public void supprimer(int id) throws Exception {
        seanceDao.supprimer(id);
    }

    private void verifier(Seance seance) throws Exception {
        Candidat candidat = candidatService.trouver(seance.getCandidatId());
        Moniteur moniteur = moniteurDao.trouver(seance.getMoniteurId());
        if (moniteur == null) {
            throw new AutoEcoleException("Le moniteur sélectionné n'existe plus.");
        }
        if (seance.getType() == null || seance.getDebut() == null || seance.getStatut() == null) {
            throw new AutoEcoleException("Le type, la date et le statut de la séance sont obligatoires.");
        }
        if (seance.getDureeMinutes() < 15 || seance.getDureeMinutes() > 180) {
            throw new AutoEcoleException("La durée doit être comprise entre 15 et 180 minutes.");
        }
        if (seance.getStatut() == Seance.Statut.PLANIFIEE && !seance.getDebut().isAfter(LocalDateTime.now())) {
            throw new AutoEcoleException("Une séance planifiée doit commencer dans le futur.");
        }
        if (seance.getStatut() == Seance.Statut.TERMINEE && seance.getFin().isAfter(LocalDateTime.now())) {
            throw new AutoEcoleException("Une séance ne peut être terminée qu'après son heure de fin.");
        }
        if (seance.getType() == Seance.Type.CODE) {
            seance.setVehiculeId(null);
        } else {
            if (seance.getVehiculeId() == null) throw new AutoEcoleException("Choisissez un véhicule pour la conduite.");
            Vehicule vehicule = vehiculeDao.trouver(seance.getVehiculeId());
            if (vehicule == null) {
                throw new AutoEcoleException("Le véhicule sélectionné n'existe plus.");
            }
            if (seance.getStatut() == Seance.Statut.PLANIFIEE) {
                if (!moniteur.isActif()) throw new AutoEcoleException("Choisissez un moniteur actif.");
                if (vehicule.getEtat() != Vehicule.Etat.DISPONIBLE) {
                    throw new AutoEcoleException("Choisissez un véhicule disponible.");
                }
                if (!vehicule.getCategoriePermis().equalsIgnoreCase(candidat.getCategoriePermis())) {
                    throw new AutoEcoleException("La catégorie du véhicule ne correspond pas au permis du candidat.");
                }
                if (vehicule.getProchainEntretien() != null
                        && !vehicule.getProchainEntretien().isAfter(seance.getDebut().toLocalDate())) {
                    throw new AutoEcoleException("Ce véhicule doit être entretenu avant la date de la séance.");
                }
            }
        }
        if (seance.getStatut() == Seance.Statut.PLANIFIEE && !moniteur.isActif()) {
            throw new AutoEcoleException("Choisissez un moniteur actif.");
        }
    }

    private void verifierConflits(Seance nouvelle) throws Exception {
        LocalDateTime debut = nouvelle.getDebut();
        LocalDateTime fin = nouvelle.getFin();
        for (Seance existante : seanceDao.listerPlanifiees()) {
            if (existante.getId() == nouvelle.getId()) continue;
            boolean chevauche = debut.isBefore(existante.getFin()) && existante.getDebut().isBefore(fin);
            if (!chevauche) continue;
            String horaire = existante.getDebut().format(FORMAT_DATE);
            if (existante.getCandidatId() == nouvelle.getCandidatId()) {
                throw new AutoEcoleException("Ce candidat a déjà une séance le " + horaire + ".");
            }
            if (existante.getMoniteurId() == nouvelle.getMoniteurId()) {
                throw new AutoEcoleException("Ce moniteur a déjà une séance le " + horaire + ".");
            }
            if (nouvelle.getVehiculeId() != null
                    && nouvelle.getVehiculeId().equals(existante.getVehiculeId())) {
                throw new AutoEcoleException("Ce véhicule est déjà réservé le " + horaire + ".");
            }
        }
    }
}
