package DAO;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Properties;

import DAO.Interfaces.DAOFactory;
import DAO.Interfaces.ExemplaireDAO;
import DAO.Interfaces.PersonneDAO;

public class OracleDAOFactory implements DAOFactory {
    private static Connection _connection;   // Token de connexion à la BD Oracle
    private static final String PROPERTIES_PATH = "TP3/db.properties"; // Chemin d'accès au fichier properties (à changer selon la config utilisateur)

    @Override
    public OracleLivreDAO getLivreDAO() {
        return new OracleLivreDAO(this); 
    }

    @Override
    public PersonneDAO getPersonneDAO() {
        return new OraclePersonneDAO(this); 
    }

    @Override
    public ExemplaireDAO getExemplaireDAO() {
        return new OracleExemplaireDAO(this); 
    }

    // Méthode de connexion à la BD Oracle
    public Connection getConnection() throws SQLException {
        if (_connection == null || _connection.isClosed()) {
            Properties config = new Properties();   // Configuration nécessaire à la connexion

            // Charge le fichier de config
            try (FileInputStream file = new FileInputStream(PROPERTIES_PATH)) {
                config.load(file);
            } catch (IOException e) {
                throw new SQLException("Impossible de lire " + PROPERTIES_PATH, e);
            }

            // Crée la connexion avec le fichier chargé
            _connection = DriverManager.getConnection(
                config.getProperty("url"),
                config.getProperty("user"),
                config.getProperty("password")
            );
        }

        return _connection;

    }

    // Méthode de fermeture de la connexion à la BD Oracle
    public void closeConnection() throws SQLException {
        if (_connection != null) {
            _connection.close();
            _connection = null;
        }
    }

    // B-14 : Permet aux utilisateurs de faire des requêtes SQL utilisant des clauses non couvertes par les DAOs
    // + B-15 : Afficher le résultat à l'écran
    public void executeNativeQuery(String query) throws SQLException {
        // Exécution de la requête
        Connection c = getConnection();
        try(
            PreparedStatement cmd = c.prepareStatement(query);
            ResultSet rs = cmd.executeQuery()
        ) {
            // Données meta de la requête
            ResultSetMetaData meta = rs.getMetaData();
            int nbColonnes = meta.getColumnCount();

            // Afficher les noms des colonnes
            for(int i = 1 ; i <= nbColonnes ; i++) {
                if(i > 1)
                    System.out.print(", ");
                System.out.print(meta.getColumnLabel(i));
            }

            System.out.println();
            System.out.println("-----------------------");

            // Affichage du résultat
            while(rs.next()) { // Ligne par ligne
                for (int i = 1; i <= nbColonnes; i++) {
                    if (i > 1) System.out.print(", ");
                    System.out.print(rs.getString(i));
                }
                System.out.println();
            }
        }
    }
}
