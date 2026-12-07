package personnages;
import java.util.List;
import objets.*;
public class Personnage_Joueur extends Personnages{
    public int point_attaque;
    public int point_defense;
    public int point_xp;
    public Personnage_Joueur(String nom, int points_de_vie, Arme arme, int niveau, double argent, Protection protection, List<Objets> inventaire, int point_attaque, int point_defense, int point_xp){
        super(nom, points_de_vie, arme, niveau, argent, protection, inventaire);
        this.point_attaque = point_attaque;
        this.point_defense = point_defense;
        this.point_xp = point_xp;
    }
    public void setArgent(double valeur){
        this.argent = valeur;
    }
    public void gagnerArgent(double valeur){
        if (valeur > 0){
            this.argent += valeur;
        }
    }
    public void depenserArgent(double valeur){
        if (valeur > 0){
            this.argent -= valeur;
        }
    }
    public void setPointAttaque(int valeur){
        this.point_attaque = valeur;
    }
    public int getPointAttaque(){
        return this.point_attaque;
    }
    public void gagnerPointAttaque(int valeur){
        if (valeur > 0){
            this.point_attaque += valeur;
        }
    }
    public void setPointDefense(int valeur){
        this.point_defense = valeur;
    }
    public int getPointDefense(){
        return this.point_defense;
    }
    public void gagnerPointDefense(int valeur){
        if (valeur > 0){
            this.point_defense += valeur;
        }
    }
    public void setPointXP(int valeur){
        this.point_xp = valeur;
    }
    public int getPointXP(){
        return this.point_xp;
    }
    public void gagnerPointXP(int valeur){
        if (valeur > 0){
            this.point_xp += valeur;
        }
    }
    @Override 
    public String toString(){
        return super.toString()+", Points d'attaque : "+point_attaque+", Points de défense : "+point_defense+", Points d'xp : "+point_xp;
    }
}