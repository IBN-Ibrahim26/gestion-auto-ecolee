package autoecole;

import autoecole.dao.ConnexionBD;
import autoecole.modele.Candidat;
import autoecole.modele.Examen;
import autoecole.modele.Paiement;
import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;
import autoecole.planning.modele.Entretien;
import autoecole.planning.modele.Moniteur;
import autoecole.planning.modele.Seance;
import autoecole.planning.modele.Vehicule;
import autoecole.planning.service.MoniteurService;
import autoecole.planning.service.SeanceService;
import autoecole.planning.service.VehiculeService;
import autoecole.service.CandidatService;
import autoecole.service.ExamenService;
import autoecole.service.PaiementService;
import autoecole.service.UtilisateurService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/** Seeder idempotent de données de démonstration fictives (sans interface graphique). */
public class DemoSeeder {

    private static final Set<String> LOGINS_DEMO = Set.of("secretaire1", "secretaire2");
    private static final Set<String> CANDIDATS_DEMO = Set.of(
            "Awa|DEMO", "Ibra|DEMO", "Fatou|SOW", "Moussa|BA", "Aïssatou|FALL", "Ousmane|DIOP"
    );
    private static final Set<String> PERMIS_DEMO = Set.of("MON-001", "MON-002", "MON-003", "MON-004");
    private static final Set<String> IMMATS_DEMO = Set.of("TEST-001", "TEST-002", "TEST-003", "TEST-004");

    public static void main(String[] args) throws Exception {
        boolean reset = args != null && args.length > 0 && "--reset".equals(args[0]);
        ConnexionBD.initialiserBase();

        UtilisateurService utilisateurService = new UtilisateurService();
        CandidatService candidatService = new CandidatService();
        PaiementService paiementService = new PaiementService();
        ExamenService examenService = new ExamenService();
        MoniteurService moniteurService = new MoniteurService();
        VehiculeService vehiculeService = new VehiculeService();
        SeanceService seanceService = new SeanceService();

        if (reset) {
            reinitialiserDonneesDemo(utilisateurService, candidatService, moniteurService, vehiculeService, seanceService);
        }

        int ajUsers = 0, ajCandidats = 0, ajPaiements = 0, ajExamens = 0;
        int ajMoniteurs = 0, ajVehicules = 0, ajSeances = 0, ajEntretiens = 0;

        // UTILISATEURS
        ajUsers += ensureUtilisateur(utilisateurService, "Diallo", "Ndeye", "secretaire1", "sec123", RoleUtilisateur.SECRETAIRE, true);
        ajUsers += ensureUtilisateur(utilisateurService, "Ndiaye", "Aminata", "secretaire2", "sec123", RoleUtilisateur.SECRETAIRE, false);

        // CANDIDATS
        ajCandidats += ensureCandidat(candidatService, "DEMO", "Awa", "770000001", "Dakar Plateau", "2001-04-12", "B", "2026-09-01", 150000, "EN_FORMATION");
        ajCandidats += ensureCandidat(candidatService, "DEMO", "Ibra", "770000002", "Dakar Médina", "1998-08-22", "C", "2026-09-05", 200000, "EN_FORMATION");
        ajCandidats += ensureCandidat(candidatService, "SOW", "Fatou", "770000003", "Dakar Liberté", "1999-03-15", "B", "2026-09-10", 150000, "EN_FORMATION");
        ajCandidats += ensureCandidat(candidatService, "BA", "Moussa", "770000004", "Dakar Parcelles", "1995-11-30", "B", "2026-09-15", 150000, "EN_FORMATION");
        ajCandidats += ensureCandidat(candidatService, "FALL", "Aïssatou", "770000005", "Dakar Ouakam", "2003-01-19", "C", "2026-10-01", 200000, "EN_FORMATION");
        ajCandidats += ensureCandidat(candidatService, "DIOP", "Ousmane", "770000006", "Dakar Yoff", "1985-06-07", "B", "2026-10-12", 150000, "EN_FORMATION");

        Candidat awa = trouverCandidat(candidatService, "DEMO", "Awa");
        Candidat ibra = trouverCandidat(candidatService, "DEMO", "Ibra");
        Candidat fatou = trouverCandidat(candidatService, "SOW", "Fatou");
        Candidat moussa = trouverCandidat(candidatService, "BA", "Moussa");
        Candidat aissatou = trouverCandidat(candidatService, "FALL", "Aïssatou");

        // PAIEMENTS
        ajPaiements += ensurePaiement(paiementService, awa.getId(), 50000, "2026-09-02", "Espèces", "INSCRIPTION");
        ajPaiements += ensurePaiement(paiementService, awa.getId(), 25000, "2026-10-15", "Wave", "TRANCHE");

        ajPaiements += ensurePaiement(paiementService, ibra.getId(), 80000, "2026-09-06", "Carte", "INSCRIPTION");
        ajPaiements += ensurePaiement(paiementService, ibra.getId(), 60000, "2026-10-20", "Espèces", "TRANCHE");
        ajPaiements += ensurePaiement(paiementService, ibra.getId(), 60000, "2026-11-25", "Espèces", "TRANCHE");

        ajPaiements += ensurePaiement(paiementService, fatou.getId(), 75000, "2026-09-12", "Espèces", "INSCRIPTION");
        ajPaiements += ensurePaiement(paiementService, fatou.getId(), 75000, "2026-10-28", "Wave", "TRANCHE");

        ajPaiements += ensurePaiement(paiementService, moussa.getId(), 30000, "2026-09-18", "Espèces", "INSCRIPTION");
        ajPaiements += ensurePaiement(paiementService, aissatou.getId(), 100000, "2026-10-05", "Espèces", "INSCRIPTION");

        // EXAMENS
        ajExamens += ensureExamen(examenService, fatou.getId(), "CODE", "2026-11-05", "ADMIS");
        ajExamens += ensureExamen(examenService, fatou.getId(), "CONDUITE", "2026-12-10", "ADMIS");
        ajExamens += ensureExamen(examenService, awa.getId(), "CODE", "2026-11-12", "ADMIS");
        ajExamens += ensureExamen(examenService, awa.getId(), "CONDUITE", "2026-12-14", "AJOURNE");
        ajExamens += ensureExamen(examenService, ibra.getId(), "CODE", "2026-11-20", "AJOURNE");
        ajExamens += ensureExamen(examenService, moussa.getId(), "CODE", "2026-12-02", "ADMIS");

        // MONITEURS
        ajMoniteurs += ensureMoniteur(moniteurService, "DEMO", "Moussa", "770000101", "MON-001", true);
        ajMoniteurs += ensureMoniteur(moniteurService, "NDIAYE", "Ali", "770000102", "MON-002", true);
        ajMoniteurs += ensureMoniteur(moniteurService, "FAYE", "Sokhna", "770000103", "MON-003", true);
        ajMoniteurs += ensureMoniteur(moniteurService, "GUEYE", "El Hadji", "770000104", "MON-004", false);

        Moniteur mMoussa = trouverMoniteur(moniteurService, "MON-001");
        Moniteur mAli = trouverMoniteur(moniteurService, "MON-002");
        Moniteur mSokhna = trouverMoniteur(moniteurService, "MON-003");

        // VEHICULES
        ajVehicules += ensureVehicule(vehiculeService, "TEST-001", "Toyota", "Yaris", "B", 45000, LocalDate.of(2027, 1, 18), Vehicule.Etat.DISPONIBLE);
        ajVehicules += ensureVehicule(vehiculeService, "TEST-002", "Renault", "Clio", "B", 32000, LocalDate.of(2027, 2, 10), Vehicule.Etat.DISPONIBLE);
        ajVehicules += ensureVehicule(vehiculeService, "TEST-003", "Peugeot", "208", "C", 60000, LocalDate.of(2026, 12, 28), Vehicule.Etat.EN_ENTRETIEN);
        ajVehicules += ensureVehicule(vehiculeService, "TEST-004", "Dacia", "Sandero", "B", 90000, LocalDate.of(2027, 3, 15), Vehicule.Etat.HORS_SERVICE);

        Vehicule v1 = trouverVehicule(vehiculeService, "TEST-001");
        Vehicule v2 = trouverVehicule(vehiculeService, "TEST-002");
        Vehicule v3 = trouverVehicule(vehiculeService, "TEST-003");

        // SEANCES
        LocalDate demain = LocalDate.now().plusDays(1);
        ajSeances += ensureSeance(seanceService, awa.getId(), mMoussa.getId(), null, Seance.Type.CODE,
                demain.atTime(9, 0), 60, Seance.Statut.PLANIFIEE, "DEMO Code Awa");
        ajSeances += ensureSeance(seanceService, ibra.getId(), mAli.getId(), null, Seance.Type.CODE,
                demain.atTime(10, 0), 60, Seance.Statut.PLANIFIEE, "DEMO Code Ibra");
        ajSeances += ensureSeance(seanceService, awa.getId(), mMoussa.getId(), v1.getId(), Seance.Type.CONDUITE,
                demain.atTime(11, 0), 60, Seance.Statut.PLANIFIEE, "DEMO Conduite Awa");
        ajSeances += ensureSeance(seanceService, fatou.getId(), mSokhna.getId(), v2.getId(), Seance.Type.CONDUITE,
                LocalDate.now().minusDays(3).atTime(14, 0), 60, Seance.Statut.TERMINEE, "DEMO Conduite Fatou");
        ajSeances += ensureSeance(seanceService, fatou.getId(), mMoussa.getId(), null, Seance.Type.CODE,
                LocalDate.now().minusDays(5).atTime(9, 0), 60, Seance.Statut.TERMINEE, "DEMO Code Fatou");
        ajSeances += ensureSeance(seanceService, moussa.getId(), mAli.getId(), v1.getId(), Seance.Type.CONDUITE,
                LocalDate.now().minusDays(2).atTime(16, 0), 60, Seance.Statut.ANNULEE, "DEMO Conduite Moussa annulée");

        // ENTRETIENS
        ajEntretiens += ensureEntretien(vehiculeService, v3.getId(), LocalDate.now().minusDays(2),
                "Vidange + freins", 45000, LocalDate.of(2026, 12, 28));
        ajEntretiens += ensureEntretien(vehiculeService, v1.getId(), LocalDate.now().minusDays(30),
                "Contrôle général", 20000, LocalDate.of(2027, 1, 18));

        System.out.println("SEED OK — " + ajCandidats + " candidats, "
                + ajMoniteurs + " moniteurs, "
                + ajVehicules + " véhicules, "
                + ajSeances + " séances, "
                + ajPaiements + " paiements, "
                + ajExamens + " examens, "
                + ajEntretiens + " entretiens"
                + " (users=" + ajUsers + ")");
        System.exit(0);
    }

    private static void reinitialiserDonneesDemo(UtilisateurService utilisateurService,
                                                 CandidatService candidatService,
                                                 MoniteurService moniteurService,
                                                 VehiculeService vehiculeService,
                                                 SeanceService seanceService) throws Exception {
        // Supprimer séances liées aux candidats de démo
        for (Candidat c : candidatService.lister()) {
            if (CANDIDATS_DEMO.contains(c.getPrenom() + "|" + c.getNom())) {
                for (Seance s : seanceService.lister()) {
                    if (s.getCandidatId() == c.getId()) {
                        seanceService.supprimer(s.getId());
                    }
                }
            }
        }
        // Supprimer entretiens des véhicules de démo (via connexion pour respecter FK)
        for (Vehicule v : vehiculeService.lister()) {
            if (IMMATS_DEMO.contains(v.getImmatriculation())) {
                try (Connection cn = ConnexionBD.getConnection();
                     PreparedStatement ps = cn.prepareStatement("DELETE FROM planning_entretien WHERE vehicule_id = ?")) {
                    ps.setInt(1, v.getId());
                    ps.executeUpdate();
                }
                vehiculeService.supprimer(v.getId());
            }
        }
        for (Moniteur m : moniteurService.lister()) {
            if (PERMIS_DEMO.contains(m.getNumeroPermis())) {
                moniteurService.supprimer(m.getId());
            }
        }
        for (Candidat c : candidatService.lister()) {
            if (CANDIDATS_DEMO.contains(c.getPrenom() + "|" + c.getNom())) {
                try (Connection cn = ConnexionBD.getConnection()) {
                    try (PreparedStatement ps = cn.prepareStatement("DELETE FROM paiement WHERE candidat_id = ?")) {
                        ps.setInt(1, c.getId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = cn.prepareStatement("DELETE FROM examen WHERE candidat_id = ?")) {
                        ps.setInt(1, c.getId());
                        ps.executeUpdate();
                    }
                }
                candidatService.supprimer(c.getId());
            }
        }
        for (Utilisateur u : utilisateurService.listerTous()) {
            if (LOGINS_DEMO.contains(u.getLogin())) {
                utilisateurService.supprimer(u.getId());
            }
        }
    }

    private static int ensureUtilisateur(UtilisateurService service, String nom, String prenom, String login,
                                         String mdp, RoleUtilisateur role, boolean actif) throws Exception {
        for (Utilisateur u : service.listerTous()) {
            if (login.equals(u.getLogin())) {
                return 0;
            }
        }
        Utilisateur u = service.creer(nom, prenom, login, mdp, role);
        if (!actif) {
            service.modifier(u.getId(), nom, prenom, login, "", role, false);
        }
        return 1;
    }

    private static int ensureCandidat(CandidatService service, String nom, String prenom, String tel, String adresse,
                                      String dateNaissance, String categorie, String dateInscription,
                                      double montantTotal, String statut) throws Exception {
        if (trouverCandidat(service, nom, prenom) != null) {
            return 0;
        }
        Candidat c = new Candidat();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setTelephone(tel);
        c.setAdresse(adresse);
        c.setDateNaissance(dateNaissance);
        c.setCategoriePermis(categorie);
        c.setDateInscription(dateInscription);
        c.setMontantTotal(montantTotal);
        c.setStatut(statut);
        service.inscrire(c);
        return 1;
    }

    private static Candidat trouverCandidat(CandidatService service, String nom, String prenom) throws Exception {
        for (Candidat c : service.lister()) {
            if (nom.equals(c.getNom()) && prenom.equals(c.getPrenom())) {
                return c;
            }
        }
        return null;
    }

    private static int ensurePaiement(PaiementService service, int candidatId, double montant, String date,
                                      String mode, String type) throws Exception {
        for (Paiement p : service.historique(candidatId)) {
            if (Math.abs(p.getMontant() - montant) < 0.01 && type.equals(p.getType()) && mode.equals(p.getMode())) {
                return 0;
            }
        }
        Paiement p = new Paiement();
        p.setCandidatId(candidatId);
        p.setMontant(montant);
        p.setDatePaiement(date);
        p.setMode(mode);
        p.setType(type);
        service.enregistrerVersement(p);
        return 1;
    }

    private static int ensureExamen(ExamenService service, int candidatId, String type, String date,
                                    String resultat) throws Exception {
        for (Examen ex : service.historique(candidatId)) {
            if (type.equals(ex.getType()) && date.equals(ex.getDateExamen()) && resultat.equals(ex.getResultat())) {
                return 0;
            }
        }
        Examen ex = new Examen();
        ex.setCandidatId(candidatId);
        ex.setType(type);
        ex.setDateExamen(date);
        ex.setResultat(resultat);
        service.enregistrer(ex);
        return 1;
    }

    private static int ensureMoniteur(MoniteurService service, String nom, String prenom, String tel,
                                      String numeroPermis, boolean actif) throws Exception {
        if (trouverMoniteur(service, numeroPermis) != null) {
            return 0;
        }
        Moniteur m = new Moniteur();
        m.setNom(nom);
        m.setPrenom(prenom);
        m.setTelephone(tel);
        m.setNumeroPermis(numeroPermis);
        m.setActif(actif);
        service.ajouter(m);
        return 1;
    }

    private static Moniteur trouverMoniteur(MoniteurService service, String numeroPermis) throws Exception {
        for (Moniteur m : service.lister()) {
            if (numeroPermis.equals(m.getNumeroPermis())) {
                return m;
            }
        }
        return null;
    }

    private static int ensureVehicule(VehiculeService service, String immat, String marque, String modele,
                                      String categorie, int km, LocalDate prochainEntretien,
                                      Vehicule.Etat etat) throws Exception {
        if (trouverVehicule(service, immat) != null) {
            return 0;
        }
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategoriePermis(categorie);
        v.setKilometrage(km);
        v.setProchainEntretien(prochainEntretien);
        v.setEtat(etat);
        service.ajouter(v);
        return 1;
    }

    private static Vehicule trouverVehicule(VehiculeService service, String immat) throws Exception {
        for (Vehicule v : service.lister()) {
            if (immat.equals(v.getImmatriculation())) {
                return v;
            }
        }
        return null;
    }

    private static int ensureSeance(SeanceService service, int candidatId, int moniteurId, Integer vehiculeId,
                                    Seance.Type type, LocalDateTime debut, int duree, Seance.Statut statut,
                                    String notes) throws Exception {
        for (Seance s : service.lister()) {
            if (s.getCandidatId() == candidatId && s.getMoniteurId() == moniteurId
                    && notes.equals(s.getNotes())) {
                return 0;
            }
        }
        Seance s = new Seance();
        s.setCandidatId(candidatId);
        s.setMoniteurId(moniteurId);
        s.setVehiculeId(vehiculeId);
        s.setType(type);
        s.setDebut(debut);
        s.setDureeMinutes(duree);
        s.setStatut(statut);
        s.setNotes(notes);
        service.enregistrer(s);
        return 1;
    }

    private static int ensureEntretien(VehiculeService service, int vehiculeId, LocalDate date, String description,
                                       double montant, LocalDate prochain) throws Exception {
        List<Entretien> existants = service.listerEntretiens();
        for (Entretien e : existants) {
            if (e.getVehiculeId() == vehiculeId && description.equals(e.getDescription())
                    && Math.abs(e.getMontant() - montant) < 0.01) {
                return 0;
            }
        }
        Entretien e = new Entretien();
        e.setVehiculeId(vehiculeId);
        e.setDateEntretien(date);
        e.setDescription(description);
        e.setMontant(montant);
        e.setProchainEntretien(prochain);
        service.enregistrerEntretien(e);
        return 1;
    }
}
