package autoecole;

import autoecole.dao.ConnexionBD;
import autoecole.exceptions.AuthentificationException;
import autoecole.exceptions.AutoEcoleException;
import autoecole.modele.Candidat;
import autoecole.modele.Examen;
import autoecole.modele.Paiement;
import autoecole.modele.Utilisateur;
import autoecole.planning.modele.Moniteur;
import autoecole.planning.modele.Seance;
import autoecole.planning.modele.Vehicule;
import autoecole.planning.service.MoniteurService;
import autoecole.planning.service.SeanceService;
import autoecole.planning.service.VehiculeService;
import autoecole.service.AuthService;
import autoecole.service.CandidatService;
import autoecole.service.ExamenService;
import autoecole.service.PaiementService;
import autoecole.service.StatistiquesService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Smoke test reproductible sans interface graphique (exécuté via exec:java). */
public class SmokeTest {

    public static void main(String[] args) throws Exception {
        // a) Initialisation base
        ConnexionBD.initialiserBase();

        // b) Vérification des 8 tables et du trigger
        verifierSchemaEtTrigger();

        // c) Admin par défaut + d) AuthService
        AuthService authService = new AuthService();
        Utilisateur admin = authService.connecter("admin", "admin123");
        assertTrue(admin != null && "admin".equals(admin.getLogin()), "Connexion admin par défaut échouée");

        boolean echecMauvaisMdp = false;
        try {
            authService.connecter("admin", "mauvais");
        } catch (AuthentificationException ex) {
            echecMauvaisMdp = true;
        }
        assertTrue(echecMauvaisMdp, "Un mauvais mot de passe aurait dû être refusé");

        Integer candidatId = null;
        Integer moniteurId = null;
        Integer vehiculeId = null;
        Integer seanceId = null;

        try {
            // e) Candidat, paiement, examen CODE ADMIS
            CandidatService candidatService = new CandidatService();
            Candidat c = new Candidat();
            c.setNom("SmokeTest");
            c.setPrenom("Candidat");
            c.setTelephone("770000001");
            c.setAdresse("Dakar");
            c.setDateNaissance("2000-01-01");
            c.setCategoriePermis("B");
            c.setDateInscription("2026-01-01");
            c.setMontantTotal(150000.0);
            c.setStatut("INSCRIT");
            candidatService.inscrire(c);
            candidatId = trouverDernierCandidatId("SmokeTest", "Candidat");
            assertTrue(candidatId != null && candidatId > 0, "Candidat de test non créé");
            c.setId(candidatId);

            PaiementService paiementService = new PaiementService();
            Paiement p = new Paiement();
            p.setCandidatId(candidatId);
            p.setMontant(50000.0);
            p.setDatePaiement("2026-01-02");
            p.setMode("ESPECES");
            p.setType("ACOMPTE");
            paiementService.enregistrerVersement(p);

            ExamenService examenService = new ExamenService();
            Examen ex = new Examen();
            ex.setCandidatId(candidatId);
            ex.setType("CODE");
            ex.setDateExamen("2026-01-10");
            ex.setResultat("ADMIS");
            examenService.enregistrer(ex);

            // f) Moniteur actif, véhicule DISPONIBLE, séance PLANIFIEE valide
            MoniteurService moniteurService = new MoniteurService();
            Moniteur m = new Moniteur();
            m.setNom("SmokeTest");
            m.setPrenom("Moniteur");
            m.setTelephone("770000002");
            m.setNumeroPermis("SMOKE-PERM-" + System.currentTimeMillis());
            m.setActif(true);
            moniteurService.ajouter(m);
            moniteurId = trouverIdParSql("SELECT id FROM planning_moniteur WHERE numero_permis = ?", m.getNumeroPermis());
            assertTrue(moniteurId != null, "Moniteur de test non créé");

            VehiculeService vehiculeService = new VehiculeService();
            Vehicule v = new Vehicule();
            v.setImmatriculation("SMK-" + (System.currentTimeMillis() % 100000));
            v.setMarque("Toyota");
            v.setModele("Yaris");
            v.setCategoriePermis("B");
            v.setKilometrage(10000);
            v.setEtat(Vehicule.Etat.DISPONIBLE);
            vehiculeService.ajouter(v);
            vehiculeId = trouverIdParSql("SELECT id FROM planning_vehicule WHERE immatriculation = ?", v.getImmatriculation());
            assertTrue(vehiculeId != null, "Véhicule de test non créé");

            LocalDateTime debut = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0).withSecond(0).withNano(0);
            SeanceService seanceService = new SeanceService();
            Seance s = new Seance();
            s.setCandidatId(candidatId);
            s.setMoniteurId(moniteurId);
            s.setVehiculeId(vehiculeId);
            s.setType(Seance.Type.CONDUITE);
            s.setDebut(debut);
            s.setDureeMinutes(60);
            s.setStatut(Seance.Statut.PLANIFIEE);
            s.setNotes("SmokeTest");
            seanceService.enregistrer(s);
            seanceId = trouverIdParSql("SELECT id FROM planning_seance WHERE candidat_id = ? AND moniteur_id = ? ORDER BY id DESC LIMIT 1",
                    candidatId, moniteurId);
            assertTrue(seanceId != null, "Séance de test non créée");

            // g) Séance en conflit horaire refusée
            Seance conflit = new Seance();
            conflit.setCandidatId(candidatId);
            conflit.setMoniteurId(moniteurId);
            conflit.setVehiculeId(vehiculeId);
            conflit.setType(Seance.Type.CONDUITE);
            conflit.setDebut(debut.plusMinutes(30));
            conflit.setDureeMinutes(60);
            conflit.setStatut(Seance.Statut.PLANIFIEE);
            boolean conflitRefuse = false;
            try {
                seanceService.enregistrer(conflit);
            } catch (AutoEcoleException e) {
                conflitRefuse = true;
            }
            assertTrue(conflitRefuse, "Le conflit horaire aurait dû être refusé par SeanceService");

            // h) StatistiquesService
            StatistiquesService stats = new StatistiquesService();
            System.out.println("STATS: candidats=" + stats.totalCandidats()
                    + ", moniteursActifs=" + stats.moniteursActifs()
                    + ", vehiculesDispo=" + stats.vehiculesDisponibles()
                    + ", seancesPlanifiees=" + stats.seancesPlanifiees()
                    + ", tauxCode=" + stats.tauxReussiteCode() + "%"
                    + ", encaisse=" + stats.montantTotalEncaisse()
                    + ", du=" + stats.montantTotalDu()
                    + ", restant=" + stats.montantRestantAPayer());
            assertTrue(stats.totalCandidats() >= 1, "totalCandidats devrait être >= 1");
            assertTrue(stats.tauxReussiteCode() > 0, "tauxReussiteCode devrait être > 0");
            assertTrue(stats.montantTotalEncaisse() > 0, "montantTotalEncaisse devrait être > 0");

            // i) Suppression candidat bloquée par trigger
            boolean suppressionBloquee = false;
            try (Connection cn = ConnexionBD.getConnection();
                 PreparedStatement ps = cn.prepareStatement("DELETE FROM candidat WHERE id = ?")) {
                ps.setInt(1, candidatId);
                ps.executeUpdate();
            } catch (SQLException e) {
                suppressionBloquee = true;
            }
            assertTrue(suppressionBloquee, "La suppression du candidat aurait dû être bloquée par le trigger");

        } finally {
            // j) Nettoyage dans l'ordre des FK
            try (Connection cn = ConnexionBD.getConnection()) {
                execDelete(cn, "DELETE FROM planning_seance WHERE candidat_id = ?", candidatId);
                execDelete(cn, "DELETE FROM examen WHERE candidat_id = ?", candidatId);
                execDelete(cn, "DELETE FROM paiement WHERE candidat_id = ?", candidatId);
                execDelete(cn, "DELETE FROM planning_vehicule WHERE id = ?", vehiculeId);
                execDelete(cn, "DELETE FROM planning_moniteur WHERE id = ?", moniteurId);
                execDelete(cn, "DELETE FROM candidat WHERE id = ?", candidatId);
            }
        }

        System.out.println("SMOKE TEST OK");
    }

    private static void verifierSchemaEtTrigger() throws SQLException {
        Set<String> attendues = Set.of(
                "candidat", "paiement", "examen",
                "planning_moniteur", "planning_vehicule", "planning_seance", "planning_entretien",
                "utilisateur"
        );
        Set<String> trouvees = new HashSet<>();
        boolean triggerPresent = false;
        try (Connection cn = ConnexionBD.getConnection(); Statement st = cn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {
                while (rs.next()) {
                    trouvees.add(rs.getString(1));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='trigger' AND name='planning_proteger_candidat_utilise'")) {
                triggerPresent = rs.next();
            }
        }
        assertTrue(trouvees.containsAll(attendues), "Tables manquantes : attendues=" + attendues + ", trouvées=" + trouvees);
        assertTrue(triggerPresent, "Trigger planning_proteger_candidat_utilise manquant");
    }

    private static Integer trouverDernierCandidatId(String nom, String prenom) throws SQLException {
        return trouverIdParSql("SELECT id FROM candidat WHERE nom = ? AND prenom = ? ORDER BY id DESC LIMIT 1", nom, prenom);
    }

    private static Integer trouverIdParSql(String sql, Object... params) throws SQLException {
        try (Connection cn = ConnexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private static void execDelete(Connection cn, String sql, Integer id) throws SQLException {
        if (id == null) {
            return;
        }
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
