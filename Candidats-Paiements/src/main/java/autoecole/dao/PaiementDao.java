package autoecole.dao;

import autoecole.modele.Paiement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lit et écrit les paiements dans la base. */
public class PaiementDao {

    public void ajouter(Paiement p) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO paiement (candidat_id, montant, date_paiement, mode, type) "
                + "VALUES (?, ?, ?, ?, ?)");
        ps.setInt(1, p.getCandidatId());
        ps.setDouble(2, p.getMontant());
        ps.setString(3, p.getDatePaiement());
        ps.setString(4, p.getMode());
        ps.setString(5, p.getType());
        ps.executeUpdate();
        cn.close();
    }

    /** Tous les versements d'un candidat. */
    public List<Paiement> listerParCandidat(int candidatId) throws SQLException {
        List<Paiement> liste = new ArrayList<>();
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "SELECT * FROM paiement WHERE candidat_id = ? ORDER BY id");
        ps.setInt(1, candidatId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Paiement p = new Paiement();
            p.setId(rs.getInt("id"));
            p.setCandidatId(rs.getInt("candidat_id"));
            p.setMontant(rs.getDouble("montant"));
            p.setDatePaiement(rs.getString("date_paiement"));
            p.setMode(rs.getString("mode"));
            p.setType(rs.getString("type"));
            liste.add(p);
        }
        cn.close();
        return liste;
    }
}
