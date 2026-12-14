package gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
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
    private Personnage_Joueur actif;

    public Combat(List<Personnage_Joueur> equipe, Personnage_Joueur actif,
                  List<Personnage_Non_Joueur> ennemis, List<Objets> butinPossible, Random random) {
        if (equipe == null || equipe.isEmpty()) {
            throw new IllegalArgumentException("L'équipe ne peut pas être vide.");
        }
        this.equipe = equipe;
        this.actif = (actif != null && equipe.contains(actif)) ? actif : equipe.get(0);
        this.ennemis = ennemis;
        this.butinPossible = (butinPossible != null) ? butinPossible : new ArrayList<>();
        this.random = (random != null) ? random : new Random();
    }

    public Combat(List<Personnage_Joueur> equipe, Personnage_Joueur actif,
                  List<Personnage_Non_Joueur> ennemis) {
        this(equipe, actif, ennemis, null, null);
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
                System.out.println(actif.getNom() + " utilise " + soin.getNom()
                        + " et récupère " + soin.getSoin() + " PV (PV : " + actif.getPointsDeVie() + ").");
                return true;
            }
        }
        System.out.println(actif.getNom() + " n'a aucun médicament.");
        return false;
    }

    /** Passe la main à un autre personnage vivant de l'équipe. */
    public boolean changerPersonnage() {
        for (Personnage_Joueur p : equipe) {
            if (p != actif && p.estVivant()) {
                actif = p;
                System.out.println("Vous passez à " + actif.getNom() + ".");
                return true;
            }
        }
        System.out.println("Aucun autre personnage disponible.");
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
            System.out.println(actif.getNom() + " est à terre !");
            changerPersonnage();
        }
    }

    /** Une attaque réussit avec une probabilité donnée ; les dégâts viennent de Personnages.attaquer. */
    private void frapper(Personnages attaquant, Personnages cible, double chance) {
        if (random.nextDouble() >= chance) {
            System.out.println(attaquant.getNom() + " rate son attaque sur " + cible.getNom() + ".");
            return;
        }
        int avant = cible.getPointsDeVie();
        attaquant.attaquer(cible);
        if (cible.points_de_vie < 0) {
            cible.points_de_vie = 0;
        }
        System.out.println(attaquant.getNom() + " touche " + cible.getNom() + " : -"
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
            System.out.println(receveur.getNom() + " récupère " + e.getArgent() + " $ sur " + e.getNom() + ".");
            for (Personnage_Joueur p : equipe) {
                if (p.estVivant()) {
                    p.gagnerPointXP(e.getRecompenseXP());
                    monterDeNiveau(p);
                }
            }
            if (!butinPossible.isEmpty() && random.nextDouble() < CHANCE_BUTIN) {
                Objets objet = butinPossible.get(random.nextInt(butinPossible.size()));
                receveur.getInventaire().add(objet);
                System.out.println(e.getNom() + " laisse tomber : " + objet.getNom() + " !");
            }
        }
    }

    private void monterDeNiveau(Personnage_Joueur p) {
        while (p.getPointXP() >= p.getNiveau() * XP_PAR_NIVEAU && p.getNiveau() < 5) {
            p.niveau++;
            System.out.println(p.getNom() + " passe au niveau " + p.getNiveau() + " !");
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

    public Resultat lancer(Scanner sc) {
        System.out.println("=== COMBAT ===");
        while (!estTermine()) {
            afficherEtat();
            System.out.println("1. Attaquer\n2. Utiliser un médicament\n3. Changer de personnage");
            int choix = lireEntier(sc, 1, 3);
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
            System.out.println("Victoire !");
            distribuerRecompenses();
            return Resultat.VICTOIRE;
        }
        System.out.println("Défaite... Brandon et Maria sont à terre.");
        return Resultat.DEFAITE;
    }

    private void afficherEtat() {
        System.out.println("\n--- " + actif.getNom() + " (PV " + actif.getPointsDeVie() + ") ---");
        for (Personnage_Non_Joueur e : ennemis) {
            if (e.estVivant()) {
                System.out.println("  Ennemi : " + e.getNom() + " [" + e.getCategorie()
                        + "] PV " + e.getPointsDeVie());
            }
        }
    }

    private int lireEntier(Scanner sc, int min, int max) {
        while (true) {
            System.out.print("> ");
            String ligne = sc.nextLine().trim();
            try {
                int n = Integer.parseInt(ligne);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignore) {
                // retombe sur le message d'erreur
            }
            System.out.println("Saisie invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }
}
