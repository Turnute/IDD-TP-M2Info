package DAO.Interfaces;
import java.sql.SQLException;
import java.util.List;

import Metier.Livre;

public interface LivreDAO {
    abstract boolean insertLivre(Livre livre) throws SQLException;
    abstract boolean updateLivre(Livre livre) throws SQLException;
    abstract boolean deleteLivre(Livre livre) throws SQLException;
    abstract Livre loadLivre(Integer isbn) throws SQLException;
    abstract List<Livre> findLivres(Livre livre) throws SQLException;
    abstract List<Livre> findLivres(String conditions) throws SQLException;
}