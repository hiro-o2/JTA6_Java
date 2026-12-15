package reseau;

import gestion.Partie;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;

/**
 * Serveur du jeu : attend deux joueurs (Brandon puis Maria) et lance la partie.
 * Usage : java reseau.Serveur [port]
 */
public class Serveur {

    public static void main(String[] args) {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : Protocole.PORT_DEFAUT;

        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("Serveur en écoute sur le port " + port + "...");

            Socket_IO joueur1 = new Socket_IO(serveur.accept());
            joueur1.afficher("Vous êtes Brandon. En attente du second joueur...");
            System.out.println("Joueur 1 connecté (Brandon).");

            Socket_IO joueur2 = new Socket_IO(serveur.accept());
            joueur2.afficher("Vous êtes Maria.");
            joueur1.afficher("Maria a rejoint la partie.");
            System.out.println("Joueur 2 connecté (Maria). La partie commence.");

            try {
                new Partie(joueur1, joueur2).lancer();
            } catch (UncheckedIOException e) {
                System.out.println("Un joueur s'est déconnecté : fin de la partie.");
            } finally {
                joueur1.envoyerFin("Fin de la partie.");
                joueur2.envoyerFin("Fin de la partie.");
                joueur1.fermer();
                joueur2.fermer();
            }
        } catch (IOException e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
    }
}
