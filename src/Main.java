import gestion.Partie;
import java.util.NoSuchElementException;
import reseau.Console_IO;

/** Point d'entrée du mode solo : un seul terminal pour Brandon et Maria. Pour le réseau, voir reseau.Serveur et reseau.Client. */
public class Main {

    public static void main(String[] args) {
        Console_IO console = new Console_IO();
        try {
            new Partie(console, console).lancer();
        } catch (NoSuchElementException e) {
            console.afficher("\nFin de l'entrée : arrêt du jeu.");
        }
    }
}
