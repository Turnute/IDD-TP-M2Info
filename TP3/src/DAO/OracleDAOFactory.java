package DAO;

public class OracleDAOFactory implements DAOFactory {
    @Override
    public OracleLivreDAO getLivreDAO() { return null; } // TODO
    public void getConnection() { return; } // TODO : Connexion JDBC (unique) pour chaque exec du code
}
