package objets;

public class Arme extends Objets { // Classe Arme qui hérite de la classe Objets
    int degats;

    public Arme(String nom, double prix, int degats) { // Constructeur de la classe Arme
        super(nom, prix);
        this.degats = degats;
    }

    public int getDegats() { // Getter degats
        return degats;
    }

    public void setDegats(int degats) { // Setter degats
        this.degats = degats;
    }

    @Override
    public String toString() {
        return super.toString() + ", Dégâts: " + degats;
    }
}
