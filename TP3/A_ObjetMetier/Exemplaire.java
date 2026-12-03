package TP3.A_ObjetMetier;

public class Exemplaire {
    // ATTRIBUTS
    private Integer _id;
    private Integer _prix;
    private Integer _duLivre;
    private Integer _emprunteur;

    // GETTERS & SETTERS
    public Integer getId() { return _id; }
    public void setId(Integer id) { _id = id; }
    public Integer getPrix() { return _prix; }
    public void setPrix(Integer prix) { _prix = prix; }
    public Integer getDuLivre() { return _duLivre; }
    public void setDuLivre(Integer duLivre) { _duLivre = duLivre; }
    public Integer getEmprunteur() { return _emprunteur; }
    public void setEmprunteur(Integer emprunteur) { _emprunteur = emprunteur; }

    // METHODES    
    public String toString() { return "" + _id + " - " + _prix + " - " + _duLivre + " - " + _emprunteur; }
}
