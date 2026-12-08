# triface

> **tri** (3) + **face** (inter*face*) : le troisième projet d'Interface Homme-Machine.

## À propos

`triface` est un projet réalisé dans le cadre d'un cours d'IHM (Interface Homme-Machine).

## Contenu

Application Java Swing de gestion des matières d'un lycée : elle affiche les matières de la table `Matieres` d'une base MySQL `lycee` et permet d'en ajouter, d'en modifier et d'en supprimer.

- `src/laureline/frames/Form1.java` : la fenêtre « Gestion des matières » et les requêtes SQL (JDBC) ;
- `src/laureline/frames/Outils.java` : méthodes utilitaires (boîtes de dialogue, chaînes, nombres, dates).

## Lancer l'application

- Une base MySQL `lycee` accessible sur `localhost` (utilisateur `root`, sans mot de passe, comme réglé dans `Form1.java`) avec une table `Matieres` aux colonnes `CodeMatiere` (5 caractères au plus) et `LibelleMatiere`.
- Le pilote MySQL Connector/J dans le classpath (testé avec les versions 5.1.49 et 9.1.0) ; il est chargé automatiquement.
- Classe principale : `laureline.frames.Form1`.

```bash
javac -d bin src/laureline/frames/*.java
java -cp "bin:mysql-connector-j-9.1.0.jar" laureline.frames.Form1
```

Sous Windows, remplacer `:` par `;` dans le classpath.

## Pour commencer

```bash
git clone https://github.com/laureline-henaff/triface.git
cd triface
```
