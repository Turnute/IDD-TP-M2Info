package DAOTests;
import DAO.*;
import Metier.Livre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LivreDAOTest {
    DAOFactory factory = new OracleDAOFactory();
    LivreDAO livreDAO = factory.getLivreDAO();
    Livre l = new Livre();
    
    @BeforeEach
    void setUp() {
        l.setISBN(1);
        l.setTitre("Le parfait gentilhomme");
    }

    @Test
    void testInsert() {
        livreDAO.insertLivre(l);
        // TODO : verification par une requete SQL que le livre a bien été créé dans la BD
    }

    @Test
    void testUpdate() {
        l.setTitre("L'imparfait gentilhomme");
        livreDAO.updateLivre(l);
        // TODO : vérification par une requête SQL que le livre a bien été modifié
    }

    @Test
    void testDelete() {
        livreDAO.deleteLivre(l);
        // TODO : vérification par une requête SQL que le livre a bien été supprimé
    }
}
