package autoecole.planning.dao;

import autoecole.planning.modele.Seance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Accès SQLite aux séances et aux créneaux planifiés. */
public class SeanceDao implements Depot<Seance> {

    @Override
    public List<Seance> lister() throws SQLException {
        List<Seance> liste = new ArrayList<>();
        String sql = "SELECT * FROM planning_seance ORDER BY debut DESC";
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public List<Seance> listerPlanifiees() throws SQLException {
        List<Seance> liste = new ArrayList<>();
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT * FROM planning_seance WHERE statut = 'PLANIFIEE' ORDER BY debut");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    @Override
    public void ajouter(Seance seance) throws SQLException {
        String sql = "INSERT INTO planning_seance(candidat_id, moniteur_id, vehicule_id, type, debut, "
                + "duree_minutes, statut, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, seance);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Seance seance) throws SQLException {
        String sql = "UPDATE planning_seance SET candidat_id = ?, moniteur_id = ?, vehicule_id = ?, "
                + "type = ?, debut = ?, duree_minutes = ?, statut = ?, notes = ? WHERE id = ?";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, seance);
            ps.setInt(9, seance.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM planning_seance WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void remplir(PreparedStatement ps, Seance seance) throws SQLException {
        ps.setInt(1, seance.getCandidatId());
        ps.setInt(2, seance.getMoniteurId());
        if (seance.getVehiculeId() == null) ps.setNull(3, java.sql.Types.INTEGER);
        else ps.setInt(3, seance.getVehiculeId());
        ps.setString(4, seance.getType().name());
        ps.setString(5, seance.getDebut().toString());
        ps.setInt(6, seance.getDureeMinutes());
        ps.setString(7, seance.getStatut().name());
        ps.setString(8, seance.getNotes());
    }

    private Seance lire(ResultSet rs) throws SQLException {
        Seance seance = new Seance();
        seance.setId(rs.getInt("id"));
        seance.setCandidatId(rs.getInt("candidat_id"));
        seance.setMoniteurId(rs.getInt("moniteur_id"));
        int vehiculeId = rs.getInt("vehicule_id");
        seance.setVehiculeId(rs.wasNull() ? null : vehiculeId);
        seance.setType(Seance.Type.valueOf(rs.getString("type")));
        seance.setDebut(LocalDateTime.parse(rs.getString("debut")));
        seance.setDureeMinutes(rs.getInt("duree_minutes"));
        seance.setStatut(Seance.Statut.valueOf(rs.getString("statut")));
        seance.setNotes(rs.getString("notes"));
        return seance;
    }
}
