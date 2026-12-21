package autoecole.dao;

import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDao {

    public int inserer(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateur(nom, prenom, login, mot_de_passe_hash, sel, role, actif, date_creation, derniere_connexion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getLogin());
            ps.setString(4, u.getMotDePasseHash());
            ps.setString(5, u.getSel());
            ps.setString(6, u.getRole().name());
            ps.setInt(7, u.isActif() ? 1 : 0);
            ps.setString(8, u.getDateCreation());
            ps.setString(9, u.getDerniereConnexion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
            return u.getId();
        }
    }

    public void modifier(Utilisateur u) throws SQLException {
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, login = ?, mot_de_passe_hash = ?, "
                + "sel = ?, role = ?, actif = ?, derniere_connexion = ? WHERE id = ?";
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getLogin());
            ps.setString(4, u.getMotDePasseHash());
            ps.setString(5, u.getSel());
            ps.setString(6, u.getRole().name());
            ps.setInt(7, u.isActif() ? 1 : 0);
            ps.setString(8, u.getDerniereConnexion());
            ps.setInt(9, u.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM utilisateur WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void mettreAJourDerniereConnexion(int id, String dateIso) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE utilisateur SET derniere_connexion = ? WHERE id = ?")) {
            ps.setString(1, dateIso);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Utilisateur trouverParLogin(String login) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM utilisateur WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public Utilisateur trouverParId(int id) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM utilisateur WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public List<Utilisateur> listerTous() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM utilisateur ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapper(rs));
            }
        }
        return liste;
    }

    public int compterTous() throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM utilisateur")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int compterAdminsActifs() throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE role = ? AND actif = 1";
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, RoleUtilisateur.ADMIN.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("login"),
                rs.getString("mot_de_passe_hash"),
                rs.getString("sel"),
                RoleUtilisateur.valueOf(rs.getString("role")),
                rs.getInt("actif") == 1,
                rs.getString("date_creation"),
                rs.getString("derniere_connexion")
        );
    }
}
