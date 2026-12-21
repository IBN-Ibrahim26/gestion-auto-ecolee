package autoecole.planning.dao;

import autoecole.dao.Database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Tables du module planning, ajoutées à la même base SQLite que les autres modules. */
public final class PlanningDatabase {

    private PlanningDatabase() { }

    public static Connection getConnection() throws SQLException {
        Connection connection = Database.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void creerTables() throws SQLException {
        // La table candidat est gérée par le module de Pape et sert de référence aux séances.
        Database.creerTables();
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS planning_moniteur ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT NOT NULL, prenom TEXT NOT NULL, "
                    + "telephone TEXT, numero_permis TEXT NOT NULL UNIQUE, actif INTEGER NOT NULL DEFAULT 1)");
            statement.execute("CREATE TABLE IF NOT EXISTS planning_vehicule ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, immatriculation TEXT NOT NULL UNIQUE, "
                    + "marque TEXT NOT NULL, modele TEXT NOT NULL, categorie_permis TEXT NOT NULL, "
                    + "kilometrage INTEGER NOT NULL DEFAULT 0, prochain_entretien TEXT, etat TEXT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS planning_seance ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, candidat_id INTEGER NOT NULL, "
                    + "moniteur_id INTEGER NOT NULL, vehicule_id INTEGER, type TEXT NOT NULL, "
                    + "debut TEXT NOT NULL, duree_minutes INTEGER NOT NULL, statut TEXT NOT NULL, notes TEXT, "
                    + "FOREIGN KEY(candidat_id) REFERENCES candidat(id), "
                    + "FOREIGN KEY(moniteur_id) REFERENCES planning_moniteur(id), "
                    + "FOREIGN KEY(vehicule_id) REFERENCES planning_vehicule(id))");
            statement.execute("CREATE TABLE IF NOT EXISTS planning_entretien ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, vehicule_id INTEGER NOT NULL, "
                    + "date_entretien TEXT NOT NULL, description TEXT NOT NULL, montant REAL NOT NULL, "
                    + "prochain_entretien TEXT, "
                    + "FOREIGN KEY(vehicule_id) REFERENCES planning_vehicule(id))");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_planning_seance_debut "
                    + "ON planning_seance(debut, statut)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_planning_seance_ressources "
                    + "ON planning_seance(candidat_id, moniteur_id, vehicule_id)");
            statement.execute("CREATE TRIGGER IF NOT EXISTS planning_proteger_candidat_utilise "
                    + "BEFORE DELETE ON candidat WHEN EXISTS ("
                    + "SELECT 1 FROM planning_seance WHERE candidat_id = OLD.id) "
                    + "BEGIN SELECT RAISE(ABORT, 'Ce candidat a des séances planifiées.'); END");
        }
    }
}
