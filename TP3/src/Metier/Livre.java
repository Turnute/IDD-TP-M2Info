package Metier;

import java.util.ArrayList;
import java.util.List;

public class Livre {
    // ATTRIBUTS
    private Integer _ISBN;
    private String _titre;
    private List<Exemplaire> _exemplaires = new ArrayList<>();  // Liste d'exemplaires existants pour ce livre
    
    // GETTERS & SETTERS
    public Integer getISBN() { return _ISBN; }
    public void setISBN(Integer ISBN) { _ISBN = ISBN; }
    public String getTitre() { return _titre; }
    public void setTitre(String titre) { _titre = titre; }
    public List<Exemplaire> getExemplaires() { return _exemplaires; }
    public void setExemplaires(List<Exemplaire> exemplaires) { _exemplaires = exemplaires; }

    // METHODES
    public void addExemplaire(Exemplaire e) { _exemplaires.add(e); }
    public void removeExemplaire(Exemplaire e) { _exemplaires.remove(e); }
    public String toString() { return "" + _ISBN + " - " + _titre; }
}
