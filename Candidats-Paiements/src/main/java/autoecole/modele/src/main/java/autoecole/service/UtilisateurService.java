package autoecole.service;

import autoecole.dao.UtilisateurDao;
import autoecole.exceptions.UtilisateurException;
import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class UtilisateurService {

    private static final int LONGUEUR_MIN_MDP = 6;
    private final UtilisateurDao utilisateurDao;

    public UtilisateurService() {
        this(new UtilisateurDao());
    }

    public UtilisateurService(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public List<Utilisateur> listerTous() throws SQLException {
        return utilisateurDao.listerTous();
    }

    public Utilisateur creer(String nom, String prenom, String login, String motDePasse, RoleUtilisateur role)
            throws UtilisateurException, SQLException {
        validerChamps(nom, prenom, login, role);
        validerMotDePasse(motDePasse);
        if (utilisateurDao.trouverParLogin(login.trim()) != null) {
            throw new UtilisateurException("Ce login est déjà utilisé.");
        }
        String sel = AuthService.genererSel();
        Utilisateur u = new Utilisateur();
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setLogin(login.trim());
        u.setMotDePasseHash(AuthService.hasherMotDePasse(motDePasse, sel));
        u.setSel(sel);
        u.setRole(role);
        u.setActif(true);
        u.setDateCreation(LocalDateTime.now().toString());
        utilisateurDao.inserer(u);
        return u;
    }

    public void modifier(int id, String nom, String prenom, String login, String nouveauMotDePasse,
                         RoleUtilisateur role, boolean actif)
            throws UtilisateurException, SQLException {
        Utilisateur existant = utilisateurDao.trouverParId(id);
        if (existant == null) {
            throw new UtilisateurException("Utilisateur introuvable.");
        }
        validerChamps(nom, prenom, login, role);
        Utilisateur memeLogin = utilisateurDao.trouverParLogin(login.trim());
        if (memeLogin != null && memeLogin.getId() != id) {
            throw new UtilisateurException("Ce login est déjà utilisé.");
        }
        if (estDernierAdminActif(existant) && (role != RoleUtilisateur.ADMIN || !actif)) {
            throw new UtilisateurException("Impossible de désactiver ou rétrograder le dernier administrateur actif.");
        }
        existant.setNom(nom.trim());
        existant.setPrenom(prenom.trim());
        existant.setLogin(login.trim());
        existant.setRole(role);
        existant.setActif(actif);
        if (nouveauMotDePasse != null && !nouveauMotDePasse.isEmpty()) {
            validerMotDePasse(nouveauMotDePasse);
            String sel = AuthService.genererSel();
            existant.setSel(sel);
            existant.setMotDePasseHash(AuthService.hasherMotDePasse(nouveauMotDePasse, sel));
        }
        utilisateurDao.modifier(existant);
    }

    public void supprimer(int id) throws UtilisateurException, SQLException {
        Utilisateur existant = utilisateurDao.trouverParId(id);
        if (existant == null) {
            throw new UtilisateurException("Utilisateur introuvable.");
        }
        if (estDernierAdminActif(existant)) {
            throw new UtilisateurException("Impossible de supprimer le dernier administrateur actif.");
        }
        utilisateurDao.supprimer(id);
    }

    private boolean estDernierAdminActif(Utilisateur u) throws SQLException {
        return u.getRole() == RoleUtilisateur.ADMIN && u.isActif() && utilisateurDao.compterAdminsActifs() <= 1;
    }

    private void validerChamps(String nom, String prenom, String login, RoleUtilisateur role)
            throws UtilisateurException {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new UtilisateurException("Nom et prénom obligatoires.");
        }
        if (login == null || login.isBlank()) {
            throw new UtilisateurException("Login obligatoire.");
        }
        if (role == null) {
            throw new UtilisateurException("Rôle obligatoire.");
        }
    }

    private void validerMotDePasse(String motDePasse) throws UtilisateurException {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MDP) {
            throw new UtilisateurException("Le mot de passe doit contenir au moins " + LONGUEUR_MIN_MDP + " caractères.");
        }
    }
}
