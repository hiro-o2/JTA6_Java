package gestion;

/**
 * Canal de communication avec un joueur : console en solo, socket en réseau.
 * La logique de jeu n'utilise que cette interface, jamais System.in / System.out.
 */
public interface Entree_Sortie {

    /** Affiche un texte (éventuellement sur plusieurs lignes). */
    void afficher(String texte);

    /** Demande un entier compris entre min et max (inclus), en répétant tant que la saisie est invalide. */
    int demanderEntier(int min, int max);
}
