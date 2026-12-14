package gameplay;

import java.util.ArrayList;
import java.util.List;
import objets.Objets;
import objets.Vehicule;
import personnages.Personnage_Non_Joueur;

/**
 * Un lieu généré aléatoirement lors d'un déplacement dans Slice City.
 * Il contient soit une voiture, soit une cache d'objets, soit des ennemis.
 */
public class Lieu {

    public enum TypeLieu { VOITURE, CACHE, ENNEMIS }

    private final String nom;
    private final TypeLieu type;
    private final Vehicule vehicule;                     // renseigné si type == VOITURE
    private final List<Objets> objets;                   // renseigné si type == CACHE
    private final List<Personnage_Non_Joueur> ennemis;   // renseigné si type == ENNEMIS

    private Lieu(String nom, TypeLieu type, Vehicule vehicule, List<Objets> objets,
                 List<Personnage_Non_Joueur> ennemis) {
        this.nom = nom;
        this.type = type;
        this.vehicule = vehicule;
        this.objets = objets;
        this.ennemis = ennemis;
    }

    public static Lieu avecVoiture(String nom, Vehicule vehicule) {
        return new Lieu(nom, TypeLieu.VOITURE, vehicule, new ArrayList<>(), new ArrayList<>());
    }

    public static Lieu avecCache(String nom, List<Objets> objets) {
        return new Lieu(nom, TypeLieu.CACHE, null, new ArrayList<>(objets), new ArrayList<>());
    }

    public static Lieu avecEnnemis(String nom, List<Personnage_Non_Joueur> ennemis) {
        return new Lieu(nom, TypeLieu.ENNEMIS, null, new ArrayList<>(), new ArrayList<>(ennemis));
    }

    public String getNom() {
        return nom;
    }

    public TypeLieu getType() {
        return type;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public List<Objets> getObjets() {
        return objets;
    }

    public List<Personnage_Non_Joueur> getEnnemis() {
        return ennemis;
    }

    @Override
    public String toString() {
        switch (type) {
            case VOITURE:
                return nom + " : une voiture est garée ici (" + vehicule.getNom() + ").";
            case CACHE:
                return nom + " : une cache contenant " + objets.size() + " objet(s).";
            default:
                return nom + " : " + ennemis.size() + " ennemi(s) vous attendent !";
        }
    }
}
