package DAO.Interfaces;

import java.sql.SQLException;
import java.util.List;

import Metier.Exemplaire;

public interface ExemplaireDAO {
    abstract boolean insertExemplaire(Exemplaire exemplaire) throws SQLException;
    abstract boolean updateExemplaire(Exemplaire exemplaire) throws SQLException;
    abstract boolean deleteExemplaire(Exemplaire exemplaire) throws SQLException;
    abstract boolean deleteFromLivre(Integer ISBN) throws SQLException;
    abstract List<Exemplaire> findExemplaires(Exemplaire exemplaire) throws SQLException;
}
