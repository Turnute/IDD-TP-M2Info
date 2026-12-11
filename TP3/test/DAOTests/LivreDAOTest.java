package DAOTests;

import DAO.*;
import Metier.Livre;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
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
        Connection c = factory.getConnection();
        Statement cmd = c.createStatement();

        // INSERT
        assertTrue(livreDAO.insertLivre(l));
        assertNotNull(l.getISBN());

        // Vérifier que le livre existe
        String req = "SELECT * FROM Livre WHERE ISBN = " + l.getISBN();
        ResultSet rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        rs.close();

        // UPDATE
        l.setTitre("L'imparfait gentilhomme");
        livreDAO.updateLivre(l);

        // Vérifier que le titre a été modifié
        rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        assertEquals(l.getTitre(), rs.getString("titre"));
        rs.close();

        // DELETE
        assertTrue(livreDAO.deleteLivre(l));

        // Vérifier que le livre n'existe plus
        rs = cmd.executeQuery(req);
        assertFalse(rs.next());
        rs.close();

        cmd.close();
    }
}