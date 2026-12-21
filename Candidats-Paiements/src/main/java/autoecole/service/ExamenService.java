package autoecole.service;

import autoecole.dao.ExamenDao;
import autoecole.exceptions.AutoEcoleException;
import autoecole.modele.Candidat;
import autoecole.modele.Examen;

import java.time.LocalDate;
import java.util.List;

/** Règles métier des examens. */
public class ExamenService {

    private ExamenDao examenDao = new ExamenDao();
    private CandidatService candidatService = new CandidatService();

    public void enregistrer(Examen e) throws Exception {
        Candidat candidat = candidatService.trouver(e.getCandidatId());

        if (e.getDateExamen().isEmpty()) {
            e.setDateExamen(LocalDate.now().toString());
        }
        if (aReussi(candidat.getId(), e.getType())) {
            throw new AutoEcoleException("Ce candidat a déjà réussi cet examen.");
        }
        if (e.getType().equals("CONDUITE") && !aReussi(candidat.getId(), "CODE")) {
            throw new AutoEcoleException("Le candidat doit d'abord réussir l'examen de code.");
        }

        examenDao.ajouter(e);

        // Si le candidat est admis, son statut change
        if (e.getResultat().equals("ADMIS")) {
            if (e.getType().equals("CODE")) {
                candidatService.changerStatut(candidat, "CODE_OBTENU");
            } else {
                candidatService.changerStatut(candidat, "PERMIS_OBTENU");
            }
        }
    }

    public List<Examen> historique(int candidatId) throws Exception {
        return examenDao.listerParCandidat(candidatId);
    }

    /** Vrai si le candidat a déjà été ADMIS à ce type d'examen. */
    private boolean aReussi(int candidatId, String type) throws Exception {
        for (Examen e : examenDao.listerParCandidat(candidatId)) {
            if (e.getType().equals(type) && e.getResultat().equals("ADMIS")) {
                return true;
            }
        }
        return false;
    }
}
