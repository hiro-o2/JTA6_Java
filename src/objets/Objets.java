package objets;

public class Objets {
    String nom;
    double prix;

    public Objets(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    
    }
    
    public String toString() {
        return "Nom: " + nom + ", Prix: " + prix;
    }


}
