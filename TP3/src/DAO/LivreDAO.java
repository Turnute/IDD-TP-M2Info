package DAO;
import Metier.Livre;

public interface LivreDAO {
    abstract boolean insertLivre(Livre livre);
    abstract boolean updateLivre(Livre livre);
    abstract boolean deleteLivre(Livre livre);
}