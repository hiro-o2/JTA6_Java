package reseau;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Client du jeu : affiche ce que le serveur envoie et lui transmet les saisies.
 * Usage : java Client [hote] [port]
 */
public class Client {

    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : Protocole.PORT_DEFAUT;

        try (Socket socket = new Socket(hote, port);
                BufferedReader entree = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter sortie = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            Scanner clavier = new Scanner(System.in);
            String ligne;
            while ((ligne = entree.readLine()) != null) {
                switch (Protocole.type(ligne)) {
                    case Protocole.MSG:
                        System.out.println(Protocole.contenu(ligne));
                        break;
                    case Protocole.ASK:
                        System.out.print("> ");
                        sortie.println(clavier.nextLine());
                        break;
                    case Protocole.FIN:
                        System.out.println(Protocole.contenu(ligne));
                        return;
                    default:
                        break;
                }
            }
            System.out.println("Connexion fermée par le serveur.");
        } catch (NoSuchElementException e) {
            System.out.println("\nFin de l'entrée : arrêt du client.");
        } catch (IOException e) {
            System.out.println("Connexion impossible ou perdue : " + e.getMessage());
        }
    }
}
