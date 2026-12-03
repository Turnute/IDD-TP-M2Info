package TP3.A_ObjetMetier;

class Livre {
    // ATTRIBUTS
    private Integer _ISBN;
    private String _titre;
    
    // GETTERS & SETTERS
    public Integer getISBN() { return _ISBN; }
    public void setISBN(Integer ISBN) { _ISBN = ISBN; }
    public String getTitre() { return _titre; }
    public void setTitre(String titre) { _titre = titre; }

    // METHODES
    public String toString() { return "" + _ISBN + " - " + _titre; }
}
