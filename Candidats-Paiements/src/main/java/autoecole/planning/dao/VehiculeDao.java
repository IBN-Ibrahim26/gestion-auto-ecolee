package autoecole.planning.dao;

import autoecole.planning.modele.Vehicule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès SQLite aux véhicules. */
public class VehiculeDao implements Depot<Vehicule> {

    @Override
    public List<Vehicule> lister() throws SQLException {
        List<Vehicule> liste = new ArrayList<>();
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM planning_vehicule ORDER BY immatriculation");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public List<Vehicule> listerDisponibles() throws SQLException {
        List<Vehicule> liste = new ArrayList<>();
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT * FROM planning_vehicule WHERE etat = 'DISPONIBLE' ORDER BY immatriculation");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(lire(rs));
        }
        return liste;
    }

    public Vehicule trouver(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM planning_vehicule WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? lire(rs) : null;
            }
        }
    }

    @Override
    public void ajouter(Vehicule vehicule) throws SQLException {
        String sql = "INSERT INTO planning_vehicule(immatriculation, marque, modele, categorie_permis, "
                + "kilometrage, prochain_entretien, etat) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, vehicule);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Vehicule vehicule) throws SQLException {
        String sql = "UPDATE planning_vehicule SET immatriculation = ?, marque = ?, modele = ?, "
                + "categorie_permis = ?, kilometrage = ?, prochain_entretien = ?, etat = ? WHERE id = ?";
        try (Connection cn = PlanningDatabase.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, vehicule);
            ps.setInt(8, vehicule.getId());
            ps.executeUpdate();
        }
    }

    public void mettreAJourProchainEntretien(int id, java.time.LocalDate date) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE planning_vehicule SET prochain_entretien = ? WHERE id = ?")) {
            ps.setString(1, date == null ? null : date.toString());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection cn = PlanningDatabase.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM planning_vehicule WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void remplir(PreparedStatement ps, Vehicule vehicule) throws SQLException {
        ps.setString(1, vehicule.getImmatriculation());
        ps.setString(2, vehicule.getMarque());
        ps.setString(3, vehicule.getModele());
        ps.setString(4, vehicule.getCategoriePermis());
        ps.setInt(5, vehicule.getKilometrage());
        ps.setString(6, vehicule.getProchainEntretien() == null ? null : vehicule.getProchainEntretien().toString());
        ps.setString(7, vehicule.getEtat().name());
    }

    private Vehicule lire(ResultSet rs) throws SQLException {
        Vehicule vehicule = new Vehicule();
        vehicule.setId(rs.getInt("id"));
        vehicule.setImmatriculation(rs.getString("immatriculation"));
        vehicule.setMarque(rs.getString("marque"));
        vehicule.setModele(rs.getString("modele"));
        vehicule.setCategoriePermis(rs.getString("categorie_permis"));
        vehicule.setKilometrage(rs.getInt("kilometrage"));
        String prochainEntretien = rs.getString("prochain_entretien");
        vehicule.setProchainEntretien(prochainEntretien == null ? null : java.time.LocalDate.parse(prochainEntretien));
        vehicule.setEtat(Vehicule.Etat.valueOf(rs.getString("etat")));
        return vehicule;
    }
}
