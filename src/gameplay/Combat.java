package gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import gestion.Entree_Sortie;
import objets.Objets;
import objets.Soins;
import personnages.Personnage_Joueur;
import personnages.Personnage_Non_Joueur;
import personnages.Personnages;

/**
 * Combat au tour par tour entre l'équipe du joueur (Brandon et Maria)
 * et un ou plusieurs ennemis.
 *
 * Déroulement : tour du joueur (une action du personnage actif), puis tour
 * des ennemis (chacun attaque le personnage actif). Le combat s'arrête quand
 * tous les ennemis ou tous les personnages du joueur sont morts.
 */
public class Combat {

    public enum Resultat { VICTOIRE, DEFAITE }

    private static final double CHANCE_TOUCHER_JOUEUR = 0.80;
    private static final double CHANCE_TOUCHER_ENNEMI = 0.70;
    private static final double CHANCE_BUTIN = 0.30;
    private static final int XP_PAR_NIVEAU = 100;

    private final List<Personnage_Joueur> equipe;
    private final List<Personnage_Non_Joueur> ennemis;
    private final List<Objets> butinPossible;
    private final Random random;
    private final Entree_Sortie tous;
    private final Map<Personnage_Joueur, Entree_Sortie> canaux;
    private Personnage_Joueur actif;

    /**
     * @param tous   canal de diffusion : tout ce qui est affiché ici est vu par tous les joueurs
     * @param canaux canal propre à chaque personnage : seul son joueur y fait ses choix
     */
    public Combat(List<Personnage_Joueur> equipe, Personnage_Joueur actif,
                  List<Personnage_Non_Joueur> ennemis, List<Objets> butinPossible, Random random,
                  Entree_Sortie tous, Map<Personnage_Joueur, Entree_Sortie> canaux) {
        if (equipe == null || equipe.isEmpty()) {
            throw new IllegalArgumentException("L'équipe ne peut pas être vide.");
        }
        this.equipe = equipe;
        this.actif = (actif != null && equipe.contains(actif)) ? actif : equipe.get(0);
        this.ennemis = ennemis;
        this.butinPossible = (butinPossible != null) ? butinPossible : new ArrayList<>();
        this.random = (random != null) ? random : new Random();
        this.tous = tous;
        this.canaux = canaux;
    }

    // ------------------------------------------------------------------
    // État du combat
    // ------------------------------------------------------------------

    public Personnage_Joueur getActif() {
        return actif;
    }

    public boolean equipeVivante() {
        for (Personnage_Joueur p : equipe) {
            if (p.estVivant()) {
                return true;
            }
        }
        return false;
    }

    public boolean ennemisVivants() {
        return premierEnnemiVivant() != null;
    }

    public boolean estTermine() {
        return !equipeVivante() || !ennemisVivants();
    }

    private Personnage_Non_Joueur premierEnnemiVivant() {
        for (Personnage_Non_Joueur e : ennemis) {
            if (e.estVivant()) {
                return e;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Actions du joueur
    // ------------------------------------------------------------------

    /** Le personnage actif attaque le premier ennemi vivant. */
    public void attaquerEnnemi() {
        Personnage_Non_Joueur cible = premierEnnemiVivant();
        if (cible != null) {
            frapper(actif, cible, CHANCE_TOUCHER_JOUEUR);
        }
    }

    /** Le personnage actif utilise un médicament de son inventaire. */
    public boolean utiliserMedicament() {
        for (Objets o : actif.getInventaire()) {
            if (o instanceof Soins) {
                Soins soin = (Soins) o;
                actif.seSoigner(soin);
                actif.getInventaire().remove(o);
                tous.afficher(actif.getNom() + " utilise " + soin.getNom()
                        + " et récupère " + soin.getSoin() + " PV (PV : " + actif.getPointsDeVie() + ").");
                return true;
            }
        }
        tous.afficher(actif.getNom() + " n'a aucun médicament.");
        return false;
    }

    /** Passe la main à un autre personnage vivant de l'équipe. */
    public boolean changerPersonnage() {
        for (Personnage_Joueur p : equipe) {
            if (p != actif && p.estVivant()) {
                actif = p;
                tous.afficher("Vous passez à " + actif.getNom() + ".");
                return true;
            }
        }
        tous.afficher("Aucun autre personnage disponible.");
        return false;
    }

    // ------------------------------------------------------------------
    // Tour des ennemis
    // ------------------------------------------------------------------

    public void tourEnnemis() {
        for (Personnage_Non_Joueur e : ennemis) {
            if (!e.estVivant()) {
                continue;
            }
            if (!actif.estVivant() && !changerPersonnage()) {
                return; // toute l'équipe est à terre
            }
            frapper(e, actif, CHANCE_TOUCHER_ENNEMI);
        }
        if (!actif.estVivant()) {
            tous.afficher(actif.getNom() + " est à terre !");
            changerPersonnage();
        }
    }

    /** Une attaque réussit avec une probabilité donnée ; les dégâts viennent de Personnages.attaquer. */
    private void frapper(Personnages attaquant, Personnages cible, double chance) {
        if (random.nextDouble() >= chance) {
            tous.afficher(attaquant.getNom() + " rate son attaque sur " + cible.getNom() + ".");
            return;
        }
        int avant = cible.getPointsDeVie();
        attaquant.attaquer(cible);
        if (cible.points_de_vie < 0) {
            cible.points_de_vie = 0;
        }
        tous.afficher(attaquant.getNom() + " touche " + cible.getNom() + " : -"
                + (avant - cible.getPointsDeVie()) + " PV (reste " + cible.getPointsDeVie() + ").");
    }

    // ------------------------------------------------------------------
    // Fin de combat
    // ------------------------------------------------------------------

    /** Distribue argent, XP et éventuellement un objet aléatoire pour chaque ennemi vaincu. */
    public void distribuerRecompenses() {
        Personnage_Joueur receveur = actif.estVivant() ? actif : premierVivant();
        for (Personnage_Non_Joueur e : ennemis) {
            if (e.estVivant() || receveur == null) {
                continue;
            }
            receveur.gagnerArgent(e.getArgent());
            tous.afficher(receveur.getNom() + " récupère " + e.getArgent() + " $ sur " + e.getNom() + ".");
            for (Personnage_Joueur p : equipe) {
                if (p.estVivant()) {
                    p.gagnerPointXP(e.getRecompenseXP());
                    monterDeNiveau(p);
                }
            }
            if (!butinPossible.isEmpty() && random.nextDouble() < CHANCE_BUTIN) {
                Objets objet = butinPossible.get(random.nextInt(butinPossible.size()));
                receveur.getInventaire().add(objet);
                tous.afficher(e.getNom() + " laisse tomber : " + objet.getNom() + " !");
            }
        }
    }

    private void monterDeNiveau(Personnage_Joueur p) {
        while (p.getPointXP() >= p.getNiveau() * XP_PAR_NIVEAU && p.getNiveau() < 5) {
            p.niveau++;
            tous.afficher(p.getNom() + " passe au niveau " + p.getNiveau() + " !");
        }
    }

    private Personnage_Joueur premierVivant() {
        for (Personnage_Joueur p : equipe) {
            if (p.estVivant()) {
                return p;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Boucle interactive (saisies vérifiées)
    // ------------------------------------------------------------------

    public Resultat lancer() {
        tous.afficher("=== COMBAT ===");
        while (!estTermine()) {
            afficherEtat();
            Entree_Sortie canal = canaux.get(actif);
            canal.afficher("1. Attaquer\n2. Utiliser un médicament\n3. Changer de personnage");
            int choix = canal.demanderEntier(1, 3);
            boolean tourConsomme = true;
            switch (choix) {
                case 1: attaquerEnnemi(); break;
                case 2: tourConsomme = utiliserMedicament(); break;
                default: tourConsomme = changerPersonnage(); break;
            }
            if (!tourConsomme) {
                continue; // action impossible : le joueur rejoue
            }
            if (ennemisVivants()) {
                tourEnnemis();
            }
        }
        if (equipeVivante()) {
            tous.afficher("Victoire !");
            distribuerRecompenses();
            return Resultat.VICTOIRE;
        }
        tous.afficher("Défaite... Brandon et Maria sont à terre.");
        return Resultat.DEFAITE;
    }

    private void afficherEtat() {
        tous.afficher("\n--- Au tour de " + actif.getNom() + " (PV " + actif.getPointsDeVie() + ") ---");
        for (Personnage_Non_Joueur e : ennemis) {
            if (e.estVivant()) {
                tous.afficher("  Ennemi : " + e.getNom() + " [" + e.getCategorie()
                        + "] PV " + e.getPointsDeVie());
            }
        }
    }
}
