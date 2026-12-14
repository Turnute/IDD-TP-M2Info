package DAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import DAO.Interfaces.LivreDAO;
import Metier.Exemplaire;
import Metier.Livre;
import Metier.Personne;

public class OracleLivreDAO implements LivreDAO {
	private OracleDAOFactory _factory;

    public OracleLivreDAO(OracleDAOFactory factory) { _factory = factory; }

	// Supprime les exemplaires qui ne sont plus associés au livre
	private void cleanLivreEx(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String reqDelete = "DELETE FROM Exemplaire WHERE duLivre = ?";

		// Ignorer ceux de la liste du livre
		for (Exemplaire e : livre.getExemplaires()) {
			reqDelete += " AND ID != ?";
		}

		PreparedStatement cmdDelete = c.prepareStatement(reqDelete);
		cmdDelete.setInt(1, livre.getISBN());
		for (int i = 0 ; i < livre.getExemplaires().size() ; i++) {
			cmdDelete.setInt(i+2, livre.getExemplaires().get(i).getId());
		}
		cmdDelete.executeUpdate();
		cmdDelete.close();
	}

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

		// Insérer les exemplaires associés au livre
		if(!livre.getExemplaires().isEmpty()) {
			OracleExemplaireDAO exemplaireDAO = (OracleExemplaireDAO) _factory.getExemplaireDAO();
			for (Exemplaire e : livre.getExemplaires()) {
				e.setDuLivre(livre);
				exemplaireDAO.insertExemplaire(e);
			}
		}

		return true;
	}

	@Override
	public boolean updateLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Livre SET Titre = ? WHERE ISBN = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setString(1, livre.getTitre());
		cmd.setInt(2, livre.getISBN());

		// Mettre à jour les exemplaires associés au livre
		if(!livre.getExemplaires().isEmpty()) {
			OracleExemplaireDAO exemplaireDAO = (OracleExemplaireDAO) _factory.getExemplaireDAO();
			for (Exemplaire e : livre.getExemplaires()) {
				e.setDuLivre(livre);
				
				// Insertion ou update selon si l'exemplaire a déjà été chargé ou non
				if(e.getId() == null)
					exemplaireDAO.insertExemplaire(e);
				else exemplaireDAO.updateExemplaire(e);
			}
		}
		cleanLivreEx(livre);

		return cmd.executeUpdate() == 1;
	}

	@Override
	public boolean deleteLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Livre WHERE ISBN = ?";
		PreparedStatement cmd = c.prepareStatement(request);

		cmd.setInt(1, livre.getISBN());

		// Supprimer les exemplaires référençant le livre
		_factory.getExemplaireDAO().deleteFromLivre(livre.getISBN());

		return cmd.executeUpdate() == 1;
	}

	@Override
	public Livre loadLivre(Integer isbn) throws SQLException {
		Connection c = _factory.getConnection();
        Statement cmd = c.createStatement();

		// Requête : récupère le livre et tous ses exemplaires
		String req = "SELECT L.*, E.ID AS IDExemplaire, E.Prix, P.ID AS IDPersonne, P.Nom, P.Prenom "
				+ "FROM Livre L "
				+ "LEFT JOIN Exemplaire E ON L.ISBN = E.DULIVRE "
				+ "LEFT JOIN Personne P ON E.Emprunteur = P.ID "
				+ "WHERE L.ISBN = " + isbn;
        ResultSet rs = cmd.executeQuery(req);

		// Si le livre n'existe pas
		if(!rs.next())
			return null;

		// Charge d'abord ce qu'on connait du livre
		Livre l = new Livre();
		l.setISBN(isbn);
		l.setTitre(rs.getString("titre"));

		// Boucle des exemplaires : tant qu'il reste une ligne à vérifier, rs.next() = true.
		// On arrivera forcément à faux en fin de requête.
		do {
			// Si l'exemplaire existe
			if (rs.getObject("IDExemplaire") != null) {
				// Charge l'exemplaire
				Exemplaire e = new Exemplaire();
				e.setId(rs.getInt("IDExemplaire"));
				e.setPrix(rs.getDouble("Prix"));
				e.setDuLivre(l);

				// Si l'emprunteur existe
				if(rs.getObject("IDPersonne") != null) {
					// Charge la personne
					Personne p = new Personne();
					p.setId(rs.getInt("IDPersonne"));
					p.setNom(rs.getString("Nom"));
					p.setPrenom(rs.getString("Prenom"));

					e.setEmprunteur(p);
					p.addExemplaireEmprunte(e);
				}

				l.addExemplaire(e);	// Insertion dans les exemplaires du livre
			}
		} while(rs.next());

		return l;
	}

	@Override
	// B-11 : Renvoie une liste de livres selon un critère
	public List<Livre> findLivres(Livre livre) throws SQLException {
		List<Livre> result = new ArrayList<>();
        Connection c = _factory.getConnection();
        String req;

		// Assembler la requête selon les champs renseignés
		List<String> selectors = new ArrayList<>();
        if(livre.getISBN() != null)
            selectors.add(" ISBN = " + livre.getISBN());
        if(livre.getTitre() != null)
			selectors.add(" Titre = '" + livre.getTitre() + "'");

        if(!selectors.isEmpty()) {
            req = "SELECT * FROM Livre WHERE";
            req += selectors.getFirst();
            for(int i = 1 ; i < selectors.size() ; i++)
                req += " AND" + selectors.get(i);   // Assembler chaque condition

            PreparedStatement cmd = c.prepareStatement(req);
            ResultSet rs = cmd.executeQuery();

            // Chargement de chaque Livre de la requête
            while(rs.next())
                result.add(loadLivre(rs.getInt("ISBN")));	// Permet de charger les livres avec leurs exemplaires, plus lourd en requêtes SQL que du lazy loading
        }

		return result;
	}

	@Override
	// B13 : Renvoie une liste de livre selon une condition SQL
	public List<Livre> findLivres(String conditions) throws SQLException {
		List<Livre> result = new ArrayList<>();
		Connection c = _factory.getConnection();
		String req = "SELECT * FROM Livre WHERE " + conditions;
		PreparedStatement cmd = c.prepareStatement(req);
		ResultSet rs = cmd.executeQuery();

		while(rs.next())
			result.add(loadLivre(rs.getInt("ISBN")));

		rs.close();
		cmd.close();

		return result;
	}
}
