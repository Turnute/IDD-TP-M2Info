package DAOTests;
import DAO.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Connection;
import java.sql.SQLException;

public class DAOFactoryTest {
    private OracleDAOFactory factory;

    @BeforeEach
    void setUp() {
        factory = new OracleDAOFactory();
    }

    @Test
    void testConnexion() throws SQLException {
        Connection connexion = factory.getConnection();

        // Une connexion a bien été obtenue.
        assertNotNull(connexion);

        // Elle communique effectivement avec la base.
        assertTrue(connexion.isValid(5));

        // Plusieurs appels retournent le même objet Connection.
        assertSame(connexion, factory.getConnection());

        // Même une autre factory réutilise cette connexion.
        OracleDAOFactory autreFactory = new OracleDAOFactory();
        assertSame(connexion, autreFactory.getConnection());
    }

    @Test
    void testExecuteNativeQuery() throws SQLException {
        // Requête SQL simple
        String query = "SELECT isbn, titre FROM Livre ORDER BY titre";
        factory.executeNativeQuery(query);

        // Requête avec GROUP BY et HAVING.
        query = "SELECT titre, COUNT(*) FROM Livre GROUP BY titre HAVING COUNT(*) >= 1";
        factory.executeNativeQuery(query);
    }
}