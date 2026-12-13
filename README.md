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
- Un JDK (Java 25 LTS pour la CI) et Maven. Maven récupère le pilote MySQL Connector/J déclaré dans `pom.xml`.
- Classe principale : `laureline.frames.Form1`.

```bash
mvn package dependency:copy-dependencies -DincludeScope=runtime
java -cp "target/classes:target/dependency/*" laureline.frames.Form1
```

Sous Windows, remplacer `:` par `;` dans le classpath.

## Pour commencer

```bash
git clone https://github.com/laureline-henaff/triface.git
cd triface
```

## Mises à jour techniques

Dependabot vérifie chaque semaine le JDK Eclipse Temurin, Maven et ses
dépendances (dont MySQL Connector/J), l’image MySQL et les actions GitHub.
Les nouvelles versions, y compris les versions majeures détectées, font
l’objet de PR à vérifier avant fusion.

La CI compile le code Swing avec le JDK déclaré dans le `Dockerfile` et
vérifie JDBC avec une instance MySQL de test. Pour lancer la même vérification
avec Docker Compose :

```bash
docker compose run --build --rm verify
docker compose down --volumes
```

Le test utilise une base jetable dédiée. La migration d’une base existante,
de son schéma ou de ses données se fait séparément.
