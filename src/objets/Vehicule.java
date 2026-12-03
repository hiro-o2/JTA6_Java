package objets;

public class Vehicule extends Objets {
    int vitesse; // Vitesse du véhicule
    public Vehicule(String nom, double prix, int vitesse) { // Constructeur de la classe Vehicule
        super(nom, prix); // Appel du constructeur de la classe parente Objets
        this.vitesse = vitesse; // Initialisation de la vitesse du véhicule
    }

    public int getVitesse() { // Getter vitesse
        return vitesse;
    }

    public void setVitesse(int vitesse) { // Setter vitesse
        this.vitesse = vitesse;
    }

    @Override
    public String toString() {
        return super.toString() + ", Vitesse: " + vitesse;
    }
}