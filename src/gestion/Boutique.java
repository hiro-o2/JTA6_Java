package gestion;
import java.util.List;
import objets.Objets;
import personnages.Personnage_Joueur;

public class Boutique {
    private static final double TAUX_RACHAT = 0.5; // la boutique rachète à 50 % du prix

    private List<Objets> objetsDisponibles; // Liste des objets disponibles à la vente
    private String nom; // Nom de la boutique

    public Boutique(String nom, List<Objets> objetsDisponibles) {
        this.nom = nom;
        this.objetsDisponibles = objetsDisponibles;
    }

    public List<Objets> getObjetsDisponibles() {
        return objetsDisponibles;
    }

    /** Achète un objet du catalogue. Les messages sont envoyés à l'acheteur via io. Retourne true si l'achat a eu lieu. */
    public boolean acheterObjet(Personnage_Joueur personnage, Objets objet, Entree_Sortie io) {
        if (personnage == null || objet == null) {
            return false;
        }
        if (!objetsDisponibles.contains(objet)) {
            io.afficher(objet.getNom() + " n'est pas disponible dans la boutique.");
            return false;
        }
        double prix = objet.getPrix();
        if (personnage.getArgent() < prix) {
            io.afficher(personnage.getNom() + " n'a pas assez d'argent pour acheter " + objet.getNom() + ".");
            return false;
        }
        personnage.depenserArgent(prix);
        personnage.getInventaire().add(objet);
        io.afficher(personnage.getNom() + " a acheté " + objet.getNom() + " pour " + prix + " $.");
        return true;
    }

    /** Achète l'objet situé à l'index donné du catalogue (0 = premier). */
    public boolean acheterObjet(Personnage_Joueur personnage, int index, Entree_Sortie io) {
        if (index < 0 || index >= objetsDisponibles.size()) {
            io.afficher("Numéro d'objet invalide.");
            return false;
        }
        return acheterObjet(personnage, objetsDisponibles.get(index), io);
    }

    /** Rachète un objet (notamment de collection) de l'inventaire du joueur à 50 % de sa valeur. */
    public boolean racheterObjet(Personnage_Joueur personnage, Objets objet, Entree_Sortie io) {
        if (personnage == null || objet == null || !personnage.getInventaire().contains(objet)) {
            io.afficher("Cet objet n'est pas dans l'inventaire.");
            return false;
        }
        double montant = objet.getPrix() * TAUX_RACHAT;
        personnage.getInventaire().remove(objet);
        personnage.gagnerArgent(montant);
        io.afficher(personnage.getNom() + " revend " + objet.getNom() + " pour " + montant + " $.");
        return true;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setObjetsDisponibles(List<Objets> objetsDisponibles) {
        this.objetsDisponibles = objetsDisponibles;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Boutique: ").append(nom).append("\n");
        sb.append("Objets disponibles:\n");
        int i = 1;
        for (Objets objet : objetsDisponibles) {
            sb.append(i++).append(". ").append(objet.toString()).append("\n");
        }
        return sb.toString();
    }

}
