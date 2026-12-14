import gameplay.Exploration;
import gestion.Boutique;
import gestion.Joueur;
import gestion.Telephone;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import objets.Arme;
import objets.Objets;
import objets.Protection;
import objets.Soins;
import objets.Vehicule;
import personnages.Personnage_Joueur;

/** Point d'entrée : boucle de jeu en ligne de commande pour Slice City. */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Personnage_Joueur brandon = new Personnage_Joueur("Brandon", 100, new Arme("Pistolet", 0, 20), 1,
                500, new Protection("Gilet pare-balles", 0, 10, 3), new ArrayList<>(), 10, 5, 0);
        Personnage_Joueur maria = new Personnage_Joueur("Maria", 90, new Arme("Couteau", 0, 12), 1,
                300, null, new ArrayList<>(), 8, 8, 0);
        List<Personnage_Joueur> equipe = Arrays.asList(brandon, maria);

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

        Boutique boutique = new Boutique("Slice Armurerie", catalogueBoutique);
        Telephone telephone = new Telephone(new Boutique("Amazon", catalogueAmazon));
        Joueur joueur = new Joueur(brandon, maria, brandon, new ArrayList<>(), 0);
        Exploration exploration = new Exploration(equipe, butin);

        System.out.println("=== SLICE CITY ===");
        System.out.println("Brandon et Maria doivent survivre. Il vous faut un véhicule pour explorer.");

        try {
            boolean enJeu = true;
            while (enJeu) {
                Personnage_Joueur actif = joueur.getPersonnageActif();
                System.out.println("\n=== Menu (" + actif.getNom() + " | PV " + actif.getPointsDeVie()
                        + " | " + actif.getArgent() + " $ | niv. " + actif.getNiveau() + ") ===");
                System.out.println("1. Explorer Slice City\n2. Boutique\n3. Téléphone (Amazon)\n"
                        + "4. Inventaire / s'équiper\n5. Changer de personnage\n6. Statut de l'équipe\n0. Quitter");
                switch (lireEntier(sc, 0, 6)) {
                    case 1:
                        if (!actif.estVivant()) {
                            System.out.println(actif.getNom() + " est à terre : changez de personnage.");
                        } else if (!exploration.seDeplacer(actif, sc)) {
                            enJeu = false;
                        }
                        break;
                    case 2:
                        menuAchat(sc, boutique, actif, true);
                        break;
                    case 3:
                        menuAchat(sc, new Boutique("Amazon", telephone.getAmazon().getObjetsDisponibles()), actif, false,
                                telephone);
                        break;
                    case 4:
                        menuInventaire(sc, actif);
                        break;
                    case 5:
                        joueur.changerPersonnage();
                        System.out.println("Personnage actif : " + joueur.getPersonnageActif().getNom());
                        break;
                    case 6:
                        for (Personnage_Joueur p : equipe) {
                            System.out.println(p);
                        }
                        break;
                    default:
                        enJeu = false;
                        break;
                }
                if (joueur.estVaincu()) {
                    System.out.println("GAME OVER : Brandon et Maria sont tombés.");
                    enJeu = false;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nFin de l'entrée : arrêt du jeu.");
        }
        System.out.println("Merci d'avoir joué !");
    }

    private static void menuAchat(Scanner sc, Boutique boutique, Personnage_Joueur actif, boolean peutRevendre) {
        menuAchat(sc, boutique, actif, peutRevendre, null);
    }

    /** Menu d'achat (et de revente en boutique physique). Si un téléphone est fourni, il passe la commande. */
    private static void menuAchat(Scanner sc, Boutique boutique, Personnage_Joueur actif, boolean peutRevendre,
            Telephone telephone) {
        while (true) {
            System.out.println("\n" + boutique + "Argent : " + actif.getArgent() + " $");
            System.out.println("Numéro à acheter" + (peutRevendre ? ", -1 pour revendre" : "") + ", 0 pour sortir.");
            int n = lireEntier(sc, peutRevendre ? -1 : 0, boutique.getObjetsDisponibles().size());
            if (n == 0) {
                return;
            }
            if (n == -1) {
                revendre(sc, boutique, actif);
            } else if (telephone != null) {
                telephone.commander(actif, n);
            } else {
                boutique.acheterObjet(actif, n - 1);
            }
        }
    }

    private static void revendre(Scanner sc, Boutique boutique, Personnage_Joueur actif) {
        List<Objets> inv = actif.getInventaire();
        if (inv.isEmpty()) {
            System.out.println("Inventaire vide.");
            return;
        }
        afficherInventaire(inv);
        System.out.println("Numéro à revendre (0 pour annuler) :");
        int n = lireEntier(sc, 0, inv.size());
        if (n > 0) {
            boutique.racheterObjet(actif, inv.get(n - 1));
        }
    }

    private static void menuInventaire(Scanner sc, Personnage_Joueur actif) {
        List<Objets> inv = actif.getInventaire();
        System.out.println("Arme : " + actif.getArme() + "\nProtection : " + actif.getProtection());
        if (inv.isEmpty()) {
            System.out.println("Inventaire vide.");
            return;
        }
        afficherInventaire(inv);
        System.out.println("Numéro à utiliser/équiper (0 pour annuler) :");
        int n = lireEntier(sc, 0, inv.size());
        if (n == 0) {
            return;
        }
        Objets o = inv.get(n - 1);
        if (o instanceof Arme) {
            actif.equiperArme((Arme) o);
            System.out.println(actif.getNom() + " s'équipe de " + o.getNom() + ".");
        } else if (o instanceof Protection) {
            actif.equiperProtection((Protection) o);
            System.out.println(actif.getNom() + " enfile " + o.getNom() + ".");
        } else if (o instanceof Soins) {
            actif.seSoigner((Soins) o);
            inv.remove(o);
            System.out.println(actif.getNom() + " se soigne : PV " + actif.getPointsDeVie() + ".");
        } else {
            System.out.println(o.getNom() + " ne peut pas être utilisé ainsi.");
        }
    }

    private static void afficherInventaire(List<Objets> inv) {
        for (int i = 0; i < inv.size(); i++) {
            System.out.println((i + 1) + ". " + inv.get(i));
        }
    }

    private static int lireEntier(Scanner sc, int min, int max) {
        while (true) {
            System.out.print("> ");
            String ligne = sc.nextLine().trim();
            try {
                int n = Integer.parseInt(ligne);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignore) {
                // message ci-dessous
            }
            System.out.println("Saisie invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }
}
