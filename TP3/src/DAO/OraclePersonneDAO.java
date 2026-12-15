package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.Interfaces.PersonneDAO;
import Metier.Personne;

public class OraclePersonneDAO implements PersonneDAO {
    private OracleDAOFactory _factory;

    public OraclePersonneDAO(OracleDAOFactory factory) { _factory = factory; }

    @Override
    public boolean insertPersonne(Personne personne) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "INSERT INTO Personne (id, nom, prenom) VALUES (SEQ_Personne.NEXTVAL, ?, ?)";
		try(PreparedStatement cmd = c.prepareStatement(request, new String[]{"id"})) {
			// Remplir le champ ? de la requête
			cmd.setString(1, personne.getNom());
			cmd.setString(2, personne.getPrenom());

			// Exécuter la requête
			cmd.executeUpdate();

			// Récupérer l'ID auto-générée par la séquence de la table
			ResultSet ids = cmd.getGeneratedKeys();
			ids.next();
			personne.setId(ids.getInt(1));
		}

		return true;
    }

    @Override
    public boolean updatePersonne(Personne personne) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Personne SET Nom = ?, Prenom = ? WHERE id = ?";

		boolean result = false;

		try(PreparedStatement cmd = c.prepareStatement(request)) {

			cmd.setString(1, personne.getNom());
			cmd.setString(2, personne.getPrenom());
			cmd.setInt(3, personne.getId());

			result = cmd.executeUpdate() == 1;
		}

		return result;
    }

    @Override
    public boolean deletePersonne(Personne personne) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Personne WHERE id = ?";

		boolean result = false;

		try(PreparedStatement cmd = c.prepareStatement(request)) {
			cmd.setInt(1, personne.getId());

			result = cmd.executeUpdate() == 1;
		}
		return result;
    }

}
