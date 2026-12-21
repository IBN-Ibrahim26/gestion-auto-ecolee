package autoecole.service;

import autoecole.dao.CandidatDao;
import autoecole.dao.ExamenDao;
import autoecole.dao.PaiementDao;
import autoecole.exceptions.AutoEcoleException;
import autoecole.modele.Candidat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Règles métier des candidats : inscrire, modifier, supprimer, rechercher. */
public class CandidatService {

    private CandidatDao candidatDao = new CandidatDao();
    private PaiementDao paiementDao = new PaiementDao();
    private ExamenDao examenDao = new ExamenDao();

    public void inscrire(Candidat c) throws Exception {
        verifier(c);
        c.setDateInscription(LocalDate.now().toString());   // date d'aujourd'hui
        c.setStatut("EN_FORMATION");
        candidatDao.ajouter(c);
    }

    public void modifier(Candidat c) throws Exception {
        verifier(c);
        Candidat ancien = trouver(c.getId());
        c.setDateInscription(ancien.getDateInscription());   // on garde ces 2 valeurs
        c.setStatut(ancien.getStatut());
        candidatDao.modifier(c);
    }

    public void supprimer(int id) throws Exception {
        trouver(id);   // vérifie que le candidat existe
        if (!paiementDao.listerParCandidat(id).isEmpty()) {
            throw new AutoEcoleException("Impossible de supprimer : ce candidat a déjà des paiements.");
        }
        if (!examenDao.listerParCandidat(id).isEmpty()) {
            throw new AutoEcoleException("Impossible de supprimer : ce candidat a déjà des examens.");
        }
        candidatDao.supprimer(id);
    }

    public Candidat trouver(int id) throws Exception {
        Candidat c = candidatDao.trouver(id);
        if (c == null) {
            throw new AutoEcoleException("Candidat introuvable.");
        }
        return c;
    }

    public List<Candidat> lister() throws Exception {
        return candidatDao.lister();
    }

    /** Candidats dont le nom ou le prénom contient le texte. */
    public List<Candidat> rechercher(String texte) throws Exception {
        List<Candidat> resultat = new ArrayList<>();
        texte = texte.toLowerCase();
        for (Candidat c : candidatDao.lister()) {
            if (c.getNom().toLowerCase().contains(texte) || c.getPrenom().toLowerCase().contains(texte)) {
                resultat.add(c);
            }
        }
        return resultat;
    }

    public void changerStatut(Candidat c, String nouveauStatut) throws Exception {
        c.setStatut(nouveauStatut);
        candidatDao.modifier(c);
    }

    private void verifier(Candidat c) throws AutoEcoleException {
        if (c.getNom().isEmpty() || c.getPrenom().isEmpty()) {
            throw new AutoEcoleException("Le nom et le prénom sont obligatoires.");
        }
        if (c.getMontantTotal() <= 0) {
            throw new AutoEcoleException("Le montant total doit être supérieur à 0.");
        }
    }
}
