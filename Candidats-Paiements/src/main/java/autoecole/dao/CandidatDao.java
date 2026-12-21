package autoecole.dao;

import autoecole.modele.Candidat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lit et écrit les candidats dans la base. */
public class CandidatDao {

    public void ajouter(Candidat c) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO candidat (nom, prenom, telephone, adresse, date_naissance, "
                + "categorie_permis, date_inscription, montant_total, statut) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        remplir(ps, c);
        ps.executeUpdate();
        cn.close();
    }

    public void modifier(Candidat c) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(
                "UPDATE candidat SET nom = ?, prenom = ?, telephone = ?, adresse = ?, "
                + "date_naissance = ?, categorie_permis = ?, date_inscription = ?, "
                + "montant_total = ?, statut = ? WHERE id = ?");
        remplir(ps, c);
        ps.setInt(10, c.getId());
        ps.executeUpdate();
        cn.close();
    }

    public void supprimer(int id) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement("DELETE FROM candidat WHERE id = ?");
        ps.setInt(1, id);
        ps.executeUpdate();
        cn.close();
    }

    /** Retourne le candidat, ou null s'il n'existe pas. */
    public Candidat trouver(int id) throws SQLException {
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement("SELECT * FROM candidat WHERE id = ?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        Candidat c = null;
        if (rs.next()) {
            c = lire(rs);
        }
        cn.close();
        return c;
    }

    public List<Candidat> lister() throws SQLException {
        List<Candidat> liste = new ArrayList<>();
        Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement("SELECT * FROM candidat ORDER BY nom, prenom");
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            liste.add(lire(rs));
        }
        cn.close();
        return liste;
    }

    /** Met les valeurs du candidat dans les 9 premiers "?" de la requête. */
    private void remplir(PreparedStatement ps, Candidat c) throws SQLException {
        ps.setString(1, c.getNom());
        ps.setString(2, c.getPrenom());
        ps.setString(3, c.getTelephone());
        ps.setString(4, c.getAdresse());
        ps.setString(5, c.getDateNaissance());
        ps.setString(6, c.getCategoriePermis());
        ps.setString(7, c.getDateInscription());
        ps.setDouble(8, c.getMontantTotal());
        ps.setString(9, c.getStatut());
    }

    /** Transforme une ligne de la base en objet Candidat. */
    private Candidat lire(ResultSet rs) throws SQLException {
        Candidat c = new Candidat();
        c.setId(rs.getInt("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setTelephone(rs.getString("telephone"));
        c.setAdresse(rs.getString("adresse"));
        c.setDateNaissance(rs.getString("date_naissance"));
        c.setCategoriePermis(rs.getString("categorie_permis"));
        c.setDateInscription(rs.getString("date_inscription"));
        c.setMontantTotal(rs.getDouble("montant_total"));
        c.setStatut(rs.getString("statut"));
        return c;
    }
}
