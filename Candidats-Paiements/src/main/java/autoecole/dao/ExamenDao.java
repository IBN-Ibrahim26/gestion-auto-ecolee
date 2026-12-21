package autoecole.dao;

import autoecole.modele.Examen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lit et écrit les examens dans la base. */
public class ExamenDao {

    public void ajouter(Examen e) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO examen (candidat_id, type, date_examen, resultat) VALUES (?, ?, ?, ?)");
        ps.setInt(1, e.getCandidatId());
        ps.setString(2, e.getType());
        ps.setString(3, e.getDateExamen());
        ps.setString(4, e.getResultat());
        ps.executeUpdate();
        cn.close();
    }

    /** Tous les examens d'un candidat. */
    public List<Examen> listerParCandidat(int candidatId) throws SQLException {
        List<Examen> liste = new ArrayList<>();
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "SELECT * FROM examen WHERE candidat_id = ? ORDER BY id");
        ps.setInt(1, candidatId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Examen e = new Examen();
            e.setId(rs.getInt("id"));
            e.setCandidatId(rs.getInt("candidat_id"));
            e.setType(rs.getString("type"));
            e.setDateExamen(rs.getString("date_examen"));
            e.setResultat(rs.getString("resultat"));
            liste.add(e);
        }
        cn.close();
        return liste;
    }
}
