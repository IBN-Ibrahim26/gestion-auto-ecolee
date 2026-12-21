package autoecole.service;

import autoecole.dao.StatistiquesDao;

import java.sql.SQLException;

/** Service de calcul et d'arrondi des indicateurs du tableau de bord. */
public class StatistiquesService {

    private final StatistiquesDao dao;

    public StatistiquesService() {
        this(new StatistiquesDao());
    }

    public StatistiquesService(StatistiquesDao dao) {
        this.dao = dao;
    }

    public int totalCandidats() throws SQLException { return dao.totalCandidats(); }
    public int totalMoniteurs() throws SQLException { return dao.totalMoniteurs(); }
    public int moniteursActifs() throws SQLException { return dao.moniteursActifs(); }
    public int totalVehicules() throws SQLException { return dao.totalVehicules(); }
    public int vehiculesDisponibles() throws SQLException { return dao.vehiculesDisponibles(); }
    public int vehiculesIndisponibles() throws SQLException { return dao.vehiculesIndisponibles(); }
    public int seancesPlanifiees() throws SQLException { return dao.seancesPlanifiees(); }
    public int seancesTerminees() throws SQLException { return dao.seancesTerminees(); }
    public int seancesAnnulees() throws SQLException { return dao.seancesAnnulees(); }

    public double tauxReussiteGlobal() throws SQLException { return arrondir(dao.tauxReussiteGlobal()); }
    public double tauxReussiteCode() throws SQLException { return arrondir(dao.tauxReussiteCode()); }
    public double tauxReussiteConduite() throws SQLException { return arrondir(dao.tauxReussiteConduite()); }

    public double montantTotalEncaisse() throws SQLException { return arrondir(dao.montantTotalEncaisse()); }
    public double montantTotalDu() throws SQLException { return arrondir(dao.montantTotalDu()); }
    public double montantRestantAPayer() throws SQLException { return arrondir(dao.montantRestantAPayer()); }

    public double tauxRecouvrement() throws SQLException {
        double du = dao.montantTotalDu();
        if (du <= 0.0) {
            return 0.0;
        }
        return arrondir(Math.min(100.0, (dao.montantTotalEncaisse() * 100.0) / du));
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
