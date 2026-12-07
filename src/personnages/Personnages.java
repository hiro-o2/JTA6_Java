package personnages;
import java.util.ArrayList;
import java.util.List;
import objets.*;
public abstract class Personnages {
    String nom;
    int points_de_vie;
    Arme arme;
    int points_attaque;
    int points_defense;
    int niveau;
    int experience;
    double argent;
    String categorie;
    Protection protection;
    private final List<Objets> inventaire; // Ajouter un soins, armes, protections avec personnage.getInventaire().add(objet).

    public Personnages(String nom, int points_de_vie, Arme arme, int attaque, int defense, int niveau, int experience, double argent, String categorie, Protection protection, List<Objets> inventaire){
        this.nom = nom;
        this.points_de_vie = points_de_vie;
        this.arme = arme;
        this.points_attaque = attaque;
        this.points_defense = defense;
        this.niveau = niveau;
        this.experience = experience;
        this.argent = argent;
        this.categorie = categorie;
        this.protection = protection;
        this.inventaire = new ArrayList<>(inventaire);
    }

    public List<Objets> getInventaire() {
        return inventaire;
    }

    public void attaquer(Personnages cible) {
        int degat = this.arme.getDegats();
        int niveauProtection = subirDegat(cible);
        if (niveauProtection == 1){
            degat = degat * 5 / 100;
        }
        else if (niveauProtection == 2){
            degat = degat * 10 / 100;
        }
        else if (niveauProtection == 3) {
            degat = degat * 20 / 100;
        }
        else if (niveauProtection == 4){
            degat =degat * 30 / 100;
        } else if (niveauProtection == 5){
            degat = degat * 50 / 100;
        } 
        cible.points_de_vie -= degat;
    }

    public int subirDegat(Personnages personnage){
        int r = personnage.protection.getResistance();
        if (r > 0){
            personnage.protection.setResistance(r - 1);
            return personnage.protection.getNiveau();
        }
        return 0;
    }

    public void seSoigner(Soins soin){
        this.points_de_vie += soin.getSoin();
    }

    public void equiperArme(Arme arme){
        if (this.inventaire.contains(arme)){
            this.arme = arme;
        }
    }
    public void equiperProtection(Protection protection){
        if (this.inventaire.contains(protection)){
            this.protection = protection;
        }
    }

    public boolean estVivant(){
        if (this.points_de_vie > 0){
            return true;
        }
        return false;
    }
}
