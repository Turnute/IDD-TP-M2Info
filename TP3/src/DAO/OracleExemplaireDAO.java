package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DAO.Interfaces.ExemplaireDAO;
import Metier.Exemplaire;

public class OracleExemplaireDAO implements ExemplaireDAO {
    private OracleDAOFactory _factory;

    public OracleExemplaireDAO(OracleDAOFactory factory) { _factory = factory; }

    @Override
    public boolean insertExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "INSERT INTO Exemplaire (id, prix, duLivre, emprunteur) VALUES (SEQ_Exemplaire.NEXTVAL, ?, ?, ?)";
		
        try(PreparedStatement cmd = c.prepareStatement(request, new String[]{"id"})) {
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
        }

		return true;
    }

    @Override
    public boolean updateExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Exemplaire SET prix = ?, duLivre = ?, emprunteur = ? WHERE id = ?";

        boolean result = false;

		try(PreparedStatement cmd = c.prepareStatement(request)) {
            cmd.setDouble(1, exemplaire.getPrix());
            cmd.setInt(2, exemplaire.getDuLivre().getISBN());
            if (exemplaire.getEmprunteur() != null)
                cmd.setInt(3, exemplaire.getEmprunteur().getId());
            else cmd.setNull(3, java.sql.Types.INTEGER);
            cmd.setInt(4, exemplaire.getId());

            result = cmd.executeUpdate() == 1;
        }

		return result;
    }

    @Override
    public boolean deleteExemplaire(Exemplaire exemplaire) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Exemplaire WHERE id = ?";

        boolean result = false;

		try(PreparedStatement cmd = c.prepareStatement(request)) {
            cmd.setInt(1, exemplaire.getId());
            result = cmd.executeUpdate() == 1;
        }

		return result;
    }

    // Supprimer tous les exemplaires référençant le livre
    public boolean deleteFromLivre(Integer ISBN) throws SQLException {
        Connection c = _factory.getConnection();
		String request = "DELETE FROM Exemplaire WHERE duLivre = ?";

        boolean result = false;

		try(PreparedStatement cmd = c.prepareStatement(request)) {
		    cmd.setInt(1, ISBN);
            result = cmd.executeUpdate() == 1;
        }

		return result;
    }

    @Override
    // Renvoie une liste d'exemplaires selon un critère
    // Lazy loading : on ne renvoie jamais que les exemplaires sans leur livre ou emprunteur associé
    public List<Exemplaire> findExemplaires(Exemplaire exemplaire) throws SQLException {
        List<Exemplaire> result = new ArrayList<>();
        Connection c = _factory.getConnection();
        String req;

        // Assembler la requête selon les champs renseignés
        List<String> selectors = new ArrayList<>();
        if(exemplaire.getId() != null)
            selectors.add(" id = " + exemplaire.getId());
        if(exemplaire.getPrix() != null)
            selectors.add(" prix = " + exemplaire.getPrix());
        if(exemplaire.getDuLivre() != null)
            selectors.add(" duLivre = " + exemplaire.getDuLivre().getISBN());
        if(exemplaire.getEmprunteur() != null)
            selectors.add(" emprunteur = " + exemplaire.getEmprunteur().getId());
        
        if(!selectors.isEmpty()) {
            req = "SELECT * FROM Exemplaire WHERE";
            req += selectors.getFirst();
            for(int i = 1 ; i < selectors.size() ; i++)
                req += " AND" + selectors.get(i);   // Assembler chaque condition

            try(PreparedStatement cmd = c.prepareStatement(req)) {
                ResultSet rs = cmd.executeQuery();

                // Chargement de chaque exemplaire de la requête
                while(rs.next()) {
                    Exemplaire e = new Exemplaire();
                    e.setId(rs.getInt("id"));
                    e.setPrix(rs.getDouble("prix"));

                    result.add(e);
                }
            }
        }

        return result;
    }
}
