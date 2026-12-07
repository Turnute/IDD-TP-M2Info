package DAO;
import java.sql.SQLException;

import Metier.Livre;

public interface LivreDAO {
    abstract boolean insertLivre(Livre livre) throws SQLException;
    abstract boolean updateLivre(Livre livre) throws SQLException;
    abstract boolean deleteLivre(Livre livre) throws SQLException;
}