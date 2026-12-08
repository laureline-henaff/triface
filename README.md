# triface

> **tri** (3) + **face** (inter*face*) : le troisième projet d'Interface Homme-Machine.

## À propos

`triface` est un projet réalisé dans le cadre d'un cours d'IHM (Interface Homme-Machine).

## Contenu

Application Java Swing de gestion des matières d'un lycée : elle affiche les matières de la table `Matieres` d'une base MySQL `lycee` et permet d'en ajouter, d'en modifier et d'en supprimer.

- `src/laureline/frames/Form1.java` : la fenêtre « Gestion des matières » et les requêtes SQL (JDBC) ;
- `src/laureline/frames/Outils.java` : méthodes utilitaires (boîtes de dialogue, chaînes, nombres, dates).

L'application se connecte à `jdbc:mysql://localhost/lycee` et a besoin du pilote MySQL Connector/J dans le classpath.

## Pour commencer

```bash
git clone https://github.com/laureline-henaff/triface.git
cd triface
```
