package Metier;

import java.util.ArrayList;
import java.util.List;

public class Personne {
    // ATTRIBUTS
    private Integer _id;
    private String _nom;
    private String _prenom;
    private List<Exemplaire> _exemplaires  = new ArrayList<>(); // Liste d'exemplaires de livres empruntés par cette personne

    // GETTERS & SETTERS
    public Integer getId() { return _id; }
    public void setId(Integer id) { _id = id; }
    public String getNom() { return _nom; }
    public void setNom(String nom) { _nom = nom; }
    public String getPrenom() { return _prenom; }
    public void setPrenom(String prenom) { _prenom = prenom; }
    public List<Exemplaire> getExemplairesEmpruntes() { return _exemplaires; }
    public void setExemplairesEmpruntes(List<Exemplaire> exemplaires) { _exemplaires = exemplaires; }

    // METHODES
    public void addExemplaireEmprunte(Exemplaire e) { _exemplaires.add(e); }
    public void removeExemplaireEmprunte(Exemplaire e) { _exemplaires.remove(e); }
    public String toString() { return "" + _id + " - " + _nom + " " + _prenom; }
}
