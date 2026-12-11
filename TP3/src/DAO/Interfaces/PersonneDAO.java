package DAO.Interfaces;

import java.sql.SQLException;

import Metier.Personne;

public interface PersonneDAO {
    abstract boolean insertPersonne(Personne personne) throws SQLException;
    abstract boolean updatePersonne(Personne personne) throws SQLException;
    abstract boolean deletePersonne(Personne personne) throws SQLException;
}
