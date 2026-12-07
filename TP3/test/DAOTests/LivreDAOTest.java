package DAOTests;
import DAO.*;
import Metier.Livre;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LivreDAOTest {
    OracleDAOFactory factory = new OracleDAOFactory();
    LivreDAO livreDAO = factory.getLivreDAO();
    Livre l;
    
    @BeforeEach
    void setUp() {
        l = new Livre();
        l.setTitre("Le parfait gentilhomme");
    }

    @Test
    void testInsertUpdateDelete() throws SQLException {
        // INSERT
        assertTrue(livreDAO.insertLivre(l));
        assertNotNull(l.getISBN());
        // TODO : verification par une requete SQL que le livre a bien été créé dans la BD

        // UPDATE
        l.setTitre("L'imparfait gentilhomme");
        livreDAO.updateLivre(l);
        // TODO : vérification par une requête SQL que le livre a bien été modifié

        // DELETE
        assertTrue(livreDAO.deleteLivre(l));
        // TODO : vérification par une requête SQL que le livre a bien été supprimé
    }
}
