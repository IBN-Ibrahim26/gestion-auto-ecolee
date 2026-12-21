package autoecole.planning.dao;

import java.sql.SQLException;
import java.util.List;

/** Contrat commun des dépôts de données du module planning. */
public interface Depot<T> {
    List<T> lister() throws SQLException;
    void ajouter(T element) throws SQLException;
    void modifier(T element) throws SQLException;
    void supprimer(int id) throws SQLException;
}
