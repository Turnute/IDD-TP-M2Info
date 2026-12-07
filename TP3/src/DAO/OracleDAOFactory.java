package DAO;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class OracleDAOFactory implements DAOFactory {
    private static Connection connection;   // Token de connexion à la BD Oracle
    private String propertiesPath = "TP3/db.properties"; // Chemin d'accès au fichier properties (à changer selon la config utilisateur)

    @Override
    public OracleLivreDAO getLivreDAO() {
         return new OracleLivreDAO(this); 
    }

    // Méthode de connexion à la BD Oracle
    public Connection getConnection() throws SQLException {
        if (connection == null) {
            Properties config = new Properties();   // Configuration nécessaire à la connexion

            // Charge le fichier de config
            try (FileInputStream file = new FileInputStream(propertiesPath)) {
                config.load(file);
            } catch (IOException e) {
                throw new SQLException("Impossible de lire " + propertiesPath, e);
            }

            // Crée la connexion avec le fichier chargé
            connection = DriverManager.getConnection(
                config.getProperty("url"),
                config.getProperty("user"),
                config.getProperty("password")
            );
        }

        return connection;

    }
}
