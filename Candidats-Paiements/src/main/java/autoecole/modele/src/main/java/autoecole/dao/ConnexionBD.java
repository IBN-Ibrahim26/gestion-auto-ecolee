package autoecole.dao;

import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;
import autoecole.planning.dao.PlanningDatabase;
import autoecole.service.AuthService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/** Singleton de connexion SQLite (autoecole.db) et d'initialisation complète du schéma. */
public final class ConnexionBD {

    private static final String URL_SQLITE = "jdbc:sqlite:autoecole.db";
    private static final ConnexionBD INSTANCE = new ConnexionBD();

    private ConnexionBD() { }

    public static ConnexionBD getInstance() {
        return INSTANCE;
    }

    public static Connection getConnection() throws SQLException {
        Connection cn = DriverManager.getConnection(URL_SQLITE);
        try (Statement st = cn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return cn;
    }

    public static synchronized void initialiserBase() throws SQLException {
        Database.creerTables();
        PlanningDatabase.creerTables();
        creerTableUtilisateur();
        seedAdminParDefaut();
    }

    private static void creerTableUtilisateur() throws SQLException {
        try (Connection cn = getConnection(); Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS utilisateur ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nom TEXT NOT NULL, "
                    + "prenom TEXT NOT NULL, "
                    + "login TEXT NOT NULL UNIQUE, "
                    + "mot_de_passe_hash TEXT NOT NULL, "
                    + "sel TEXT NOT NULL, "
                    + "role TEXT NOT NULL, "
                    + "actif INTEGER NOT NULL DEFAULT 1, "
                    + "date_creation TEXT NOT NULL, "
                    + "derniere_connexion TEXT)");
        }
    }

    private static void seedAdminParDefaut() throws SQLException {
        UtilisateurDao dao = new UtilisateurDao();
        if (dao.compterTous() == 0) {
            String sel = AuthService.genererSel();
            String hash = AuthService.hasherMotDePasse("admin123", sel);
            Utilisateur admin = new Utilisateur();
            admin.setNom("Admin");
            admin.setPrenom("Systeme");
            admin.setLogin("admin");
            admin.setMotDePasseHash(hash);
            admin.setSel(sel);
            admin.setRole(RoleUtilisateur.ADMIN);
            admin.setActif(true);
            admin.setDateCreation(LocalDateTime.now().toString());
            dao.inserer(admin);
        }
    }
}
