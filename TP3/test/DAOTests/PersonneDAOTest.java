package DAOTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import DAO.Interfaces.PersonneDAO;
import Metier.Personne;

public class PersonneDAOTest {
    OracleDAOFactory factory = new OracleDAOFactory();
    PersonneDAO personneDAO = factory.getPersonneDAO();
    Personne p;

    @BeforeEach
    void setUp() {
        p = new Personne();
        p.setNom("Ardbeornbryt");
        p.setPrenom("Damirie");
    }

    @AfterEach
    void cleanUp() throws SQLException {
        // Si la personne n'a jamais été insérée alors rien à retirer
        if (p.getId() == null)
            return;

        Connection c = factory.getConnection();

        // Supprimer la personne
        String clean = "DELETE FROM Personne WHERE id = ?";
        try (PreparedStatement cmd = c.prepareStatement(clean)) {
            cmd.setInt(1, p.getId());
            cmd.executeUpdate();
        }
    }

    @Test
    void testInsertUpdateDelete() throws SQLException {
        Connection c = factory.getConnection();
        Statement cmd = c.createStatement();

        // INSERT
        assertTrue(personneDAO.insertPersonne(p));
        assertNotNull(p.getId());


        String req = "SELECT * FROM Personne WHERE id = " + p.getId();

        ResultSet rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        rs.close();

        // UPDATE
        p.setNom("Rhyis");
        p.setPrenom("Tul'nute");
        assertTrue(personneDAO.updatePersonne(p));

        rs = cmd.executeQuery(req);
        assertTrue(rs.next());
        assertEquals("Rhyis", rs.getString("nom"));
        assertEquals("Tul'nute", rs.getString("prenom"));
        assertFalse(rs.next());
        rs.close();

        // DELETE
        assertTrue(personneDAO.deletePersonne(p));
        rs = cmd.executeQuery(req);
        assertFalse(rs.next());
        rs.close();
    }
}
