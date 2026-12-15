# JTA6_Java
Moteur de jeu JTA en java

Nous avons utilisé l'IA pour générer seulement le code de Combat.java Lieu.java et le Main.java afin de pouvoir être dans les temp et pouvoir commencer le multijoueur, tout le reste du code à été fait à la main pareil pour le raisonnement.

Suite du travail, nous avons généré le code de Console_IO, Socket_IO, et Protocole.java

Le reste du code à été fait à la main. 
Précédemment dans le mode local du jeu la gestion de la partie se faisait dans le main, mais avec l'implémentation du multijoueur avec les sockets, il été plus propre de déplacer le contenu dans une classe à part : Partie.java

## Comment lancer le jeu

Pour commencer il faut compiler le projet depuis le dossier JTA6_Java :

```
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

### Mode solo

Un seul terminal, on joue Brandon et Maria chacun son tour :

```
java -cp out Main
```

### Mode multijoueur (sockets)

Il faut d'abord lancer le serveur, ensuite les deux clients (un terminal chacun). Le premier client connecté joue Brandon et le deuxième joue Maria :

```
java -cp out reseau.Serveur port
java -cp out reseau.Client localhost port
java -cp out reseau.Client localhost port
```

Pour jouer sur deux ordinateurs du même réseau, on lance le serveur sur la machine hôte et les clients se connectent avec son adresse IP (le port par défaut est 5000) :

```
java -cp out reseau.Serveur 5000
java -cp out reseau.Client 192.168.1.20 5000
```

Pour trouver l'adresse IP de l'hôte sur Mac : `ipconfig getifaddr en0`.

### Déroulement d'une partie

Il faut un véhicule pour explorer Slice City, donc on commence par acheter la Berline à la boutique. Hors combat les joueurs jouent chacun leur tour, et un tour se termine quand on explore ou quand on choisit "Terminer le tour". Pendant un combat, seul le joueur qui a exploré choisit les actions, l'autre regarde.
