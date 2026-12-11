package DAOTests;

import DAO.*;
import DAO.Interfaces.LivreDAO;
import Metier.*;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.util.List;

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

    @Test
    void testLoadLivre() throws SQLException {
        // Insère le livre
        assertTrue(livreDAO.insertLivre(l));

        // Charge le livre depuis la BD
        Livre livreCharge = livreDAO.loadLivre(l.getISBN());

        // Vérifie les données chargées
        assertNotNull(livreCharge);
        assertEquals(l.getISBN(), livreCharge.getISBN());
        assertEquals(l.getTitre(), livreCharge.getTitre());
        assertTrue(livreCharge.getExemplaires().isEmpty());

        // Vérifie l'échec du chargement d'un livre inexistant
        assertNull(livreDAO.loadLivre(-1));

        // TODO : test loadLivre avec exemplaires et personnes existants dans la bd

        // Nettoyage
        livreDAO.deleteLivre(l);
    }

    @Test
    void testFindLivres() throws SQLException {
        // Insère le livre
        assertTrue(livreDAO.insertLivre(l));

        // Recherche par ISBN
        Livre critere = new Livre();
        critere.setISBN(l.getISBN());

        List<Livre> result = livreDAO.findLivres(critere);

        assertEquals(1, result.size());
        assertEquals(l.getTitre(), result.get(0).getTitre());

        // Recherche par titre
        critere = new Livre();
        critere.setTitre(l.getTitre());

        result = livreDAO.findLivres(critere);

        assertFalse(result.isEmpty());
        assertEquals(l.getISBN(), result.get(0).getISBN());

        // Recherche d'un livre inexistant
        critere = new Livre();
        critere.setISBN(-1);

        assertTrue(livreDAO.findLivres(critere).isEmpty());

        // Nettoyage
        livreDAO.deleteLivre(l);
    }
    
}