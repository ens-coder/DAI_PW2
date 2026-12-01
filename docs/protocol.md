# AMP - Auction Message Protocol

## Aperçu

Le protocole AMP (Auction Message Protocol) permet à des joueurs, chacun avec un nom unique, de participer à des enchères dirigées par un serveur.

Le serveur met en vente un objet par round - chaque joueur propose un montant sans voir les offres des autres - à la fin du round, le serveur annonce le plus offrant à tous les joueurs.

## Protocole de transport

Le protocole AMP utilise TCP :

- aucune offre n'est perdue, ce qui est indispensable pour une enchère ;
- les messages arrivent dans l'ordre où ils ont été envoyés : un joueur reçoit toujours `ROUND` avant le `RESULT` du même round, et ses offres sont traitées dans l'ordre où il les a envoyées ;
- la connexion reste ouverte pendant toute la vente, ce qui permet au serveur d'envoyer `ROUND`, `RESULT` et `END` à chaque joueur au moment voulu, et de savoir quels joueurs sont encore connectés.

Avec UDP, il faudrait recoder nous-mêmes la fiabilité et l'ordre des messages.

Le serveur écoute par défaut sur le port 6436 ; un autre port peut être choisi au démarrage du serveur, et le client doit alors utiliser le même.

Chaque message est encodé en UTF-8 et se termine par un caractère de fin de ligne (`\n`). Un message est donc une ligne de texte et ne peut pas contenir de fin de ligne. Les paramètres sont séparés par un seul espace ; seul le dernier paramètre d'un message peut contenir des espaces (le nom d'un objet dans `ROUND`). Les montants et les prix sont des entiers positifs ou nuls. Les mots-clés sont écrits en majuscules et sensibles à la casse.

La liste des joueurs autorisés est fixée au démarrage du serveur. Chaque nom de la liste est unique et ne contient pas d'espace. L'ordre de la liste départage les égalités.

Le serveur accepte exactement autant de connexions qu'il y a de joueurs dans la liste. Une connexion supplémentaire est refusée par le système, sans aucun message du protocole.

Le client ouvre la connexion et parle en premier, avec un message `JOIN`. Le serveur vérifie que le nom figure dans la liste des joueurs et qu'il n'est pas déjà utilisé.

La vente commence quand tous les joueurs de la liste ont rejoint.

Les objets sont vendus l'un après l'autre, un par round. Au début d'un round, le serveur envoie `ROUND` à tous les joueurs connectés. Le round se termine dès que chaque joueur a fait une offre, ou au plus tard à la fin de la durée d'un round. Cette durée est fixée au démarrage du serveur (30 secondes par défaut).

Le serveur envoie alors `RESULT` à tous les joueurs connectés, et le round suivant commence aussitôt. Un joueur n'est pas obligé de faire une offre : celui qui n'en a fait aucune avant la fin du round ne participe simplement pas à ce round.

Après le dernier round, le serveur envoie `END` à tous les joueurs connectés, puis ferme les connexions.

Sur un message inconnu, ou un message dont un paramètre manque ou est invalide, le serveur répond `ERROR -1`. Sur un message valide autre que `JOIN` d'un client qui n'a pas rejoint, il répond `ERROR -2`. Dans les deux cas, la connexion reste ouverte.

Si un client ferme la connexion, le serveur cesse de lui envoyer des messages. Son nom reste réservé et son offre du round en cours est conservée.

| Code | Signification |
|---|---|
| `-1` | Message inconnu, ou paramètre manquant ou invalide |
| `-2` | Message valide, mais le client n'a pas encore rejoint |
| `1` | Le nom est déjà utilisé |
| `2` | Ce client a déjà rejoint |
| `3` | Le nom ne figure pas dans la liste des joueurs |
| `4` | Aucun round n'est en cours |
| `5` | L'offre est inférieure au prix de base |

## Messages

### Rejoindre la vente

Le client demande à rejoindre la vente sous un nom.

#### Requête

```text
JOIN <name>
```

- `name` : le nom du joueur, un mot sans espace, présent dans la liste des joueurs du serveur

#### Réponse

- `OK` : le client a rejoint la vente
- `ERROR <code>` : le client n'a pas rejoint. Codes : `1`, `2`, `3`

Le serveur vérifie les codes dans l'ordre `2`, `3`, `1`.

### Message inconnu ou invalide

Le serveur répond à tout message qu'il ne peut pas traiter.

#### Réponse

- `ERROR -1` : le message est inconnu, ou un paramètre manque ou est invalide
- `ERROR -2` : le message est valide, mais le client n'a pas encore rejoint

La connexion reste ouverte dans les deux cas.

### Annoncer un round

Le serveur annonce un nouveau round à tous les joueurs connectés.

#### Requête

```text
ROUND <basePrice> <item>
```

- `basePrice` : le prix de base de l'objet, un entier positif ou nul
- `item` : le nom de l'objet. C'est le dernier paramètre : il peut contenir des espaces et correspond à tout ce qui suit le deuxième espace de la ligne

#### Réponse

Aucune.

### Faire une offre

Le client propose un montant pour l'objet du round en cours. Il peut faire plusieurs offres dans le même round.

#### Requête

```text
BID <amount>
```

- `amount` : le montant proposé, un entier positif ou nul. Un montant négatif ou qui n'est pas un entier reçoit `ERROR -1`

#### Réponse

- `OK` : l'offre est enregistrée. Si le joueur avait déjà fait une offre plus haute dans ce round, celle-ci est conservée
- `ERROR <code>` : l'offre n'est pas enregistrée. Codes : `4`, `5`

Le serveur vérifie les codes dans l'ordre `4`, `5`.

### Annoncer le résultat

Le serveur annonce la fin du round à tous les joueurs connectés.

#### Requête

```text
RESULT <winner> <amount>
RESULT NONE
```

- `winner` : le nom du plus offrant
- `amount` : son offre, un entier
- `NONE` : aucune offre n'a été enregistrée ; l'objet n'est pas vendu

En cas d'égalité, le gagnant est celui qui figure en premier dans la liste des joueurs du serveur.

#### Réponse

Aucune.

### Fin de la vente

Le serveur annonce à tous les joueurs connectés que tous les objets ont été mis en vente. Il ferme ensuite les connexions.

#### Requête

```text
END
```

#### Réponse

Aucune.

## Exemples

### Exemple fonctionnel

```mermaid
sequenceDiagram
    title Enchère - cas fonctionnel
    autonumber
    participant C as Client (×N)
    participant S as Serveur
 
    C->>S: JOIN alice
    S-->>C: OK
    Note over S: attend que tous les joueurs<br/>de la liste aient rejoint
 
    loop pour chaque objet mis en vente
        S-->>C: ROUND #lt;basePrice#gt; #lt;item#gt;
        Note over C,S: envoyé à tous les clients
        loop jusqu'à ce que chaque joueur ait misé, au plus la durée d'un round
            C->>S: BID #lt;amount#gt;
            S-->>C: OK
        end
        Note over S: seule la plus haute offre<br/>de chaque client est conservée
        S-->>C: RESULT #lt;winner#gt; #lt;amount#gt;
        Note over C,S: envoyé à tous les clients
    end
 
    S-->>C: END
    Note over C,S: envoyé à tous les clients,<br/>puis connexion fermée par le serveur
```

### Round sans offre

```mermaid
sequenceDiagram
    title Enchère - personne ne fait d'offre
    autonumber
    participant C as Client (×N)
    participant S as Serveur
 
    S-->>C: ROUND 300 PS5
    Note over S: durée du round écoulée sans offre
    S-->>C: RESULT NONE
    Note over C,S: objet non vendu,<br/>le round suivant commence
    S-->>C: ROUND 20 chemise à carreaux
```

### Erreurs à la connexion

```mermaid
sequenceDiagram
    title Enchère - nom déjà utilisé ou non autorisé
    autonumber
    participant C as Client
    participant S as Serveur
 
    C->>S: JOIN alice
    S-->>C: ERROR 1
    Note over S: nom déjà utilisé
    C->>S: JOIN eve
    S-->>C: ERROR 3
    Note over S: nom absent de la liste des joueurs
    C->>S: JOIN bob
    S-->>C: OK
```

### Erreurs sur les offres

```mermaid
sequenceDiagram
    title Enchère - offre trop basse, puis hors round
    autonumber
    participant C as Client
    participant S as Serveur
 
    S-->>C: ROUND 100 vase ancien
    C->>S: BID 50
    S-->>C: ERROR 5
    Note over S: inférieure au prix de base,<br/>non enregistrée
    C->>S: BID 110
    S-->>C: OK
 
    S-->>C: RESULT alice 110
    C->>S: BID 200
    S-->>C: ERROR 4
    Note over S: aucun round en cours
```

### Message avant de rejoindre, et message inconnu

```mermaid
sequenceDiagram
    title Enchère - message au mauvais moment ou inconnu
    autonumber
    participant C as Client
    participant S as Serveur
 
    C->>S: BID 100
    S-->>C: ERROR -2
    Note over S: client pas encore rejoint
    C->>S: HELLO
    S-->>C: ERROR -1
    Note over S: message inconnu,<br/>la connexion reste ouverte
    C->>S: JOIN alice
    S-->>C: OK
```

### Client en trop

```mermaid
sequenceDiagram
    title Enchère - connexion en trop
    autonumber
    participant Z as Client en trop
    participant S as Serveur
 
    Note over S: autant de connexions acceptées<br/>que de joueurs dans la liste
    Z-xS: ouverture de la connexion TCP
    Note over Z,S: connexion refusée par le système,<br/>aucun message AMP échangé
```