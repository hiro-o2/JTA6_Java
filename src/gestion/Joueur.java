package gestion;

import java.util.List;

import objets.Objets;
import personnages.Personnage_Joueur;

public class Joueur {
    private final Personnage_Joueur brandon;
    private final Personnage_Joueur maria;
    private Personnage_Joueur personnageActif;
    private final List<Objets> inventaireCommun;
    private int argent;

    public Joueur(Personnage_Joueur brandon, Personnage_Joueur maria,
            Personnage_Joueur personnageActif, List<Objets> inventaireCommun, int argent) {
        this.brandon = brandon;
        this.maria = maria;
        this.personnageActif = personnageActif;
        this.inventaireCommun = inventaireCommun;
        this.argent = argent;
    }

    /** Bascule vers l'autre personnage jouable. */
    public void changerPersonnage() {
        if (this.personnageActif == this.brandon) {
            this.personnageActif = this.maria;
        } else {
            this.personnageActif = this.brandon;
        }
    }

    public Personnage_Joueur getPersonnageActif() {
        return this.personnageActif;
    }

    public void gagnerArgent(int montant) {
        if (montant > 0) {
            this.argent += montant;
        }
    }

    public boolean depenserArgent(int montant) {
        if (montant <= 0 || montant > this.argent) {
            return false;
        }
        this.argent -= montant;
        return true;
    }

    public boolean estVaincu() {
        return !this.brandon.estVivant() && !this.maria.estVivant();
    }
}
