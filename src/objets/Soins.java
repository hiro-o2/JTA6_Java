package objets;

public class Soins extends Objets {
    int soin; // Quantité de soins que l'objet peut fournir

    public Soins(String nom, double prix, int soin) { // Constructeur de la classe Soins
        super(nom, prix); // Appel du constructeur de la classe parente Objets
        this.soin = soin; // Initialisation de la quantité de soins
    }

    public int getSoin() { // Getter soin
        return soin;
    }

    public void setSoin(int soin) { // Setter soin
        this.soin = soin;
    }

    @Override
    public String toString() {
        return super.toString() + ", Soin: " + soin;
    }
}