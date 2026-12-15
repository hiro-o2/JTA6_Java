package reseau;

/**
 * Protocole texte entre serveur et clients : une ligne par message, de la forme TYPE|contenu.
 *  - MSG|texte    : le client affiche le texte
 *  - ASK|min|max  : le client lit une ligne au clavier et la renvoie au serveur
 *  - FIN|texte    : le client affiche le texte puis se termine
 */
public final class Protocole {

    public static final String MSG = "MSG";
    public static final String ASK = "ASK";
    public static final String FIN = "FIN";
    public static final String SEP = "|";
    public static final int PORT_DEFAUT = 5000;

    private Protocole() {
    }

    public static String message(String texte) {
        return MSG + SEP + texte;
    }

    public static String demande(int min, int max) {
        return ASK + SEP + min + SEP + max;
    }

    public static String fin(String texte) {
        return FIN + SEP + texte;
    }

    /** Type du message (avant le premier séparateur). */
    public static String type(String ligne) {
        int i = ligne.indexOf(SEP);
        return (i < 0) ? ligne : ligne.substring(0, i);
    }

    /** Contenu du message (après le premier séparateur). */
    public static String contenu(String ligne) {
        int i = ligne.indexOf(SEP);
        return (i < 0) ? "" : ligne.substring(i + 1);
    }
}
