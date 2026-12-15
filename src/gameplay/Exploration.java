package gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import gestion.Entree_Sortie;
import objets.Arme;
import objets.Objets;
import objets.Protection;
import objets.Soins;
import objets.Vehicule;
import personnages.Personnage_Joueur;
import personnages.Personnage_Non_Joueur;

/**
 * Déplacements dans Slice City : génère un lieu aléatoire (voiture, cache
 * ou ennemis) et permet de le résoudre. Un véhicule est nécessaire pour se déplacer.
 */
public class Exploration {

    private static final String[] NOMS_LIEUX = {
        "Le port", "Le parking souterrain", "Downtown", "La zone industrielle",
        "Le parc de Slice City", "Les quais", "La banlieue nord"
    };

    private final List<Personnage_Joueur> equipe;
    private final List<Objets> butinPossible;
    private final Random random;

    public Exploration(List<Personnage_Joueur> equipe, List<Objets> butinPossible, Random random) {
        this.equipe = equipe;
        this.butinPossible = (butinPossible != null) ? butinPossible : new ArrayList<>();
        this.random = (random != null) ? random : new Random();
    }

    public Exploration(List<Personnage_Joueur> equipe, List<Objets> butinPossible) {
        this(equipe, butinPossible, null);
    }

    /** Le déplacement est possible uniquement si un membre de l'équipe possède un véhicule. */
    public boolean peutSeDeplacer() {
        for (Personnage_Joueur p : equipe) {
            for (Objets o : p.getInventaire()) {
                if (o instanceof Vehicule) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Génère un lieu aléatoire : 1/3 voiture, 1/3 cache, 1/3 ennemis. */
    public Lieu genererLieu() {
        String nom = NOMS_LIEUX[random.nextInt(NOMS_LIEUX.length)];
        switch (random.nextInt(3)) {
            case 0:
                return Lieu.avecVoiture(nom, new Vehicule("Voiture abandonnée", 0, 80 + random.nextInt(60)));
            case 1:
                return Lieu.avecCache(nom, genererCache());
            default:
                return Lieu.avecEnnemis(nom, genererEnnemis());
        }
    }

    private List<Objets> genererCache() {
        List<Objets> cache = new ArrayList<>();
        cache.add(new Soins("Trousse de soins", 30, 20 + random.nextInt(21)));
        if (!butinPossible.isEmpty()) {
            cache.add(butinPossible.get(random.nextInt(butinPossible.size())));
        }
        return cache;
    }

    private List<Personnage_Non_Joueur> genererEnnemis() {
        List<Personnage_Non_Joueur> liste = new ArrayList<>();
        int nombre = 1 + random.nextInt(2);
        for (int i = 0; i < nombre; i++) {
            switch (random.nextInt(3)) {
                case 0: // Gang : attaque importante
                    liste.add(new Personnage_Non_Joueur("Membre de gang", 40, new Arme("Batte", 0, 15), 1,
                            50, null, new ArrayList<>(), "Gang", 40));
                    break;
                case 1: // Policier : défense importante
                    liste.add(new Personnage_Non_Joueur("Policier", 50, new Arme("Matraque", 0, 8), 1,
                            40, new Protection("Gilet de police", 0, 10, 3), new ArrayList<>(), "Policier", 50));
                    break;
                default: // Animal sauvage : défense faible
                    liste.add(new Personnage_Non_Joueur("Chien errant", 25, new Arme("Crocs", 0, 10), 1,
                            0, null, new ArrayList<>(), "Animal sauvage", 20));
                    break;
            }
        }
        return liste;
    }

    /**
     * Se déplace vers un nouveau lieu et le résout.
     * @return false si le déplacement est impossible ou si l'équipe est vaincue, true sinon.
     */
    public boolean seDeplacer(Personnage_Joueur actif, Entree_Sortie tous,
                              Map<Personnage_Joueur, Entree_Sortie> canaux) {
        if (!peutSeDeplacer()) {
            tous.afficher("Vous avez besoin d'un véhicule pour vous déplacer.");
            return true;
        }
        Lieu lieu = genererLieu();
        tous.afficher("Vous arrivez : " + lieu);
        return resoudre(lieu, actif, tous, canaux);
    }

    /** Résout l'événement du lieu. Retourne false uniquement en cas de défaite au combat. */
    public boolean resoudre(Lieu lieu, Personnage_Joueur actif, Entree_Sortie tous,
                            Map<Personnage_Joueur, Entree_Sortie> canaux) {
        Personnage_Joueur receveur = (actif != null) ? actif : equipe.get(0);
        switch (lieu.getType()) {
            case VOITURE:
                receveur.getInventaire().add(lieu.getVehicule());
                tous.afficher(receveur.getNom() + " récupère : " + lieu.getVehicule().getNom() + ".");
                return true;
            case CACHE:
                for (Objets o : lieu.getObjets()) {
                    receveur.getInventaire().add(o);
                    tous.afficher(receveur.getNom() + " trouve : " + o.getNom() + ".");
                }
                lieu.getObjets().clear();
                return true;
            default:
                Combat combat = new Combat(equipe, receveur, lieu.getEnnemis(), butinPossible, random, tous, canaux);
                return combat.lancer() == Combat.Resultat.VICTOIRE;
        }
    }
}
