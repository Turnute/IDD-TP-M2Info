package TP3.A_ObjetMetier;

class Personne {
    // ATTRIBUTS
    private Integer _id;
    private String _nom;
    private String _prenom;

    // GETTERS & SETTERS
    public Integer getId() { return _id; }
    public void setId(Integer id) { _id = id; }
    public String getNom() { return _nom; }
    public void setNom(String nom) { _nom = nom; }
    public String getPrenom() { return _prenom; }
    public void setPrenom(String prenom) { _prenom = prenom; }

    // METHODES
    public String toString() { return "" + _id + " - " + _nom + " " + _prenom; }
}
