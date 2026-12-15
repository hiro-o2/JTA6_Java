package gestion;

import objets.Objets;
import personnages.Personnage_Joueur;

/**
 * Téléphone du joueur : permet d'acheter sur Amazon (une Boutique en ligne)
 * sans se déplacer. Les objets commandés sont livrés directement dans l'inventaire.
 */
public class Telephone {
    private final Boutique amazon;

    public Telephone(Boutique amazon) {
        this.amazon = amazon;
    }

    public Boutique getAmazon() {
        return amazon;
    }

    public void consulterCatalogue(Entree_Sortie io) {
        io.afficher("[Téléphone] Application Amazon");
        io.afficher(amazon.toString());
    }

    /** Commande un objet du catalogue ; retourne true si la commande est passée. */
    public boolean commander(Personnage_Joueur acheteur, Objets objet, Entree_Sortie io) {
        boolean ok = amazon.acheterObjet(acheteur, objet, io);
        if (ok) {
            io.afficher("[Téléphone] Commande livrée : " + objet.getNom() + ".");
        }
        return ok;
    }

    /** Commande par numéro d'affichage du catalogue (1 = premier objet). */
    public boolean commander(Personnage_Joueur acheteur, int numero, Entree_Sortie io) {
        if (numero < 1 || numero > amazon.getObjetsDisponibles().size()) {
            io.afficher("[Téléphone] Numéro d'objet invalide.");
            return false;
        }
        return commander(acheteur, amazon.getObjetsDisponibles().get(numero - 1), io);
    }
}
