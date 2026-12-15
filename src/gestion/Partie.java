package gestion;

import gameplay.Exploration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import objets.Arme;
import objets.Objets;
import objets.Protection;
import objets.Soins;
import objets.Vehicule;
import personnages.Personnage_Joueur;

/**
 * Une partie de Slice City pour deux joueurs : le joueur 1 incarne Brandon, le joueur 2 Maria.
 * En solo, les deux joueurs partagent le même canal (la console).
 *
 * Hors combat, les joueurs jouent chacun leur tour. Un tour se termine en explorant
 * ou en choisissant « Terminer le tour » ; la boutique, le téléphone, l'inventaire
 * et le statut ne consomment pas le tour.
 */
public class Partie {

    private final Personnage_Joueur brandon;
    private final Personnage_Joueur maria;
    private final List<Personnage_Joueur> equipe;
    private final Map<Personnage_Joueur, Entree_Sortie> canaux = new HashMap<>();
    private final Entree_Sortie tous;
    private final Joueur joueur;
    private final Boutique boutique;
    private final Telephone telephone;
    private final Exploration exploration;
    private boolean enJeu = true;

    public Partie(Entree_Sortie ioBrandon, Entree_Sortie ioMaria) {
        brandon = new Personnage_Joueur("Brandon", 100, new Arme("Pistolet", 0, 20), 1,
                500, new Protection("Gilet pare-balles", 0, 10, 3), new ArrayList<>(), 10, 5, 0);
        maria = new Personnage_Joueur("Maria", 90, new Arme("Couteau", 0, 12), 1,
                300, null, new ArrayList<>(), 8, 8, 0);
        equipe = Arrays.asList(brandon, maria);
        canaux.put(brandon, ioBrandon);
        canaux.put(maria, ioMaria);

        List<Entree_Sortie> distincts = new ArrayList<>();
        distincts.add(ioBrandon);
        if (ioMaria != ioBrandon) {
            distincts.add(ioMaria);
        }
        tous = new Diffusion(distincts);

        List<Objets> catalogueBoutique = new ArrayList<>(Arrays.asList(
                new Vehicule("Berline", 400, 120),
                new Arme("Fusil à pompe", 350, 35),
                new Arme("Machette", 120, 18),
                new Protection("Gilet lourd", 250, 15, 4),
                new Soins("Trousse de soins", 40, 30)));
        List<Objets> catalogueAmazon = new ArrayList<>(Arrays.asList(
                new Soins("Kit de premiers secours", 60, 50),
                new Protection("Gilet léger", 150, 8, 2),
                new Arme("Batte renforcée", 90, 16)));
        List<Objets> butin = new ArrayList<>(Arrays.asList(
                new Soins("Bandage", 15, 15),
                new Arme("Pied-de-biche", 40, 14),
                new Protection("Veste en cuir", 60, 6, 1)));

        boutique = new Boutique("Slice Armurerie", catalogueBoutique);
        telephone = new Telephone(new Boutique("Amazon", catalogueAmazon));
        joueur = new Joueur(brandon, maria, brandon, new ArrayList<>(), 0);
        exploration = new Exploration(equipe, butin);
    }

    /** Boucle de jeu : les joueurs alternent jusqu'à la défaite de l'équipe ou un départ. */
    public void lancer() {
        tous.afficher("=== SLICE CITY ===");
        tous.afficher("Brandon et Maria doivent survivre. Il vous faut un véhicule pour explorer.");
        int rang = 0;
        while (enJeu && !joueur.estVaincu()) {
            Personnage_Joueur p = equipe.get(rang % equipe.size());
            rang++;
            if (!p.estVivant()) {
                tous.afficher(p.getNom() + " est à terre : son tour est passé.");
                continue;
            }
            tourDe(p);
        }
        if (joueur.estVaincu()) {
            tous.afficher("GAME OVER : Brandon et Maria sont tombés.");
        }
        tous.afficher("Merci d'avoir joué !");
    }

    private void tourDe(Personnage_Joueur p) {
        Entree_Sortie io = canaux.get(p);
        tous.afficher("\n>>> Au tour de " + p.getNom() + " <<<");
        boolean finTour = false;
        while (enJeu && !finTour) {
            io.afficher("\n=== Menu (" + p.getNom() + " | PV " + p.getPointsDeVie()
                    + " | " + p.getArgent() + " $ | niv. " + p.getNiveau() + ") ===");
            io.afficher("1. Explorer Slice City\n2. Boutique\n3. Téléphone (Amazon)\n"
                    + "4. Inventaire / s'équiper\n5. Statut de l'équipe\n6. Terminer le tour\n0. Quitter");
            switch (io.demanderEntier(0, 6)) {
                case 1:
                    if (!exploration.peutSeDeplacer()) {
                        io.afficher("Vous avez besoin d'un véhicule pour vous déplacer.");
                    } else {
                        finTour = true;
                        if (!exploration.seDeplacer(p, tous, canaux)) {
                            enJeu = false;
                        }
                    }
                    break;
                case 2:
                    menuBoutique(io, p);
                    break;
                case 3:
                    menuTelephone(io, p);
                    break;
                case 4:
                    menuInventaire(io, p);
                    break;
                case 5:
                    for (Personnage_Joueur membre : equipe) {
                        io.afficher(membre.toString());
                    }
                    break;
                case 6:
                    finTour = true;
                    break;
                default:
                    tous.afficher(p.getNom() + " quitte la partie.");
                    enJeu = false;
                    break;
            }
        }
    }

    private void menuBoutique(Entree_Sortie io, Personnage_Joueur p) {
        while (true) {
            io.afficher("\n" + boutique + "Argent : " + p.getArgent() + " $");
            io.afficher("Numéro à acheter, -1 pour revendre, 0 pour sortir.");
            int n = io.demanderEntier(-1, boutique.getObjetsDisponibles().size());
            if (n == 0) {
                return;
            }
            if (n == -1) {
                revendre(io, p);
            } else {
                boutique.acheterObjet(p, n - 1, io);
            }
        }
    }

    private void revendre(Entree_Sortie io, Personnage_Joueur p) {
        List<Objets> inv = p.getInventaire();
        if (inv.isEmpty()) {
            io.afficher("Inventaire vide.");
            return;
        }
        afficherInventaire(io, inv);
        io.afficher("Numéro à revendre (0 pour annuler) :");
        int n = io.demanderEntier(0, inv.size());
        if (n > 0) {
            boutique.racheterObjet(p, inv.get(n - 1), io);
        }
    }

    private void menuTelephone(Entree_Sortie io, Personnage_Joueur p) {
        while (true) {
            telephone.consulterCatalogue(io);
            io.afficher("Argent : " + p.getArgent() + " $\nNuméro à commander, 0 pour sortir.");
            int n = io.demanderEntier(0, telephone.getAmazon().getObjetsDisponibles().size());
            if (n == 0) {
                return;
            }
            telephone.commander(p, n, io);
        }
    }

    private void menuInventaire(Entree_Sortie io, Personnage_Joueur p) {
        List<Objets> inv = p.getInventaire();
        io.afficher("Arme : " + p.getArme() + "\nProtection : " + p.getProtection());
        if (inv.isEmpty()) {
            io.afficher("Inventaire vide.");
            return;
        }
        afficherInventaire(io, inv);
        io.afficher("Numéro à utiliser/équiper (0 pour annuler) :");
        int n = io.demanderEntier(0, inv.size());
        if (n == 0) {
            return;
        }
        Objets o = inv.get(n - 1);
        if (o instanceof Arme) {
            p.equiperArme((Arme) o);
            io.afficher(p.getNom() + " s'équipe de " + o.getNom() + ".");
        } else if (o instanceof Protection) {
            p.equiperProtection((Protection) o);
            io.afficher(p.getNom() + " enfile " + o.getNom() + ".");
        } else if (o instanceof Soins) {
            p.seSoigner((Soins) o);
            inv.remove(o);
            io.afficher(p.getNom() + " se soigne : PV " + p.getPointsDeVie() + ".");
        } else {
            io.afficher(o.getNom() + " ne peut pas être utilisé ainsi.");
        }
    }

    private void afficherInventaire(Entree_Sortie io, List<Objets> inv) {
        for (int i = 0; i < inv.size(); i++) {
            io.afficher((i + 1) + ". " + inv.get(i));
        }
    }

    /** Canal qui envoie tout texte à tous les joueurs (les saisies ne passent jamais par lui). */
    private static class Diffusion implements Entree_Sortie {
        private final List<Entree_Sortie> destinataires;

        Diffusion(List<Entree_Sortie> destinataires) {
            this.destinataires = destinataires;
        }

        @Override
        public void afficher(String texte) {
            for (Entree_Sortie io : destinataires) {
                io.afficher(texte);
            }
        }

        @Override
        public int demanderEntier(int min, int max) {
            throw new UnsupportedOperationException("Une saisie s'adresse toujours à un joueur précis.");
        }
    }
}
