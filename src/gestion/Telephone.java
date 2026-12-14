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

    public void consulterCatalogue() {
        System.out.println("[Téléphone] Application Amazon");
        System.out.println(amazon);
    }

    /** Commande un objet du catalogue ; retourne true si la commande est passée. */
    public boolean commander(Personnage_Joueur acheteur, Objets objet) {
        boolean ok = amazon.acheterObjet(acheteur, objet);
        if (ok) {
            System.out.println("[Téléphone] Commande livrée : " + objet.getNom() + ".");
        }
        return ok;
    }

    /** Commande par numéro d'affichage du catalogue (1 = premier objet). */
    public boolean commander(Personnage_Joueur acheteur, int numero) {
        if (numero < 1 || numero > amazon.getObjetsDisponibles().size()) {
            System.out.println("[Téléphone] Numéro d'objet invalide.");
            return false;
        }
        return commander(acheteur, amazon.getObjetsDisponibles().get(numero - 1));
    }
}
