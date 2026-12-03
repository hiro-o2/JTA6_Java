package objets;

public class Protection extends Objets {
    int resistance; // Nombre d'attaques que la protection peut attenuer avant de se briser 
    int niveau; // Niveau de protection (1 à 5)

    public Protection(String nom, double prix, int resistance, int niveau) {// Constructeur de la classe Protection
        super(nom, prix); // Appel du constructeur de la classe parente Objets
        this.resistance = resistance; // Initialisation de la résistance de la protection
        this.niveau = niveau; // Initialisation du niveau de protection
    }

    public int getResistance() { //Getter resistance
        return resistance;
    }

    public void setResistance(int resistance) {// Setter resistance
        this.resistance = resistance;
    }

    public int getNiveau() { // Getter niveau
        return niveau;
    }

    public void setNiveau(int niveau) { // Setter niveau
        this.niveau = niveau;
    }

    @Override
    public String toString() { 
        return super.toString() + ", Résistance: " + resistance;
    }
}