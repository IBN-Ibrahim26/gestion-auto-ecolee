package autoecole.service;

import autoecole.dao.UtilisateurDao;
import autoecole.exceptions.AuthentificationException;
import autoecole.modele.Utilisateur;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Base64;

public class AuthService {

    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int LONGUEUR_CLE_BITS = 256;
    private static final int TAILLE_SEL_OCTETS = 16;

    private final UtilisateurDao utilisateurDao;

    public AuthService() {
        this(new UtilisateurDao());
    }

    public AuthService(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public static String genererSel() {
        byte[] sel = new byte[TAILLE_SEL_OCTETS];
        new SecureRandom().nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel);
    }

    public static String hasherMotDePasse(String motDePasse, String selBase64) {
        try {
            byte[] sel = Base64.getDecoder().decode(selBase64);
            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, LONGUEUR_CLE_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHME);
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Erreur de hachage PBKDF2", e);
        }
    }

    public static boolean verifierMotDePasse(String motDePasse, String selBase64, String hashAttendu) {
        String hashCalcule = hasherMotDePasse(motDePasse, selBase64);
        byte[] a = hashCalcule.getBytes();
        byte[] b = hashAttendu.getBytes();
        if (a.length != b.length) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }

    public Utilisateur connecter(String login, String motDePasse)
            throws AuthentificationException, SQLException {
        return authentifier(login, motDePasse);
    }

    public Utilisateur authentifier(String login, String motDePasse)
            throws AuthentificationException, SQLException {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new AuthentificationException("Login et mot de passe obligatoires.");
        }
        Utilisateur u = utilisateurDao.trouverParLogin(login.trim());
        if (u == null) {
            throw new AuthentificationException("Identifiants incorrects.");
        }
        if (!u.isActif()) {
            throw new AuthentificationException("Ce compte est désactivé.");
        }
        if (!verifierMotDePasse(motDePasse, u.getSel(), u.getMotDePasseHash())) {
            throw new AuthentificationException("Identifiants incorrects.");
        }
        String maintenant = LocalDateTime.now().toString();
        utilisateurDao.mettreAJourDerniereConnexion(u.getId(), maintenant);
        u.setDerniereConnexion(maintenant);
        return u;
    }
}
