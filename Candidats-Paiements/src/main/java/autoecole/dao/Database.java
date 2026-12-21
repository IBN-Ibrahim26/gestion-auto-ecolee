package autoecole.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Connexion à la base SQLite (un simple fichier autoecole.db) et création des tables. */
public class Database {

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:autoecole.db");
    }

    public static void creerTables() throws SQLException {
        Connection cn = getConnection();
        Statement st = cn.createStatement();

        st.execute("CREATE TABLE IF NOT EXISTS candidat ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT, prenom TEXT, telephone TEXT, adresse TEXT, "
                + "date_naissance TEXT, categorie_permis TEXT, "
                + "date_inscription TEXT, montant_total REAL, statut TEXT)");

        st.execute("CREATE TABLE IF NOT EXISTS paiement ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "candidat_id INTEGER, montant REAL, date_paiement TEXT, "
                + "mode TEXT, type TEXT)");

        st.execute("CREATE TABLE IF NOT EXISTS examen ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "candidat_id INTEGER, type TEXT, date_examen TEXT, resultat TEXT)");

        cn.close();
    }
}
