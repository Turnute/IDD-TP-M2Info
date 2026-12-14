package DAOTests;

import DAO.*;
import DAO.Interfaces.LivreDAO;
import Metier.*;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void cleanUp() throws SQLException {
        // Si le livre n'a jamais été inséré, rien à supprimer
        if (l.getISBN() == null)
            return;

        Connection c = factory.getConnection();

        // Supprimer les exemplaires associés
        String cleanEx = "DELETE FROM Exemplaire WHERE duLivre = ?";
        try (PreparedStatement cmd = c.prepareStatement(cleanEx)) {
            cmd.setInt(1, l.getISBN());
            cmd.executeUpdate();
        }

        // Supprimer le livre
        String cleanLivre = "DELETE FROM Livre WHERE ISBN = ?";
        try (PreparedStatement cmd = c.prepareStatement(cleanLivre)) {
            cmd.setInt(1, l.getISBN());
            cmd.executeUpdate();
        }
    }

    @Test
    void testInsertUpdateDelete() throws SQLException {
        Connection c = factory.getConnection();
        Statement cmd = c.createStatement();

        Exemplaire e1 = new Exemplaire();
        Exemplaire e2 = new Exemplaire();
        Exemplaire e3 = new Exemplaire();
        e1.setPrix(9.99);
        e2.setPrix(10.00);
        e3.setPrix(10.01);
        e1.setDuLivre(l);
        e2.setDuLivre(l);
        l.addExemplaire(e1);
        l.addExemplaire(e2);

        // INSERT
        assertTrue(livreDAO.insertLivre(l));
        assertNotNull(l.getISBN());

        String reqLivre = "SELECT * FROM Livre WHERE ISBN = " + l.getISBN();
        String reqEx = "SELECT * FROM Exemplaire WHERE duLivre = " + l.getISBN() + " ORDER BY prix";

        // Vérifier que le livre existe
        ResultSet rs = cmd.executeQuery(reqLivre);
        assertTrue(rs.next());
        rs.close();

        // Vérifier que les deux exemplaires existent
        rs = cmd.executeQuery(reqEx);
        assertTrue(rs.next());
        assertEquals(9.99, rs.getDouble("prix"), 0.001);
        assertTrue(rs.next());
        assertEquals(10.00, rs.getDouble("prix"), 0.001);
        assertFalse(rs.next());
        rs.close();

        // UPDATE
        l.setTitre("L'imparfait gentilhomme");
        l.removeExemplaire(e2);
        l.addExemplaire(e3);
        assertTrue(livreDAO.updateLivre(l));

        // Vérifier que le titre a été modifié
        rs = cmd.executeQuery(reqLivre);
        assertTrue(rs.next());
        assertEquals(l.getTitre(), rs.getString("titre"));
        rs.close();

        // Vérifier que e2 a été supprimé et e3 ajouté
        rs = cmd.executeQuery(reqEx);
        assertTrue(rs.next());
        assertEquals(9.99, rs.getDouble("prix"), 0.001);
        assertTrue(rs.next());
        assertEquals(10.01, rs.getDouble("prix"), 0.001);
        assertFalse(rs.next());
        rs.close();

        // DELETE
        assertTrue(livreDAO.deleteLivre(l));

        // Vérifier que le livre n'existe plus
        rs = cmd.executeQuery(reqLivre);
        assertFalse(rs.next());
        rs.close();

        // Vérifier qu'aucun exemplaire ne référence encore le livre
        rs = cmd.executeQuery(reqEx);
        assertFalse(rs.next());
        rs.close();

        cmd.close();
    }

    @Test
    void testLoadLivre() throws SQLException {
        // Insère le livre avec un exemplaire
        Exemplaire e = new Exemplaire();
        e.setPrix(12.50);
        e.setDuLivre(l);
        l.addExemplaire(e);
        assertTrue(livreDAO.insertLivre(l));

        // Charge le livre depuis la BD
        Livre livreCharge = livreDAO.loadLivre(l.getISBN());

        // Vérifie les données chargées
        assertNotNull(livreCharge);
        assertEquals(l.getISBN(), livreCharge.getISBN());
        assertEquals(l.getTitre(), livreCharge.getTitre());
        assertEquals(1, livreCharge.getExemplaires().size());
        assertEquals(12.50, livreCharge.getExemplaires().get(0).getPrix(), 0.001);

        // Vérifie l'échec du chargement d'un livre inexistant
        assertNull(livreDAO.loadLivre(-1));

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
    
    @Test
    void testFindLivresConditions() throws SQLException {
        // Insère le livre
        assertTrue(livreDAO.insertLivre(l));

        // Recherche avec LIKE
        List<Livre> result = livreDAO.findLivres("titre LIKE 'Le parfait%' AND ISBN = " + l.getISBN());
        assertEquals(1, result.size());
        assertEquals(l.getISBN(), result.get(0).getISBN());

        // Recherche avec des inégalités
        result = livreDAO.findLivres("ISBN >= " + l.getISBN() + " AND ISBN <= " + l.getISBN());

        assertEquals(1, result.size());
        assertEquals(l.getISBN(), result.get(0).getISBN());

        // Recherche avec une condition non satisfaite
        result = livreDAO.findLivres("ISBN = " + l.getISBN() + " AND titre LIKE 'DaVinci%'");

        assertTrue(result.isEmpty());

        // Nettoyage
        livreDAO.deleteLivre(l);
    }
}