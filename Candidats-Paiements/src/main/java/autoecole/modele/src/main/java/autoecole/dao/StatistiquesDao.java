package autoecole.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Requêtes d'agrégation SQLite pour le tableau de bord. */
public class StatistiquesDao {

    public int totalCandidats() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(*), 0) FROM candidat");
    }

    public int totalMoniteurs() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(*), 0) FROM planning_moniteur");
    }

    public int moniteursActifs() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN actif = 1 THEN 1 END), 0) FROM planning_moniteur");
    }

    public int totalVehicules() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(*), 0) FROM planning_vehicule");
    }

    public int vehiculesDisponibles() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN etat = 'DISPONIBLE' THEN 1 END), 0) FROM planning_vehicule");
    }

    public int vehiculesIndisponibles() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN etat <> 'DISPONIBLE' THEN 1 END), 0) FROM planning_vehicule");
    }

    public int seancesPlanifiees() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN statut = 'PLANIFIEE' THEN 1 END), 0) FROM planning_seance");
    }

    public int seancesTerminees() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN statut = 'TERMINEE' THEN 1 END), 0) FROM planning_seance");
    }

    public int seancesAnnulees() throws SQLException {
        return lireInt("SELECT COALESCE(COUNT(CASE WHEN statut = 'ANNULEE' THEN 1 END), 0) FROM planning_seance");
    }

    public double tauxReussiteGlobal() throws SQLException {
        String sql = "SELECT CASE WHEN COUNT(*) = 0 THEN 0.0 "
                + "ELSE (COUNT(CASE WHEN resultat = 'ADMIS' THEN 1 END) * 100.0 / COUNT(*)) END "
                + "FROM examen";
        return lireDouble(sql);
    }

    public double tauxReussiteCode() throws SQLException {
        return tauxReussiteParType("CODE");
    }

    public double tauxReussiteConduite() throws SQLException {
        return tauxReussiteParType("CONDUITE");
    }

    private double tauxReussiteParType(String type) throws SQLException {
        String sql = "SELECT CASE WHEN COUNT(*) = 0 THEN 0.0 "
                + "ELSE (COUNT(CASE WHEN resultat = 'ADMIS' THEN 1 END) * 100.0 / COUNT(*)) END "
                + "FROM examen WHERE type = ?";
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public double montantTotalEncaisse() throws SQLException {
        return lireDouble("SELECT COALESCE(SUM(COALESCE(montant, 0)), 0.0) FROM paiement");
    }

    public double montantTotalDu() throws SQLException {
        return lireDouble("SELECT COALESCE(SUM(COALESCE(montant_total, 0)), 0.0) FROM candidat");
    }

    public double montantRestantAPayer() throws SQLException {
        double restant = montantTotalDu() - montantTotalEncaisse();
        return Math.max(0.0, restant);
    }

    private int lireInt(String sql) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double lireDouble(String sql) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}
