package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.Interfaces.ExemplaireDAO;
import Metier.Exemplaire;

public class OracleExemplaireDAO implements ExemplaireDAO {
    private OracleDAOFactory _factory;

    public OracleExemplaireDAO(OracleDAOFactory factory) { _factory = factory; }

    @Override
    public boolean insertExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "INSERT INTO Exemplaire (id, prix, duLivre, emprunteur) VALUES (SEQ_Exemplaire.NEXTVAL, ?, ?, ?)";
		PreparedStatement cmd = c.prepareStatement(request, new String[]{"id"});

		// Remplir les champs ? de la requête
        cmd.setDouble(1, exemplaire.getPrix());
        cmd.setInt(2, exemplaire.getDuLivre().getISBN());
        if (exemplaire.getEmprunteur() != null)
            cmd.setInt(3, exemplaire.getEmprunteur().getId());
        else cmd.setNull(3, java.sql.Types.INTEGER);

        // Exécuter la requête
		cmd.executeUpdate();

        // Récupérer l'ID auto-générée par la séquence de la table
		ResultSet ids = cmd.getGeneratedKeys();
		ids.next();
		exemplaire.setId(ids.getInt(1));

		return true;
    }

    @Override
    public boolean updateExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Exemplaire SET prix = ?, duLivre = ?, emprunteur = ? WHERE id = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setDouble(1, exemplaire.getPrix());
		cmd.setInt(2, exemplaire.getDuLivre().getISBN());
        if (exemplaire.getEmprunteur() != null)
            cmd.setInt(3, exemplaire.getEmprunteur().getId());
        else cmd.setNull(3, java.sql.Types.INTEGER);
        cmd.setInt(4, exemplaire.getId());

		return cmd.executeUpdate() == 1;
    }

    @Override
    public boolean deleteExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Exemplaire WHERE id = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setInt(1, exemplaire.getId());

		return cmd.executeUpdate() == 1;
    }

}
