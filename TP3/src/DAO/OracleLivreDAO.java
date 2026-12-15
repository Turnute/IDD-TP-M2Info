package DAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
		String req = "DELETE FROM Exemplaire WHERE duLivre = ?";

		// Ignorer ceux de la liste du livre
		for (Exemplaire e : livre.getExemplaires()) {
			req += " AND ID != ?";
		}

		try(PreparedStatement cmd = c.prepareStatement(req)) {
			cmd.setInt(1, livre.getISBN());
			for (int i = 0 ; i < livre.getExemplaires().size() ; i++) {
				cmd.setInt(i+2, livre.getExemplaires().get(i).getId());
			}
			cmd.executeUpdate();
		}
	}

    @Override 
    public boolean insertLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "INSERT INTO Livre (ISBN, titre) VALUES (SEQ_Livre.NEXTVAL, ?)";

		try(PreparedStatement cmd = c.prepareStatement(request, new String[]{"ISBN"})) {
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
		}

		return true;
	}

	@Override
	public boolean updateLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "UPDATE Livre SET Titre = ? WHERE ISBN = ?";

		boolean result = false;
		
		try(PreparedStatement cmd = c.prepareStatement(request)) {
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

			result = cmd.executeUpdate() == 1;
		}

		return result;
	}

	@Override
	public boolean deleteLivre(Livre livre) throws SQLException {
		Connection c = _factory.getConnection();
		String request = "DELETE FROM Livre WHERE ISBN = ?";

		boolean result = false;
		
		try (PreparedStatement cmd = c.prepareStatement(request)) {
			cmd.setInt(1, livre.getISBN());

			// Supprimer les exemplaires référençant le livre
			_factory.getExemplaireDAO().deleteFromLivre(livre.getISBN());

			result = cmd.executeUpdate() == 1;
		}

		return result;
	}

	@Override
	public Livre loadLivre(Integer isbn) throws SQLException {
		Livre l = new Livre();
		Connection c = _factory.getConnection();

		// Requête : récupère le livre et tous ses exemplaires
		String req = "SELECT L.*, E.ID AS IDExemplaire, E.Prix, P.ID AS IDPersonne, P.Nom, P.Prenom "
				+ "FROM Livre L "
				+ "LEFT JOIN Exemplaire E ON L.ISBN = E.DULIVRE "
				+ "LEFT JOIN Personne P ON E.Emprunteur = P.ID "
				+ "WHERE L.ISBN = ?";

		try(PreparedStatement cmd = c.prepareStatement(req)) {
			cmd.setInt(1, isbn);
			ResultSet rs = cmd.executeQuery();

			// Si le livre n'existe pas
			if(!rs.next())
				return null;

			// Charge d'abord ce qu'on connait du livre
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
		}

		return l;
	}

	@Override
	// B-11 : Renvoie une liste de livres selon un critère
	// Chargement complet des livres avec leurs exemplaires
	public List<Livre> findLivres(Livre livre) throws SQLException {
		List<Livre> result = new ArrayList<>();
        Connection c = _factory.getConnection();
        String req;

		// Assembler la requête selon les champs renseignés
		List<String> selectors = new ArrayList<>();
		List<Object> params = new ArrayList<>();
        if(livre.getISBN() != null) {
			selectors.add(" ISBN = ?");
			params.add(livre.getISBN());
		}
        if(livre.getTitre() != null) {
			selectors.add(" Titre = ?");
			params.add(livre.getTitre());
		}

        if(!selectors.isEmpty()) {
            req = "SELECT * FROM Livre WHERE" + String.join(" AND", selectors);  // Assembler chaque condition

            try(PreparedStatement cmd = c.prepareStatement(req)) {
				// Remplir les ? avec les params enregistrés
				for(int i = 0 ; i < params.size() ; i++)
					cmd.setObject(i+1, params.get(i));

				ResultSet rs = cmd.executeQuery();

				// Chargement de chaque Livre de la requête
				while(rs.next())
					result.add(loadLivre(rs.getInt("ISBN")));	// Permet de charger les livres avec leurs exemplaires, plus lourd en requêtes SQL que du lazy loading
			}
        }

		return result;
	}

	@Override
	// B13 : Renvoie une liste de livre selon une condition SQL
	public List<Livre> findLivres(String conditions) throws SQLException {
		List<Livre> result = new ArrayList<>();
		Connection c = _factory.getConnection();
		String req = "SELECT * FROM Livre WHERE " + conditions;

		try(PreparedStatement cmd = c.prepareStatement(req)) {
			ResultSet rs = cmd.executeQuery();

			while(rs.next())
				result.add(loadLivre(rs.getInt("ISBN")));
		}

		return result;
	}
}
