package personnages;
import java.util.ArrayList;
import java.util.List;
import objets.*;
public abstract class Personnages {
    public String nom;
    public int points_de_vie;
    public Arme arme;
    public int niveau;
    public double argent;
    public Protection protection;
    public final List<Objets> inventaire;
    public Personnages(String nom, int points_de_vie, Arme arme, int niveau, double argent, Protection protection, List<Objets> inventaire){
        this.nom = nom;
        this.points_de_vie = points_de_vie;
        this.arme = arme;
        this.niveau = niveau;
        this.argent = argent;
        this.protection = protection;
        this.inventaire = new ArrayList<>(inventaire);
    }
    public List<Objets> getInventaire() {
        return this.inventaire;
    }
    public void attaquer(Personnages cible) {
        int degat = (this.arme != null) ? this.arme.getDegats() : 1; // 1 = à mains nues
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
        if (personnage.protection == null) {
            return 0;
        }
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
    @Override 
    public String toString() {
        return "Nom : "+nom+", Points de vie : "+points_de_vie+", Arme :"+arme+", Niveau : "+niveau+", Argent : "+argent+", Protection : "+protection+", Inventaire :"+inventaire;
    }
    public String getNom(){
        return this.nom;
    }
    public int getPointsDeVie(){
        return this.points_de_vie;
    }
    public Arme getArme(){
        return this.arme;
    }
    public int getNiveau(){
        return this.niveau;
    }
    public double getArgent(){
        return this.argent;
    }
    public Protection getProtection(){
        return this.protection;
    }
}
