# DAI_PW2 application réseau (TCP et/ou UDP)

Le projet décrit dans ce README a été réalisé par des étudiants de 2ème année à la HEIG-VD dans le cadre du cours de DAI 2026-2027. Il s'agit de réaliser une application 



- [
Lien directives lab](https://heigvd-dai-26.github.io/practical-work/pw2.html)
- [
Lien discussion](https://github.com/orgs/heigvd-dai-26/discussions/35)


>Auteurs: Noé Ledderey & Sadiku Enis


## Docker

L'application est publiée sur GitHub Container Registry : `ghcr.io/noelebosss/dai-pw2`, pour les architectures `linux/amd64` et `linux/arm64`. Une seule image sert pour le serveur et pour le client : ce qui suit le nom de l'image est passé à l'application (`server`, `client` et leurs options).

### Lancer l'application (seul Docker est nécessaire)

Récupérer l'image (Docker choisit automatiquement la version `amd64` ou `arm64` qui correspond à la machine) :

```sh
docker pull ghcr.io/noelebosss/dai-pw2:latest
```

Cette étape est facultative : `docker run` télécharge l'image si elle n'est pas encore présente.

Créer une fois le réseau Docker qui permet au client de joindre le serveur :

```sh
docker network create amp
```

Démarrer le serveur (ici avec des rounds de 10 secondes) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 ghcr.io/noelebosss/dai-pw2:latest server --round-duration 10
```

Démarrer un client, dans un autre terminal, une fois par joueur :

```sh
docker run --rm -it --network amp ghcr.io/noelebosss/dai-pw2:latest client -H amp-server
```

- `-it` : nécessaire pour taper des commandes dans le client
- `-H amp-server` : dans un conteneur, `localhost` désigne le conteneur lui-même ; le client joint donc le serveur par son nom sur le réseau `amp`
- `-p 6436:6436` : permet aussi à un client lancé hors Docker (`java -jar ... client`) de se connecter au serveur

Afficher l'aide :

```sh
docker run --rm ghcr.io/noelebosss/dai-pw2:latest server --help
docker run --rm ghcr.io/noelebosss/dai-pw2:latest client --help
```

Les joueurs, les objets et leurs prix sont lus dans `config/config.txt`. L'image contient celui du dépôt : joueurs `alice` et `bob` (`JOIN alice`, `JOIN bob`), objets `PS5` (300), `chemise à carreaux` (20) et `orange` (1). Pour en utiliser un autre, monter son propre dossier `config/` à la place, depuis la racine du dépôt cloné (sous Windows PowerShell : `${PWD}` au lieu de `$(pwd)`) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 -v "$(pwd)/config:/app/config" ghcr.io/noelebosss/dai-pw2:latest server
```

### Construire et publier l'image

Cloner le dépôt et construire le jar (sous Windows PowerShell : `.\mvnw.cmd` au lieu de `./mvnw`) :

```sh
git clone https://github.com/ens-coder/DAI_PW2.git
cd DAI_PW2
./mvnw clean package
```

Construire l'image pour sa propre machine seulement, pour la tester en local :

```sh
docker build -t ghcr.io/noelebosss/dai-pw2:latest .
```

Se connecter à GitHub Container Registry, avec comme mot de passe un token GitHub (classic) qui a le droit `write:packages` :

```sh
docker login ghcr.io -u noelebosss
```

TODO : voir si vrm nécessaire 

Construire l'image pour `amd64` (PC Intel/AMD) et `arm64` (Mac Apple Silicon), et la publier en une seule commande :

```sh
docker buildx build --platform linux/amd64,linux/arm64 -t ghcr.io/noelebosss/dai-pw2:latest --push .
```

Après la première publication, rendre le package public sur GitHub : profil → *Packages* → `dai-pw2` → *Package settings* → *Change visibility* → *Public*.

# Temporaire - objectifs



## 1. Objectifs principaux
 Logiciel d'enchères en direct, par rounds (un seul round au minimum, en théorie).


Nous serons notés sur le **protocole** et le **code réseau**:

| Catégorie | Poids |
|---|---|
| Application protocol | 32 % |
| Network programming | 24 % |
| Docker et GHCR | 16 % |
| Présentation | 16 % |
| Network concurrency | 8 % |
| Tests | 4 % |


### Protocole de l'application
- Doit pouvoir être implémenté par d'autres équipes.
- À définir dans une spécification (modèle : protocole SMS du chapitre 6).

### Protocole de transport
- Choisir : **UDP**, **TCP**, ou **les deux**.
    - ✓ Notre choix : TCP (à justifier dans la spécification).

### Implémentation en Java
- **Programme client**
  - Doit implémenter le principe **REPL** (Read-Eval-Print Loop : boucle qui lit une commande, l'exécute, affiche le résultat).
  - Plusieurs clients doivent pouvoir se connecter au serveur en même temps.
- **Programme serveur**
- **Programme main** avec **picocli**, deux commandes :
  - `server` : ouvre le serveur
  - `client` : ouvre le client

### Docker
- Packager l'application, la publier et l'exécuter dans Docker
- Publier l'image publique dans **GitHub Container Registry**


## 2. Rendu (01.12.26)
- Spécification : `docs/protocol.md`, avec 4 sections (aperçu, transport, messages, exemples) et diagrammes de séquence
- README : commandes explicites pour construire, publier et lancer l'image
- Tests JUnit : logique du protocole séparée du code réseau
- Annonce du groupe : GitHub Discussion (catégorie Show and tell)
- Remise : lien du dépôt et hash du commit dans la Discussion

---
## 3. Présentation (02.12.26)
- 8 minutes.
- Arriver 5 minutes à l'avance
- Démo client / serveur (avec un cas d'erreur)
- Expliquer le protocole choisi : l'idée et les choix, pas ligne par ligne

# DAI_PW2 application réseau (TCP et/ou UDP)

Le projet décrit dans ce README a été réalisé par des étudiants de 2ème année à la HEIG-VD dans le cadre du cours de DAI 2026-2027. Il s'agit de réaliser une application 



- [
Lien directives lab](https://heigvd-dai-26.github.io/practical-work/pw2.html)
- [
Lien discussion](https://github.com/orgs/heigvd-dai-26/discussions/35)


>Auteurs: Noé Ledderey & Sadiku Enis


## Docker

L'application est publiée sur GitHub Container Registry : `ghcr.io/noelebosss/dai-pw2`, pour les architectures `linux/amd64` et `linux/arm64`. Une seule image sert pour le serveur et pour le client : ce qui suit le nom de l'image est passé à l'application (`server`, `client` et leurs options).

### Lancer l'application (seul Docker est nécessaire)

Créer une fois le réseau Docker qui permet au client de joindre le serveur :

```sh
docker network create amp
```

Démarrer le serveur (ici avec des rounds de 10 secondes) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 ghcr.io/noelebosss/dai-pw2:latest server --round-duration 10
```

Démarrer un client, dans un autre terminal, une fois par joueur :

```sh
docker run --rm -it --network amp ghcr.io/noelebosss/dai-pw2:latest client -H amp-server
```

- `-it` : nécessaire pour taper des commandes dans le client
- `-H amp-server` : dans un conteneur, `localhost` désigne le conteneur lui-même ; le client joint donc le serveur par son nom sur le réseau `amp`
- `-p 6436:6436` : permet aussi à un client lancé hors Docker (`java -jar ... client`) de se connecter au serveur

Afficher l'aide :

```sh
docker run --rm ghcr.io/noelebosss/dai-pw2:latest server --help
docker run --rm ghcr.io/noelebosss/dai-pw2:latest client --help
```

Les joueurs, les objets et leurs prix sont lus dans `config/config.txt`. L'image contient celui du dépôt. Pour en utiliser un autre, monter son propre dossier `config/` à la place, depuis la racine du dépôt cloné (sous Windows PowerShell : `${PWD}` au lieu de `$(pwd)`) :

```sh
docker run --rm --name amp-server --network amp -p 6436:6436 -v "$(pwd)/config:/app/config" ghcr.io/noelebosss/dai-pw2:latest server
```

### Construire et publier l'image

Cloner le dépôt et construire le jar (sous Windows PowerShell : `.\mvnw.cmd` au lieu de `./mvnw`) :

```sh
git clone https://github.com/ens-coder/DAI_PW2.git
cd DAI_PW2
./mvnw clean package
```

Construire l'image pour sa propre machine seulement, pour la tester en local :

```sh
docker build -t ghcr.io/noelebosss/dai-pw2:latest .
```

Se connecter à GitHub Container Registry, avec comme mot de passe un token GitHub (classic) qui a le droit `write:packages` :

```sh
docker login ghcr.io -u noelebosss
```

Construire l'image pour `amd64` (PC Intel/AMD) et `arm64` (Mac Apple Silicon), et la publier en une seule commande :

```sh
docker buildx build --platform linux/amd64,linux/arm64 -t ghcr.io/noelebosss/dai-pw2:latest --push .
```

Après la première publication, rendre le package public sur GitHub : profil → *Packages* → `dai-pw2` → *Package settings* → *Change visibility* → *Public*.

## Tests

Les tests JUnit portent sur la logique du protocole (`PlayerSession`, `TradeRoom`), sans réseau ni fichier de configuration. Ils se lancent depuis la racine du dépôt (sous Windows PowerShell : `.\mvnw.cmd` au lieu de `./mvnw`) :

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
| Déroulement et résultat | ordre des rounds, fin de round quand tous ont misé, plus haute offre gagnante, égalité départagée par l'ordre des joueurs, `RESULT NONE` sans offre | `TradeRoomTest` |

# Temporaire - objectifs



## 1. Objectifs principaux
 Logiciel d'enchères en direct, par rounds (un seul round au minimum, en théorie).


Nous serons notés sur le **protocole** et le **code réseau**:

| Catégorie | Poids |
|---|---|
| Application protocol | 32 % |
| Network programming | 24 % |
| Docker et GHCR | 16 % |
| Présentation | 16 % |
| Network concurrency | 8 % |
| Tests | 4 % |


### Protocole de l'application
- Doit pouvoir être implémenté par d'autres équipes.
- À définir dans une spécification (modèle : protocole SMS du chapitre 6).

### Protocole de transport
- Choisir : **UDP**, **TCP**, ou **les deux**.
    - ✓ Notre choix : TCP (à justifier dans la spécification).

### Implémentation en Java
- **Programme client**
  - Doit implémenter le principe **REPL** (Read-Eval-Print Loop : boucle qui lit une commande, l'exécute, affiche le résultat).
  - Plusieurs clients doivent pouvoir se connecter au serveur en même temps.
- **Programme serveur**
- **Programme main** avec **picocli**, deux commandes :
  - `server` : ouvre le serveur
  - `client` : ouvre le client

### Docker
- Packager l'application, la publier et l'exécuter dans Docker
- Publier l'image publique dans **GitHub Container Registry**


## 2. Rendu (01.12.26)
- Spécification : `docs/protocol.md`, avec 4 sections (aperçu, transport, messages, exemples) et diagrammes de séquence
- README : commandes explicites pour construire, publier et lancer l'image
- Tests JUnit : logique du protocole séparée du code réseau
- Annonce du groupe : GitHub Discussion (catégorie Show and tell)
- Remise : lien du dépôt et hash du commit dans la Discussion

---
## 3. Présentation (02.12.26)
- 8 minutes.
- Arriver 5 minutes à l'avance
- Démo client / serveur (avec un cas d'erreur)
- Expliquer le protocole choisi : l'idée et les choix, pas ligne par ligne

---