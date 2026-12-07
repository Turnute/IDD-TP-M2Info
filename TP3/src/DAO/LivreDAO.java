package DAO;
import Metier.Livre;

public interface LivreDAO {
    // ATTRIBUTS
    public static LivreDAO instance = null;

    // GETTERS & SETTERS
    public static LivreDAO getInstance() { return instance; }
    abstract boolean insertLivre(Livre livre);
    abstract boolean updateLivre(Livre livre);
    abstract boolean deleteLivre(Livre livre);
}