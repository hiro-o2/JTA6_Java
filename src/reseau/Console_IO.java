package reseau;

import gestion.Entree_Sortie;
import java.util.Scanner;

/** Entrée/sortie console, utilisée pour le jeu solo. */
public class Console_IO implements Entree_Sortie {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void afficher(String texte) {
        System.out.println(texte);
    }

    @Override
    public int demanderEntier(int min, int max) {
        while (true) {
            System.out.print("> ");
            String ligne = scanner.nextLine().trim();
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
