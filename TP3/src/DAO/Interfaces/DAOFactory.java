package DAO.Interfaces;

public interface DAOFactory {
    abstract LivreDAO getLivreDAO();
    abstract PersonneDAO getPersonneDAO();
    abstract ExemplaireDAO getExemplaireDAO(); 
}
