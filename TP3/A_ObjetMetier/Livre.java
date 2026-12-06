package TP3.A_ObjetMetier;

import java.util.List;

class Livre {
    // ATTRIBUTS
    private Integer _ISBN;
    private String _titre;
    private List<Exemplaire> _exemplaires;
    
    // GETTERS & SETTERS
    public Integer getISBN() { return _ISBN; }
    public void setISBN(Integer ISBN) { _ISBN = ISBN; }
    public String getTitre() { return _titre; }
    public void setTitre(String titre) { _titre = titre; }

    // METHODES
    public void addExemplaire(Exemplaire e) { _exemplaires.add(e); }
    public void removeExemplaire(Exemplaire e) { _exemplaires.remove(e); }
    public String toString() { return "" + _ISBN + " - " + _titre; }
}
