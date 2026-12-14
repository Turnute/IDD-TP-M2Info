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
}
