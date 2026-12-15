package DAOTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import DAO.OracleDAOFactory;
import DAO.Interfaces.ExemplaireDAO;
import Metier.Exemplaire;
import Metier.Livre;
import Metier.Personne;

public class ExemplaireDAOTest {
    OracleDAOFactory factory = new OracleDAOFactory();
    ExemplaireDAO exemplaireDAO = factory.getExemplaireDAO();
    Exemplaire e;

    @BeforeEach
    void setUp() {
        e = new Exemplaire();
        e.setPrix(9.99);

        Livre l = new Livre();
        l.setISBN(1);   // Clé étrangère : doit déjà exister dans la table
        Personne p = new Personne();
        p.setId(1);       // Clé étrangère : doit déjà exister dans la table

        e.setDuLivre(l);
        e.setEmprunteur(p);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        // Si l'exemplaire n'a jamais été inséré alors rien à faire
        if (e.getId() == null)
            return;

        Connection c = factory.getConnection();

        // Supprimer l'exemplaire
        String clean = "DELETE FROM Exemplaire WHERE Id = ?";
        try (PreparedStatement cmd = c.prepareStatement(clean)) {
            cmd.setInt(1, e.getId());
            cmd.executeUpdate();
        }
    }

    @Test
    void testInsertUpdateDelete() throws SQLException {
        Connection c = factory.getConnection();
        Statement cmd = c.createStatement();
        Livre l2 = new Livre();
        l2.setISBN(2);

        // INSERT
        assertTrue(exemplaireDAO.insertExemplaire(e));
        assertNotNull(e.getId());

        String req = "SELECT * FROM Exemplaire WHERE id = " + e.getId();

        ResultSet rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        rs.close();

        // UPDATE
        e.setPrix(10.00);
        e.setDuLivre(l2);
        e.setEmprunteur(null);
        assertTrue(exemplaireDAO.updateExemplaire(e));

        rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        assertEquals(10.00, rs.getDouble("prix"), 0.001);
        assertEquals(2, rs.getInt("duLivre"));
        assertNull(rs.getObject("emprunteur"));
        assertFalse(rs.next());
        rs.close();

        // DELETE
        assertTrue(exemplaireDAO.deleteExemplaire(e));
        rs = cmd.executeQuery(req);
        assertFalse(rs.next());
        rs.close();
    }

    @Test
    void testFindExemplaires() throws SQLException {
        Livre l = e.getDuLivre();
        Personne p = e.getEmprunteur();

        // Crée un deuxième livre pour les tests
        Livre autreLivre = new Livre();
        autreLivre.setTitre("Livre de test");
        assertTrue(factory.getLivreDAO().insertLivre(autreLivre));

        // Insère des exemplaires de test
        Exemplaire e2 = new Exemplaire();
        e2.setPrix(9.99);
        e2.setDuLivre(autreLivre);
        e2.setEmprunteur(p);

        Exemplaire e3 = new Exemplaire();
        e3.setPrix(9.99);
        e3.setDuLivre(l);

        Exemplaire e4 = new Exemplaire();
        e4.setPrix(15.00);
        e4.setDuLivre(l);
        e4.setEmprunteur(p);

        assertTrue(exemplaireDAO.insertExemplaire(e));
        assertTrue(exemplaireDAO.insertExemplaire(e2));
        assertTrue(exemplaireDAO.insertExemplaire(e3));
        assertTrue(exemplaireDAO.insertExemplaire(e4));

        // Recherche par ID
        Exemplaire critere = new Exemplaire();
        critere.setId(e.getId());

        List<Exemplaire> result = exemplaireDAO.findExemplaires(critere);

        assertEquals(1, result.size());
        assertEquals(e.getId(), result.get(0).getId());
        assertEquals(e.getPrix(), result.get(0).getPrix());

        // Vérification du chargement partiel
        assertNull(result.get(0).getDuLivre());
        assertNull(result.get(0).getEmprunteur());

        // Recherche par prix uniquement
        critere = new Exemplaire();
        critere.setPrix(9.99);

        result = exemplaireDAO.findExemplaires(critere);

        List<Integer> ids = new ArrayList<>();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e.getId()));
        assertTrue(ids.contains(e2.getId()));
        assertTrue(ids.contains(e3.getId()));
        assertFalse(ids.contains(e4.getId()));

        // Recherche par prix et livre
        critere = new Exemplaire();
        critere.setPrix(9.99);
        critere.setDuLivre(l);

        result = exemplaireDAO.findExemplaires(critere);

        ids.clear();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e.getId()));
        assertFalse(ids.contains(e2.getId()));
        assertTrue(ids.contains(e3.getId()));
        assertFalse(ids.contains(e4.getId()));

        // Recherche par prix et personne
        critere = new Exemplaire();
        critere.setPrix(9.99);
        critere.setEmprunteur(p);

        result = exemplaireDAO.findExemplaires(critere);

        ids.clear();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e.getId()));
        assertTrue(ids.contains(e2.getId()));
        assertFalse(ids.contains(e3.getId()));
        assertFalse(ids.contains(e4.getId()));

        // Recherche par livre et personne
        critere = new Exemplaire();
        critere.setDuLivre(l);
        critere.setEmprunteur(p);

        result = exemplaireDAO.findExemplaires(critere);

        ids.clear();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e.getId()));
        assertFalse(ids.contains(e2.getId()));
        assertFalse(ids.contains(e3.getId()));
        assertTrue(ids.contains(e4.getId()));

        // Recherche par prix, livre et personne
        critere = new Exemplaire();
        critere.setPrix(9.99);
        critere.setDuLivre(l);
        critere.setEmprunteur(p);

        result = exemplaireDAO.findExemplaires(critere);

        ids.clear();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e.getId()));
        assertFalse(ids.contains(e2.getId()));
        assertFalse(ids.contains(e3.getId()));
        assertFalse(ids.contains(e4.getId()));

        // Recherche par titre du livre
        critere = new Exemplaire();
        Livre livreCritere = new Livre();
        livreCritere.setTitre(autreLivre.getTitre());
        critere.setDuLivre(livreCritere);

        result = exemplaireDAO.findExemplaires(critere);

        ids.clear();
        for (Exemplaire ex : result)
            ids.add(ex.getId());

        assertTrue(ids.contains(e2.getId()));
        assertFalse(ids.contains(e.getId()));

        // Recherche d'un exemplaire inexistant
        critere = new Exemplaire();
        critere.setId(-1);

        assertTrue(exemplaireDAO.findExemplaires(critere).isEmpty());

        // Recherche sans critère
        critere = new Exemplaire();

        assertTrue(exemplaireDAO.findExemplaires(critere).isEmpty());

        // Nettoyage
        exemplaireDAO.deleteExemplaire(e);
        exemplaireDAO.deleteExemplaire(e2);
        exemplaireDAO.deleteExemplaire(e3);
        exemplaireDAO.deleteExemplaire(e4);
        factory.getLivreDAO().deleteLivre(autreLivre);
    }
}
