package autoecole.service;

import autoecole.dao.PaiementDao;
import autoecole.exceptions.AutoEcoleException;
import autoecole.modele.Candidat;
import autoecole.modele.Paiement;

import java.time.LocalDate;
import java.util.List;

/** Règles métier des paiements. */
public class PaiementService {

    private PaiementDao paiementDao = new PaiementDao();
    private CandidatService candidatService = new CandidatService();

    /** Somme de tous les versements du candidat. */
    public double totalVerse(int candidatId) throws Exception {
        double total = 0;
        for (Paiement p : paiementDao.listerParCandidat(candidatId)) {
            total = total + p.getMontant();
        }
        return total;
    }

    /** Reste à payer = montant total - ce qui est déjà versé. */
    public double resteAPayer(int candidatId) throws Exception {
        Candidat c = candidatService.trouver(candidatId);
        return c.getMontantTotal() - totalVerse(candidatId);
    }

    public void enregistrerVersement(Paiement p) throws Exception {
        if (p.getMontant() <= 0) {
            throw new AutoEcoleException("Le montant doit être supérieur à 0.");
        }
        double reste = resteAPayer(p.getCandidatId());
        if (p.getMontant() > reste) {
            throw new AutoEcoleException("Le versement dépasse le reste à payer (" + (long) reste + " FCFA).");
        }
        p.setDatePaiement(LocalDate.now().toString());
        paiementDao.ajouter(p);
    }

    public List<Paiement> historique(int candidatId) throws Exception {
        return paiementDao.listerParCandidat(candidatId);
    }
}
