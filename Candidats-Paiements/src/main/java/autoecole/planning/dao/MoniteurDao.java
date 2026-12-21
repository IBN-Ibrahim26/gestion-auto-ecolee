package autoecole.planning.dao;

import autoecole.planning.modele.Moniteur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès SQLite aux moniteurs. */
public class MoniteurDao implements Depot<Moniteur> {

    @Override
    public List<Moniteur> lister() throws SQLException {
        List<Moniteur> liste = new ArrayList<>();
        String sql = "SELECT * FROM planning_moniteur ORDER BY nom, prenom";
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public List<Moniteur> listerActifs() throws SQLException {
        List<Moniteur> liste = new ArrayList<>();
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT * FROM planning_moniteur WHERE actif = 1 ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public Moniteur trouver(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM planning_moniteur WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? lire(rs) : null;
            }
        }
    }

    @Override
    public void ajouter(Moniteur moniteur) throws SQLException {
        String sql = "INSERT INTO planning_moniteur(nom, prenom, telephone, numero_permis, actif) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, moniteur);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Moniteur moniteur) throws SQLException {
        String sql = "UPDATE planning_moniteur SET nom = ?, prenom = ?, telephone = ?, "
                + "numero_permis = ?, actif = ? WHERE id = ?";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, moniteur);
            ps.setInt(6, moniteur.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM planning_moniteur WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void remplir(PreparedStatement ps, Moniteur moniteur) throws SQLException {
        ps.setString(1, moniteur.getNom());
        ps.setString(2, moniteur.getPrenom());
        ps.setString(3, moniteur.getTelephone());
        ps.setString(4, moniteur.getNumeroPermis());
        ps.setInt(5, moniteur.isActif() ? 1 : 0);
    }

    private Moniteur lire(ResultSet rs) throws SQLException {
        Moniteur moniteur = new Moniteur();
        moniteur.setId(rs.getInt("id"));
        moniteur.setNom(rs.getString("nom"));
        moniteur.setPrenom(rs.getString("prenom"));
        moniteur.setTelephone(rs.getString("telephone"));
        moniteur.setNumeroPermis(rs.getString("numero_permis"));
        moniteur.setActif(rs.getInt("actif") == 1);
        return moniteur;
    }
}
