package TP3.A_ObjetMetier;

public class Exemplaire {
    // ATTRIBUTS
    private Integer _id;
    private Integer _prix;
    private Livre _duLivre;
    private Personne _emprunteur;

    // GETTERS & SETTERS
    public Integer getId() { return _id; }
    public void setId(Integer id) { _id = id; }
    public Integer getPrix() { return _prix; }
    public void setPrix(Integer prix) { _prix = prix; }
    public Livre getDuLivre() { return _duLivre; }
    public void setDuLivre(Livre duLivre) { _duLivre = duLivre; }
    public Personne getEmprunteur() { return _emprunteur; }
    public void setEmprunteur(Personne emprunteur) { _emprunteur = emprunteur; }

    // METHODES    
    public String toString() { return "" + _id + " - " + _prix + " - " + _duLivre + " - " + _emprunteur; }
}
