package autoecole.planning.service;

import autoecole.exceptions.AutoEcoleException;
import autoecole.planning.dao.MoniteurDao;
import autoecole.planning.modele.Moniteur;

import java.util.List;

/** Règles métier pour le suivi des moniteurs. */
public class MoniteurService {

    private final MoniteurDao dao = new MoniteurDao();

    public List<Moniteur> lister() throws Exception { return dao.lister(); }
    public List<Moniteur> listerActifs() throws Exception { return dao.listerActifs(); }

    public void ajouter(Moniteur moniteur) throws Exception {
        verifier(moniteur);
        dao.ajouter(moniteur);
    }

    public void modifier(Moniteur moniteur) throws Exception {
        if (moniteur.getId() <= 0 || dao.trouver(moniteur.getId()) == null) {
            throw new AutoEcoleException("Moniteur introuvable.");
        }
        verifier(moniteur);
        dao.modifier(moniteur);
    }

    public void supprimer(int id) throws Exception {
        if (dao.trouver(id) == null) throw new AutoEcoleException("Moniteur introuvable.");
        dao.supprimer(id);
    }

    private void verifier(Moniteur moniteur) throws AutoEcoleException {
        if (vide(moniteur.getNom()) || vide(moniteur.getPrenom())) {
            throw new AutoEcoleException("Le nom et le prénom du moniteur sont obligatoires.");
        }
        if (vide(moniteur.getNumeroPermis())) {
            throw new AutoEcoleException("Le numéro de permis du moniteur est obligatoire.");
        }
    }

    private boolean vide(String valeur) { return valeur == null || valeur.trim().isEmpty(); }
}
