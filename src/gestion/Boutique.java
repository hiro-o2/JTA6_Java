package gestion;
import java.util.List;
import objets.Objets;
import personnages.Personnage_Joueur;
public class Boutique {
    private List<Objets> objetsDisponibles; // Liste des objets disponibles à la vente
    private String nom; // Nom de la boutique

    public Boutique(String nom, List<Objets> objetsDisponibles) {
        this.nom = nom;
        this.objetsDisponibles = objetsDisponibles;
    }

    public List<Objets> getObjetsDisponibles() {
        return objetsDisponibles;
    }

    public void acheterObjet(Personnage_Joueur personnage, Objets objet) {
        if (objetsDisponibles.contains(objet)) {
            double solde = personnage.getArgent();
            double prix = objet.getPrix();
            if (solde >= prix) {
                personnage.depenserArgent(prix);
                personnage.getInventaire().add(objet);
                System.out.println(personnage.nom + " a acheté " + objet.getNom() + " pour " + prix + " pièces d'or.");
            } else {
                System.out.println(personnage.nom + " n'a pas assez d'argent pour acheter " + objet.getNom() + ".");
            }
        } else {
            System.out.println(objet.getNom() + " n'est pas disponible dans la boutique.");
        }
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
        for (Objets objet : objetsDisponibles) {
            sb.append(objet.toString()).append("\n");
        }
        return sb.toString();
    }
    
}