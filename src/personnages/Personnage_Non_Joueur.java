package personnages;
import java.util.List;
import objets.*;
public class Personnage_Non_Joueur extends Personnages{
    public String categorie;
    public int recompense_xp;
    public Personnage_Non_Joueur(String nom, int points_de_vie, Arme arme, int niveau, double argent, Protection protection, List<Objets> inventaire, String categorie, int recompense_xp){
        super(nom, points_de_vie, arme, niveau, argent, protection, inventaire);
        this.categorie = categorie;
        this.recompense_xp = recompense_xp;
    }
    public void setCategorie(String valeur){
        this.categorie = valeur;
    }
    public String getCategorie(){
        return this.categorie;
    }
    public void setRecompenseXP(int valeur){
        this.recompense_xp = valeur;
    }
    public int getRecompenseXP(){
        return this.recompense_xp;
    }
    @Override
    public String toString(){
        return super.toString()+", Categorie :"+categorie+", Recompense xp : "+recompense_xp;
    }
}