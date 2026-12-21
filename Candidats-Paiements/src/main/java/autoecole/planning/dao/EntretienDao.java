package autoecole.planning.dao;

import autoecole.planning.modele.Entretien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès SQLite à l'historique des entretiens des véhicules. */
public class EntretienDao implements Depot<Entretien> {

    @Override
    public List<Entretien> lister() throws SQLException {
        List<Entretien> liste = new ArrayList<>();
        String sql = "SELECT * FROM planning_entretien ORDER BY date_entretien DESC, id DESC";
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public List<Entretien> listerParVehicule(int vehiculeId) throws SQLException {
        List<Entretien> liste = new ArrayList<>();
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT * FROM planning_entretien WHERE vehicule_id = ? ORDER BY date_entretien DESC")) {
            ps.setInt(1, vehiculeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(lire(rs));
            }
        }
        return liste;
    }

    @Override
    public void ajouter(Entretien entretien) throws SQLException {
        String sql = "INSERT INTO planning_entretien(vehicule_id, date_entretien, description, montant, "
                + "prochain_entretien) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = PlanningDatabase.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    remplir(ps, entretien);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE planning_vehicule SET prochain_entretien = ? WHERE id = ?")) {
                    ps.setString(1, entretien.getProchainEntretien() == null
                            ? null : entretien.getProchainEntretien().toString());
                    ps.setInt(2, entretien.getVehiculeId());
                    if (ps.executeUpdate() != 1) throw new SQLException("Le véhicule choisi n'existe plus.");
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void modifier(Entretien entretien) throws SQLException {
        String sql = "UPDATE planning_entretien SET vehicule_id = ?, date_entretien = ?, description = ?, "
                + "montant = ?, prochain_entretien = ? WHERE id = ?";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, entretien);
            ps.setInt(6, entretien.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM planning_entretien WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void remplir(PreparedStatement ps, Entretien entretien) throws SQLException {
        ps.setInt(1, entretien.getVehiculeId());
        ps.setString(2, entretien.getDateEntretien().toString());
        ps.setString(3, entretien.getDescription());
        ps.setDouble(4, entretien.getMontant());
        ps.setString(5, entretien.getProchainEntretien() == null
                ? null : entretien.getProchainEntretien().toString());
    }

    private Entretien lire(ResultSet rs) throws SQLException {
        Entretien entretien = new Entretien();
        entretien.setId(rs.getInt("id"));
        entretien.setVehiculeId(rs.getInt("vehicule_id"));
        entretien.setDateEntretien(java.time.LocalDate.parse(rs.getString("date_entretien")));
        entretien.setDescription(rs.getString("description"));
        entretien.setMontant(rs.getDouble("montant"));
        String prochain = rs.getString("prochain_entretien");
        entretien.setProchainEntretien(prochain == null ? null : java.time.LocalDate.parse(prochain));
        return entretien;
    }
}
