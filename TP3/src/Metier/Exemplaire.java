package Metier;

public class Exemplaire {
    // ATTRIBUTS
    private Integer _id;
    private Double _prix;
    private Livre _duLivre;         // Stocke un objet Livre pour cet exemplaire (foreign key)
    private Personne _emprunteur;   // Stocke un objet Personne pour cet exemplaire (foreign key)

    // GETTERS & SETTERS
    public Integer getId() { return _id; }
    public void setId(Integer id) { _id = id; }
    public Double getPrix() { return _prix; }
    public void setPrix(Double prix) { _prix = prix; }
    public Livre getDuLivre() { return _duLivre; }
    public void setDuLivre(Livre duLivre) { _duLivre = duLivre; }
    public Personne getEmprunteur() { return _emprunteur; }
    public void setEmprunteur(Personne emprunteur) { _emprunteur = emprunteur; }

    // METHODES    
    public String toString() { return "" + _id + " - " + _prix + " - " + _duLivre + " - " + _emprunteur; }
}
