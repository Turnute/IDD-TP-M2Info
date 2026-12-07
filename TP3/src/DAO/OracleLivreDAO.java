package DAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import Metier.Livre;

public class OracleLivreDAO implements LivreDAO {
	private OracleDAOFactory _factory;

    public OracleLivreDAO(OracleDAOFactory factory) { _factory = factory; }

    @Override 
    public boolean insertLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "INSERT INTO Livre (ISBN, titre) VALUES (SEQ_Livre.NEXTVAL, ?)";
		PreparedStatement cmd = c.prepareStatement(request, new String[]{"ISBN"});

		// Remplir le champ ? de la requête
		cmd.setString(1, livre.getTitre());

		// Exécuter la requête
		cmd.executeUpdate();

		// Récupérer l'ISBN auto-générée par la séquence de la table
		ResultSet ids = cmd.getGeneratedKeys();
		ids.next();
		livre.setISBN(ids.getInt(1));

		return true;
	}

	@Override
	public boolean updateLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Livre SET Titre = ? WHERE ISBN = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setString(1, livre.getTitre());
		cmd.setInt(2, livre.getISBN());

		return cmd.executeUpdate() == 1;
	}

	@Override
	public boolean deleteLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Livre WHERE ISBN = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setInt(1, livre.getISBN());

		return cmd.executeUpdate() == 1;
	}
}
