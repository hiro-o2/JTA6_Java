package reseau;

import gestion.Entree_Sortie;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Entrée/sortie côté serveur : dialogue avec un client à travers son socket. */
public class Socket_IO implements Entree_Sortie {

    private final Socket socket;
    private final BufferedReader entree;
    private final PrintWriter sortie;

    public Socket_IO(Socket socket) throws IOException {
        this.socket = socket;
        this.entree = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.sortie = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    @Override
    public void afficher(String texte) {
        for (String ligne : texte.split("\n", -1)) {
            envoyer(Protocole.message(ligne));
        }
    }

    @Override
    public int demanderEntier(int min, int max) {
        while (true) {
            envoyer(Protocole.demande(min, max));
            String ligne = lire();
            try {
                int n = Integer.parseInt(ligne.trim());
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignore) {
                // message ci-dessous
            }
            afficher("Saisie invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    /** Prévient le client que la partie est terminée (sans jamais lever d'exception). */
    public void envoyerFin(String texte) {
        sortie.println(Protocole.fin(texte));
    }

    public void fermer() {
        try {
            socket.close();
        } catch (IOException ignore) {
            // déjà fermé
        }
    }

    private void envoyer(String ligne) {
        sortie.println(ligne);
        if (sortie.checkError()) {
            throw new UncheckedIOException(new IOException("Joueur déconnecté"));
        }
    }

    private String lire() {
        try {
            String ligne = entree.readLine();
            if (ligne == null) {
                throw new UncheckedIOException(new IOException("Joueur déconnecté"));
            }
            return ligne;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
