# AMP - Enchères en direct (DAI PW2)

Application réseau client/serveur en Java qui implémente **AMP (Auction Message Protocol)**, un protocole d'enchères en TCP. Le serveur met en vente un objet par round, chaque joueur propose un montant sans voir les offres des autres, puis le serveur annonce le plus offrant à tous les joueurs.

Projet réalisé le cadre du cours DAI 2026-2027.

- **Spécification du protocole : [docs/protocol.md](docs/protocol.md)**
- [Consignes du travail pratique](https://heigvd-dai-26.github.io/practical-work/pw2.html)
- [Discussion GitHub du groupe](https://github.com/orgs/heigvd-dai-26/discussions/35)

> Auteurs : Noé Léderrey & Enis Sadiku

## Fonctionnement

- Le serveur lit la liste des joueurs autorisés, les objets et leurs prix de base dans `config/config.txt`.
- Chaque joueur lance un client et rejoint la vente avec `JOIN <nom>`. La vente commence quand tous les joueurs de la liste ont rejoint.
- Pour chaque objet, le serveur envoie `ROUND` à tous les joueurs, qui enchérissent avec `BID <montant>`. Le round se termine quand tous ont enchéri, ou à la fin de la durée d'un round. Le serveur envoie alors `RESULT` à tous.
- Après le dernier objet, le serveur envoie `END` et ferme les connexions.

Le client est un REPL : l'utilisateur tape une commande (`JOIN <nom>`, `BID <montant>`, `QUIT`), le client l'envoie au serveur et affiche les réponses et les annonces du serveur, sans quitter l'application. Le serveur gère plusieurs clients en même temps, avec un thread par client.

Le protocole utilise TCP sur le port 6436 par défaut. Chaque message est une ligne de texte UTF-8 terminée par `\n`. Le choix de TCP, tous les messages, les codes d'erreur et les diagrammes de séquence sont décrits dans la [spécification](docs/protocol.md).

### Configuration

`config/config.txt` contient trois lignes :

```text
alice bob
PS5;chemise à carreaux;orange
300 20 1
```

1. les joueurs autorisés, séparés par un espace ; l'ordre de la liste départage les égalités
2. les objets, dans l'ordre des rounds, séparés par `;`
3. les prix de base, séparés par un espace, dans le même ordre que les objets

Avec cette configuration, deux clients doivent rejoindre la vente : l'un avec `JOIN alice`, l'autre avec `JOIN bob`.

## Prérequis

- Java 25 (JDK) pour construire et lancer l'application sans Docker
- Docker pour lancer l'application avec l'image publiée

## Construire l'application

Sous Windows PowerShell : `.\mvnw.cmd` au lieu de `./mvnw`.

```sh
git clone https://github.com/ens-coder/DAI_PW2.git
cd DAI_PW2
./mvnw clean package
```

Le jar exécutable est produit dans `target/DAI_PW2-1.0-SNAPSHOT.jar`.

## Lancer l'application sans Docker

Les commandes se lancent **depuis la racine du dépôt** : le serveur et le client y lisent `config/` et `graphics/`.

Démarrer le serveur :

```sh
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar server
```

Démarrer un client par joueur, chacun dans son propre terminal :

```sh
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar client
```

Options disponibles :

| Commande | Option | Rôle | Défaut |
|---|---|---|---|
| `server` | `-p`, `--port` | port d'écoute | `6436` |
| `server` | `--round-duration` | durée maximale d'un round, en secondes | `30` |
| `client` | `-H`, `--host` | nom ou adresse du serveur | `localhost` |
| `client` | `-p`, `--port` | port du serveur | `6436` |

Par exemple :

```sh
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar server --port 7000 --round-duration 10
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar client --host 192.168.1.10 --port 7000
```

Afficher l'aide :

```sh
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar --help
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar server --help
java -jar target/DAI_PW2-1.0-SNAPSHOT.jar client --help
```

Exemple de session côté client :

```text
Connecté au serveur localhost sur le port 6436
Commandes : JOIN <nom>, BID <montant>, QUIT
JOIN alice
Bienvenue alice, vous avez rejoint la vente
En attente des autres joueurs...
----------------------------------------
Objet en vente : PS5 (prix de base 300)
BID 250
Erreur : offre inférieure au prix de base
BID 350
Votre offre de 350 a été enregistrée
Adjugé à alice pour 350
```

## Lancer l'application avec Docker

L'image est publiée sur GitHub Container Registry : `ghcr.io/noelebosss/dai-pw2`, pour `linux/amd64` et `linux/arm64`. La même image sert pour le serveur et pour le client : ce qui suit le nom de l'image est passé à l'application.

Récupérer l'image (facultatif : `docker run` la télécharge si elle n'est pas encore présente) :

```sh
docker pull ghcr.io/noelebosss/dai-pw2:latest
```

Créer une fois le réseau Docker qui permet au client de joindre le serveur :

```sh
docker network create amp
```

Démarrer le serveur (ici avec des rounds de 10 secondes) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 ghcr.io/noelebosss/dai-pw2:latest server --round-duration 10
```

Démarrer un client par joueur, chacun dans son propre terminal :

```sh
docker run --rm -it --network amp ghcr.io/noelebosss/dai-pw2:latest client --host amp-server
```

- `-it` : permet de taper des commandes dans le client
- `--host amp-server` : dans un conteneur, `localhost` désigne le conteneur lui-même ; le client joint donc le serveur par son nom sur le réseau `amp`
- `-p 6436:6436` : permet aussi à un client lancé hors Docker de se connecter au serveur

L'image contient la configuration du dépôt (joueurs `alice` et `bob`). Pour utiliser sa propre configuration, monter son dossier `config/` à la place, depuis la racine du dépôt cloné (sous Windows PowerShell : `${PWD}` au lieu de `$(pwd)`) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 -v "$(pwd)/config:/app/config" ghcr.io/noelebosss/dai-pw2:latest server
```

## Construire et publier l'image Docker

Construire d'abord le jar (voir [Construire l'application](#construire-lapplication)), puis, depuis la racine du dépôt, construire l'image pour sa propre machine, pour la tester en local :

```sh
docker build -t ghcr.io/noelebosss/dai-pw2:latest .
```

Se connecter à GitHub Container Registry, avec comme mot de passe un token GitHub (classic) qui a le droit `write:packages` :

```sh
docker login ghcr.io -u noelebosss
```

Construire l'image pour `linux/amd64` (PC Intel/AMD) et `linux/arm64` (Mac Apple Silicon), et la publier en une seule commande :

```sh
docker buildx build --platform linux/amd64,linux/arm64 -t ghcr.io/noelebosss/dai-pw2:latest --push .
```

Le package est public. Après une première publication, la visibilité se change sur GitHub : profil → *Packages* → `dai-pw2` → *Package settings* → *Change visibility* → *Public*.

## Tests

Les tests JUnit portent sur la logique du protocole (`PlayerSession`, `TradeRoom`), séparée du code réseau : ils n'ouvrent aucune connexion et ne lisent aucun fichier.

```sh
./mvnw test
```

| Catégorie | Ce qui est vérifié | Classe |
|---|---|---|
| Messages invalides | message inconnu, ligne vide, paramètre manquant ou en trop, mot-clé en minuscules, montant non numérique ou négatif → `ERROR -1` | `PlayerSessionTest` |
| Ordre des messages | `BID` avant `JOIN` → `ERROR -2`, second `JOIN` → `ERROR 2`, syntaxe vérifiée avant l'état | `PlayerSessionTest` |
| Rejoindre la vente | nom de la liste accepté, nom déjà pris → `ERROR 1`, nom hors liste → `ERROR 3` | `PlayerSessionTest` |
| Offres | hors round ou après clôture → `ERROR 4`, sous le prix de base → `ERROR 5`, prix de base exact accepté | `PlayerSessionTest` |
| Configuration | objets et prix de longueurs différentes, aucun joueur, joueur en double, nom avec espace refusés | `TradeRoomTest` |
| Déroulement et résultat | ordre des rounds, fin de round quand tous ont enchéri, plus haute offre gagnante, égalité départagée par l'ordre des joueurs, `RESULT NONE` sans offre | `TradeRoomTest` |

## Structure du projet

| Élément | Rôle |
|---|---|
| `ch.heigvd.Main`, `ch.heigvd.commands` | ligne de commande picocli : commandes `server` et `client` |
| `amp.Srv` | serveur TCP : accepte les clients, un thread par client, diffuse `ROUND`, `RESULT` et `END` |
| `amp.Client` | client TCP : REPL au clavier et thread qui affiche les messages du serveur |
| `amp.PlayerSession` | logique du protocole pour une connexion : analyse des messages, `JOIN` avant `BID` |
| `amp.TradeRoom` | état de la vente partagé entre les clients (`ConcurrentHashMap`, variables atomiques) |
| `amp.AmpReply` | réponses et codes d'erreur du protocole |
| `amp.Config` | lecture de la configuration et des dessins |
| `config/`, `graphics/` | configuration de la vente et dessins affichés au démarrage |

## Dépendances

| Dépendance | Utilisation |
|---|---|
| [picocli](https://picocli.info/) | commandes `server` et `client`, leurs options et l'aide |
| [JUnit 5](https://junit.org/junit5/) | tests de la logique du protocole (portée `test` seulement) |
| maven-shade-plugin | jar exécutable qui contient aussi picocli |

La communication réseau n'utilise que les classes Java vues en cours (`Socket`, `ServerSocket`, flux `java.io`, `java.util.concurrent`).

## Sources et utilisation de l'IA

- Structure de la spécification inspirée du protocole SMS du chapitre 06 du cours.
- Serveur et client basés sur les exemples TCP et de concurrence du cours.
- IA (Claude) utilisée pour :
  - les diagrammes de séquence : génération de la syntaxe Mermaid, à partir de nos propres diagrammes (nous ne connaissions pas Mermaid, la logique des échanges vient de nous) ;
  - les tests : aide à l'écriture de certains tests, et questions pendant le développement pour vérifier s'il manquait des cas ;
  - ce README : correction de l'orthographe et rédaction de certaines parties.